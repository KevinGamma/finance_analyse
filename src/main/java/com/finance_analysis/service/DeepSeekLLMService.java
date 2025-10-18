package com.finance_analysis.service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.config.DeepSeekProperties;
import com.finance_analysis.dto.DeepSeekDecisionResult;
import com.finance_analysis.exception.AnalysisException;
import com.finance_analysis.exception.DecisionSupportException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DeepSeek LLM 服务实现
 * 实现了 LLMService 接口，提供基于 DeepSeek API 的大语言模型服务
 * 
 * 特性：
 * - 支持股票分析和决策支持
 * - 自动 JSON 提取和解析
 * - 完善的错误处理和降级机制
 * - 可配置超时和模型参数
 * 
 * @Primary 注解表示这是默认的 LLM 服务实现
 */
@Service
@Primary
public class DeepSeekLLMService implements LLMService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekLLMService.class);
    private static final String SYSTEM_PROMPT_FALLBACK = "You are the company's internal strategic advisor. Summaries must be written entirely in Simplified Chinese (简体中文) with narrative plus action items.";

    private static final String STOCK_ANALYSIS_PROMPT_TEMPLATE = """
            你是一名严格遵循数据与格式的量化与技术分析助手。请仅基于以下当日数据进行分析与生成结构化 JSON，避免臆测历史与基本面：
            
            股票代码: %s
            日期: %s
            时区: %s
            开盘价: %s
            收盘价: %s
            最高价: %s
            最低价: %s
            成交量: %s
            
            生成要求：
            - 仅输出一个合法 JSON 对象，键名为中文，结构与下方模板完全一致，且不要输出任何多余文字、注释或代码块标记。
            - 数值字段使用数字类型（不带单位），百分比字段使用字符串，保留4位小数并以%%结尾（例如 "1.2345%%"）。
            - 仅基于当日数据进行判断；如涉及历史信息，请明确说明“历史日均量未知”。
            - “短期偏向建议”必须为“多头 / 空头 / 中性”三选一，并附一句理由。
            - 支撑位/阻力位可结合当日最高/最低/收盘推断，若无法合理估算，请明确写“无法准确估算”。
            
            输出 JSON 模板（请填充真实值）:
            {
              "标题": "一句话总结价格方向/关键观点（不超过20字）",
              "价格行为": {
                "绝对变化": <收盘价-开盘价的绝对变化，浮点数>,
                "百分比变化": "<相对开盘价的百分比变化，保留4位小数，单位%%>",
                "波动幅度百分比": "<(最高价-最低价)/开盘价 的百分比，保留4位小数，单位%%>",
                "解读": "对当日价格走势的简要解读（2-3句）"
              },
              "成交量分析": {
                "成交量": <成交量整数>,
                "成交量说明": "仅基于当日成交量对市场强弱进行判断（说明理由，例如是否明显高于常见日均量 — 若无历史数据说明‘历史日均量未知’）"
              },
              "技术信号": {
                "支撑位估算": "基于当日最低价与收盘价估算的短期支撑位（数值）或说明无法准确估算",
                "阻力位估算": "基于当日最高价与收盘价估算的短期阻力位（数值）或说明无法准确估算",
                "短期偏向建议": "多头 / 空头 / 中性（并给出一句话理由）"
              },
              "风险与后续措施": [
                "列出2-4条仅基于当日数据的风险或注意事项（简明句子）",
                "列出2-4条建议的后续数据或操作（例如：查看前30日价格与成交量、检查当日新闻、期权隐含波动率等)"
              ],
              "置信度": "模型仅基于当日数据判断的置信度（低/中/高），并给出一句话说明"
            }
            
            重要：
            - 百分比字符串示例需形如 "1.2345%%"（注意保留4位小数与百分号）。
            - 请勿返回除上述 JSON 之外的任何内容。
            """;

    private final DeepSeekProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public DeepSeekLLMService(RestTemplateBuilder restTemplateBuilder,
                              DeepSeekProperties properties,
                              ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> {
                    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                    int timeout = Math.max(30, properties.getTimeoutSeconds());
                    factory.setConnectTimeout((int) Duration.ofSeconds(30).toMillis());
                    factory.setReadTimeout((int) Duration.ofSeconds(timeout).toMillis());
                    return factory;
                })
                .build();
    }

    @Override
    public JsonNode analyzeStock(Map<String, Object> stockData) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new AnalysisException("DeepSeek API key is not configured");
        }

        String prompt = buildStockAnalysisPrompt(stockData);
        log.info("Sending stock analysis request to DeepSeek LLM for symbol '{}'", stockData.get("symbol"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(properties.getApiKey());

        // Use deepseek-reasoner model for better analysis
        String model = "deepseek-reasoner".equals(properties.getModel()) ? 
                       "deepseek-reasoner" : properties.getModel();

        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                // 强制要求返回标准 JSON
                "response_format", Map.of("type", "json_object"),
                "temperature", 0.2,
                "max_tokens", 2000
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    properties.getApiUrl(), request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("DeepSeek API returned non-success status: {}", response.getStatusCode());
                throw new AnalysisException("DeepSeek API failed with status: " + response.getStatusCode());
            }

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                throw new AnalysisException("DeepSeek API returned empty response");
            }

            return extractAnalysisFromResponse(responseBody);

        } catch (RestClientException ex) {
            log.error("Failed to call DeepSeek API", ex);
            throw new AnalysisException("LLM analysis failed", ex);
        } catch (Exception ex) {
            log.error("Error processing DeepSeek response", ex);
            throw new AnalysisException("Failed to process analysis result", ex);
        }
    }

    @Override
    public DeepSeekDecisionResult generateDecisionNarrative(String systemPrompt, String userPrompt) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            log.warn("DeepSeek API key not configured; using fallback narrative");
            return buildFallbackResult(userPrompt, "DeepSeek API key 未配置");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> payload = Map.of(
                "model", properties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "response_format", Map.of("type", "json_object"),
                "temperature", 0.2
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(properties.getApiUrl(), request, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.warn("DeepSeek API returned non-success status {}", response.getStatusCode());
                return buildFallbackResult(userPrompt, "DeepSeek API 状态码 " + response.getStatusCode().value());
            }
            return mapResponse(response.getBody(), userPrompt);
        } catch (RestClientResponseException ex) {
            log.warn("DeepSeek API responded with error status {} {}", ex.getStatusCode().value(), ex.getStatusText());
            if (ex.getStatusCode().value() == 404) {
                log.warn("DeepSeek endpoint {} not found; check api-url configuration", properties.getApiUrl());
            }
            return buildFallbackResult(userPrompt, String.format("DeepSeek API 错误 %s (%d)", ex.getStatusText(), ex.getStatusCode().value()));
        } catch (RestClientException ex) {
            log.warn("DeepSeek API request failed", ex);
            return buildFallbackResult(userPrompt, "DeepSeek API 请求异常: " + ex.getClass().getSimpleName());
        }
    }

    @Override
    public String chat(String prompt) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new AnalysisException("DeepSeek API key is not configured");
        }

        log.info("Sending chat request to DeepSeek LLM (prompt length: {} chars)", prompt.length());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(properties.getApiKey());

        Map<String, Object> payload = Map.of(
                "model", properties.getModel(),
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.2,
                "max_tokens", 4000
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    properties.getApiUrl(), request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("DeepSeek API returned non-success status: {}", response.getStatusCode());
                throw new AnalysisException("DeepSeek API failed with status: " + response.getStatusCode());
            }

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                throw new AnalysisException("DeepSeek API returned empty response");
            }

            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            // Extract content from response (same logic as analyzeStock)
            JsonNode choices = responseJson.path("choices");
            if (choices.isEmpty()) {
                throw new AnalysisException("DeepSeek response missing 'choices' field");
            }

            JsonNode message = choices.get(0).path("message");
            String content = message.path("content").asText("");

            if (content.isBlank()) {
                throw new AnalysisException("DeepSeek returned empty content");
            }

            log.info("Successfully received chat response from DeepSeek (length: {} chars)", content.length());
            return content;

        } catch (Exception e) {
            log.error("Failed to call DeepSeek chat API", e);
            throw new AnalysisException("DeepSeek chat API call failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String getModelName() {
        return properties.getModel();
    }

    @Override
    public String getProviderName() {
        return "DeepSeek";
    }

    // ==================== Private Helper Methods ====================

    private String buildStockAnalysisPrompt(Map<String, Object> stockData) {
        return String.format(STOCK_ANALYSIS_PROMPT_TEMPLATE,
                stockData.get("symbol"),
                stockData.get("date"),
                stockData.get("timezone"),
                stockData.get("open"),
                stockData.get("close"),
                stockData.get("high"),
                stockData.get("low"),
                stockData.get("volume")
        );
    }

    private JsonNode extractAnalysisFromResponse(String responseBody) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(responseBody);
        
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            throw new AnalysisException("DeepSeek response missing choices");
        }

        JsonNode message = choices.get(0).path("message");
        String content = message.path("content").asText("");

        if (content.isBlank()) {
            throw new AnalysisException("DeepSeek returned empty content");
        }

        // Extract JSON from the response text
        JsonNode extractedJson = extractJsonFromText(content);
        
        if (extractedJson == null) {
            log.warn("Failed to extract JSON from DeepSeek response, returning raw content");
            // Return a wrapper with the raw content
            return objectMapper.createObjectNode()
                    .put("raw_response", content)
                    .put("extraction_failed", true);
        }

        return extractedJson;
    }

    /**
     * Extract the first complete JSON object from text using bracket matching
     * This replicates the JavaScript code from n8n workflow
     */
    private JsonNode extractJsonFromText(String text) {
        int stack = 0;
        int startIndex = -1;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            
            if (c == '{') {
                if (stack == 0) {
                    startIndex = i; // First '{' encountered
                }
                stack++;
            } else if (c == '}') {
                stack--;
                if (stack == 0 && startIndex != -1) {
                    // Found complete JSON
                    String jsonString = text.substring(startIndex, i + 1);
                    try {
                        return objectMapper.readTree(jsonString);
                    } catch (JsonProcessingException ex) {
                        log.warn("Failed to parse extracted JSON: {}", ex.getMessage());
                        return null;
                    }
                }
            }
        }

        // No complete JSON found, try to find JSON with regex as fallback
        return extractJsonWithRegex(text);
    }

    /**
     * Fallback method to extract JSON using regex
     */
    private JsonNode extractJsonWithRegex(String text) {
        Pattern pattern = Pattern.compile("\\{[^{}]*(?:\\{[^{}]*\\}[^{}]*)*\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);
        
        while (matcher.find()) {
            String jsonString = matcher.group();
            try {
                return objectMapper.readTree(jsonString);
            } catch (JsonProcessingException ex) {
                // Continue searching
            }
        }
        
        return null;
    }

    private DeepSeekDecisionResult mapResponse(String body, String userPrompt) {
        if (body == null || body.isBlank()) {
            throw new DecisionSupportException("DeepSeek API returned empty body");
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                log.warn("DeepSeek API response missing choices node: {}", body);
                return buildFallbackResult(userPrompt, "DeepSeek API 返回内容缺少 choices 节点");
            }
            JsonNode messageNode = choices.get(0).path("message");
            String content = messageNode.path("content").asText("");
            if (content.isBlank()) {
                return buildFallbackResult(userPrompt, "DeepSeek API 消息内容为空");
            }
            return parseContent(content);
        } catch (JsonProcessingException ex) {
            log.warn("Unable to parse DeepSeek payload", ex);
            return buildFallbackResult(userPrompt, "DeepSeek API 响应解析失败");
        }
    }

    private DeepSeekDecisionResult parseContent(String content) throws JsonProcessingException {
        String trimmed = content.trim();
        if (trimmed.startsWith("{")) {
            JsonNode node = objectMapper.readTree(trimmed);
            DeepSeekDecisionResult result = new DeepSeekDecisionResult();
            result.setNarrative(node.path("narrative").asText(trimmed));
            result.setRecommendedActions(readArray(node.path("recommended_actions")));
            result.setRisksToMonitor(readArray(node.path("risks_to_monitor")));
            return result;
        }
        DeepSeekDecisionResult result = new DeepSeekDecisionResult();
        result.setNarrative(trimmed);
        result.setRecommendedActions(Collections.emptyList());
        result.setRisksToMonitor(Collections.emptyList());
        return result;
    }

    private List<String> readArray(JsonNode node) {
        if (node == null || !node.isArray()) {
            return Collections.emptyList();
        }
        return objectMapper.convertValue(node, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    }

    private DeepSeekDecisionResult buildFallbackResult(String userPrompt, String reason) {
        DeepSeekDecisionResult result = new DeepSeekDecisionResult();
        result.setNarrative(String.format("[LLM 离线] %s。系统提示：%s；用户输入：%s", reason, SYSTEM_PROMPT_FALLBACK, userPrompt));
        result.setRecommendedActions(List.of(
                "与业务与运营团队确认资源与优先级，聚焦关键里程碑",
                "先在单一业务单元做小范围验证，再分阶段推广"
        ));
        result.setRisksToMonitor(List.of(
                "执行计划不明确导致推进偏离目标",
                "若现金流不稳且宏观预期恶化，可能出现资金压力"
        ));
        return result;
    }
}
