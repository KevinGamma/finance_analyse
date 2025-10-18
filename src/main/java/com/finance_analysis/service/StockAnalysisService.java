package com.finance_analysis.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.finance_analysis.dto.AnalysisProgressEvent;
import com.finance_analysis.dto.StockAnalysisResponse;
import com.finance_analysis.exception.AnalysisException;
import com.finance_analysis.mapper.StockAnalysisMapper;
import com.finance_analysis.model.StockAnalysisRecord;

@Service
public class StockAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(StockAnalysisService.class);
    private static final int DEFAULT_HISTORY_LIMIT = 10;
    private static final String EMPTY_RESULT_MESSAGE = "分析服务未返回结果，请稍后重试";
    private static final String TYPE_COMPREHENSIVE = "COMPREHENSIVE";
    private static final String TYPE_STRUCTURED = "STRUCTURED";

    private final StockAnalysisMapper stockAnalysisMapper;
    private final ObjectMapper objectMapper;
    private final AlphaVantageService alphaVantageService;
    private final StockLLMAnalysisService llmAnalysisService;

    public StockAnalysisService(StockAnalysisMapper stockAnalysisMapper,
                                ObjectMapper objectMapper,
                                AlphaVantageService alphaVantageService,
                                StockLLMAnalysisService llmAnalysisService) {
        this.stockAnalysisMapper = stockAnalysisMapper;
        this.objectMapper = objectMapper;
        this.alphaVantageService = alphaVantageService;
        this.llmAnalysisService = llmAnalysisService;
    }

    /**
     * Analyze stock code using integrated workflow (Alpha Vantage + LLM)
     * This replaces the previous n8n workflow integration
     */
    public StockAnalysisResponse analyzeStockCode(String stockCode, String analysisType, Long userId) {
        return analyzeStockCodeWithProgress(stockCode, analysisType, userId, null);
    }

    /**
     * Analyze stock code with progress callback support
     * 
     * @param stockCode 股票代码
     * @param analysisType 分析类型
     * @param userId 用户ID
     * @param progressCallback 进度回调函数（可选）
     * @return 分析结果
     */
    public StockAnalysisResponse analyzeStockCodeWithProgress(
            String stockCode, 
            String analysisType, 
            Long userId,
            Consumer<AnalysisProgressEvent> progressCallback) {
        
        String normalizedType = normalizeType(analysisType);
        log.info("Starting integrated stock analysis for '{}' with type '{}'", stockCode, normalizedType);
        
        try {
            // 发送开始事件
            emitProgress(progressCallback, AnalysisProgressEvent.started(stockCode));
            
            // Step 1: Fetch market data from Alpha Vantage (replaces n8n HTTP Request node)
            emitProgress(progressCallback, AnalysisProgressEvent.fetchingData(stockCode));
            JsonNode timeSeriesData = alphaVantageService.fetchDailyTimeSeries(stockCode);
            
            // Step 2: Extract latest stock data and enriched market data (replaces n8n JavaScript code node)
            emitProgress(progressCallback, AnalysisProgressEvent.formattingData(stockCode));
            Map<String, Object> stockData = alphaVantageService.extractLatestStockData(timeSeriesData);
            ObjectNode enrichedMarketData = alphaVantageService.extractEnrichedMarketData(timeSeriesData);
            
            // Step 3: Analyze with LLM (replaces n8n LLM Chain node)
            String modelName = getLLMModelName();
            emitProgress(progressCallback, AnalysisProgressEvent.callingLLM(stockCode, modelName));
            JsonNode analysisResult = llmAnalysisService.analyzeStock(stockData);
            
            // Step 4: Decide payload shape by analysis type
            emitProgress(progressCallback, AnalysisProgressEvent.retrieving(stockCode));
            String rawResponse;
            if (TYPE_COMPREHENSIVE.equals(normalizedType)) {
                // 综合分析：按需求返回纯 LLM JSON（中文键名与固定结构）
                rawResponse = analysisResult.toString();
            } else {
                // 结构化分析：保留增强的市场数据便于前端绘图与指标展示
                ObjectNode mergedResult = mergeAnalysisWithMarketData(enrichedMarketData, analysisResult);
                rawResponse = mergedResult.toString();
            }
            
            // Step 5: Persist and return result
            emitProgress(progressCallback, AnalysisProgressEvent.persisting(stockCode));
            StockAnalysisResponse response = persistAnalysis(stockCode, normalizedType, rawResponse, userId);
            
            // 发送完成事件
            emitProgress(progressCallback, AnalysisProgressEvent.completed(stockCode, response));
            
            return response;
            
        } catch (AnalysisException ex) {
            log.error("Analysis failed for stock '{}': {}", stockCode, ex.getMessage());
            emitProgress(progressCallback, AnalysisProgressEvent.error(stockCode, ex.getMessage()));
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error during stock analysis for '{}'", stockCode, ex);
            emitProgress(progressCallback, AnalysisProgressEvent.error(stockCode, ex.getMessage()));
            throw new AnalysisException("Stock analysis failed: " + ex.getMessage(), ex);
        }
    }

    /**
     * 发送进度事件
     */
    private void emitProgress(Consumer<AnalysisProgressEvent> callback, AnalysisProgressEvent event) {
        if (callback != null) {
            try {
                callback.accept(event);
            } catch (Exception ex) {
                log.warn("Failed to emit progress event: {}", ex.getMessage());
            }
        }
    }

    /**
     * 获取当前使用的 LLM 模型名称
     */
    private String getLLMModelName() {
        try {
            return llmAnalysisService.getClass().getSimpleName().replace("Service", "");
        } catch (Exception ex) {
            return "LLM";
        }
    }

    public List<StockAnalysisResponse> fetchRecentHistory(Long userId) {
        return stockAnalysisMapper.findRecent(userId, DEFAULT_HISTORY_LIMIT)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Analyze single stock and return raw JSON response
     * This is a convenience method for the raw analysis endpoint
     */
    public String analyzeSingleStockRaw(String stockCode) {
        log.info("Performing raw stock analysis for '{}'", stockCode);
        
        try {
            // Step 1: Fetch market data from Alpha Vantage
            JsonNode timeSeriesData = alphaVantageService.fetchDailyTimeSeries(stockCode);
            
            // Step 2: Extract latest stock data
            Map<String, Object> stockData = alphaVantageService.extractLatestStockData(timeSeriesData);
            
            // Step 3: Analyze with LLM
            JsonNode analysisResult = llmAnalysisService.analyzeStock(stockData);
            
            // Step 4: Return raw JSON string
            return analysisResult.toString();
            
        } catch (AnalysisException ex) {
            log.error("Raw analysis failed for stock '{}': {}", stockCode, ex.getMessage());
            // Return error JSON
            ObjectNode errorNode = objectMapper.createObjectNode();
            errorNode.put("error", ex.getMessage());
            errorNode.put("stock_code", stockCode);
            errorNode.put("timestamp", LocalDateTime.now(ZoneId.of("UTC"))
                    .format(DateTimeFormatter.ISO_DATE_TIME));
            return errorNode.toString();
        }
    }

    /**
     * Persist analysis result to database
     */
    private StockAnalysisResponse persistAnalysis(String stockCode, String analysisType, String rawResponse, Long userId) {
        JsonNode analysisNode;
        String persistedResponse = rawResponse;
        try {
            analysisNode = ensureAnalysisPresent(rawResponse);
        } catch (AnalysisException ex) {
            log.warn("Analysis service returned empty payload for stock '{}'", stockCode);
            ObjectNode errorNode = objectMapper.createObjectNode();
            errorNode.put("error", ex.getMessage());
            analysisNode = errorNode;
            persistedResponse = errorNode.toString();
        }

        StockAnalysisRecord record = new StockAnalysisRecord();
        record.setUserId(userId);
        record.setStockCode(stockCode);
        record.setAnalysisType(analysisType);
        record.setRawResponse(persistedResponse);
        record.setRequestedAt(LocalDateTime.now());
        stockAnalysisMapper.insert(record);

        return new StockAnalysisResponse(record.getId(), stockCode, analysisType, analysisNode, record.getRequestedAt());
    }

    /**
     * Convert database record to response DTO
     */
    private StockAnalysisResponse toResponse(StockAnalysisRecord record) {
        JsonNode analysisNode;
        try {
            analysisNode = ensureAnalysisPresent(record.getRawResponse());
        } catch (AnalysisException ex) {
            log.warn("Stock analysis history record {} for '{}' contains empty payload", record.getId(), record.getStockCode());
            ObjectNode errorNode = objectMapper.createObjectNode();
            errorNode.put("error", ex.getMessage());
            analysisNode = errorNode;
        }
        String type = normalizeType(record.getAnalysisType());
        return new StockAnalysisResponse(record.getId(), record.getStockCode(), type, analysisNode, record.getRequestedAt());
    }

    private JsonNode ensureAnalysisPresent(String rawResponse) {
        JsonNode analysisNode = parseResponse(rawResponse);
        if (isEmptyAnalysis(rawResponse, analysisNode)) {
            throw new AnalysisException(EMPTY_RESULT_MESSAGE);
        }
        return analysisNode;
    }

    private JsonNode parseResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(rawResponse);
        } catch (JsonProcessingException ex) {
            ObjectNode wrapper = objectMapper.createObjectNode();
            wrapper.put("rawResponse", rawResponse);
            return wrapper;
        }
    }

    private boolean isEmptyAnalysis(String rawResponse, JsonNode analysisNode) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return true;
        }
        if (analysisNode == null || analysisNode.isMissingNode() || analysisNode.isNull()) {
            return true;
        }
        if (analysisNode.isTextual()) {
            return analysisNode.textValue() == null || analysisNode.textValue().trim().isEmpty();
        }
        if (analysisNode.isArray() || analysisNode.isObject()) {
            return analysisNode.size() == 0;
        }
        return false;
    }

    private String normalizeType(String analysisType) {
        if (analysisType == null || analysisType.isBlank()) {
            return TYPE_COMPREHENSIVE;
        }
        String upper = analysisType.trim().toUpperCase();
        return TYPE_STRUCTURED.equals(upper) ? TYPE_STRUCTURED : TYPE_COMPREHENSIVE;
    }

    /**
     * Merge enriched market data from Alpha Vantage with LLM analysis result
     * This ensures frontend receives both calculated indicators and LLM insights
     * 
     * @param enrichedMarketData Data from Alpha Vantage including K-line, indicators, volume
     * @param llmAnalysis LLM-generated analysis
     * @return Merged JSON containing all data needed for frontend display
     */
    private ObjectNode mergeAnalysisWithMarketData(ObjectNode enrichedMarketData, JsonNode llmAnalysis) {
        ObjectNode merged = objectMapper.createObjectNode();
        
        try {
            // Copy all enriched market data (stock info, price_data, technical_analysis, volume_analysis, time_series)
            enrichedMarketData.fieldNames().forEachRemaining(fieldName -> {
                merged.set(fieldName, enrichedMarketData.get(fieldName));
            });
            
            // Merge LLM analysis fields
            if (llmAnalysis != null && llmAnalysis.isObject()) {
                llmAnalysis.fieldNames().forEachRemaining(fieldName -> {
                    JsonNode value = llmAnalysis.get(fieldName);
                    
                    // For overlapping fields, merge intelligently
                    if (merged.has(fieldName)) {
                        JsonNode existing = merged.get(fieldName);
                        
                        // If both are objects, merge fields
                        if (existing.isObject() && value.isObject()) {
                            ObjectNode mergedObject = (ObjectNode) existing;
                            value.fieldNames().forEachRemaining(innerFieldName -> {
                                // LLM analysis overrides calculated values for richer insights
                                mergedObject.set(innerFieldName, value.get(innerFieldName));
                            });
                        } else {
                            // LLM value takes precedence for non-object fields
                            merged.set(fieldName, value);
                        }
                    } else {
                        // New field from LLM, add directly
                        merged.set(fieldName, value);
                    }
                });
            }
            
            log.debug("Successfully merged enriched market data with LLM analysis");
            
        } catch (Exception ex) {
            log.warn("Failed to merge market data with LLM analysis, using enriched data only: {}", ex.getMessage());
        }
        
        return merged;
    }
}
