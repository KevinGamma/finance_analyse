package com.finance_analysis.service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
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
import com.finance_analysis.exception.DecisionSupportException;

@Service
public class DeepSeekClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekClient.class);
    private static final String SYSTEM_PROMPT_FALLBACK = "You are the company's internal strategic advisor. Summaries must be written entirely in Simplified Chinese (\u7b80\u4f53\u4e2d\u6587) with narrative plus action items.";

    private final DeepSeekProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public DeepSeekClient(RestTemplateBuilder restTemplateBuilder,
                          DeepSeekProperties properties,
                          ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> {
                    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                    int timeout = Math.max(10, properties.getTimeoutSeconds());
                    factory.setConnectTimeout((int) Duration.ofSeconds(Math.min(timeout, 30)).toMillis());
                    factory.setReadTimeout((int) Duration.ofSeconds(timeout).toMillis());
                    return factory;
                })
                .build();
    }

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
