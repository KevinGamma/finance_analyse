package com.finance_analysis.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.finance_analysis.dto.NewsAnalysisResponse;
import com.finance_analysis.exception.AnalysisException;
import com.finance_analysis.mapper.NewsAnalysisMapper;
import com.finance_analysis.model.NewsAnalysisRecord;

/**
 * Service for analyzing news keywords.
 * Integrates NewsAPI for fetching news and LLM for analysis.
 * Replaces previous n8n workflow integration.
 */
@Service
public class NewsAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(NewsAnalysisService.class);
    private static final int DEFAULT_HISTORY_LIMIT = 10;

    private final NewsAnalysisMapper newsAnalysisMapper;
    private final NewsAPIService newsAPIService;
    private final NewsLLMAnalysisService newsLLMAnalysisService;
    private final ObjectMapper objectMapper;

    public NewsAnalysisService(NewsAnalysisMapper newsAnalysisMapper,
                               NewsAPIService newsAPIService,
                               NewsLLMAnalysisService newsLLMAnalysisService,
                               ObjectMapper objectMapper) {
        this.newsAnalysisMapper = newsAnalysisMapper;
        this.newsAPIService = newsAPIService;
        this.newsLLMAnalysisService = newsLLMAnalysisService;
        this.objectMapper = objectMapper;
    }

    /**
     * Analyzes a keyword by fetching news and performing LLM analysis.
     * 
     * @param keyword the search keyword
     * @param userId the user ID
     * @return news analysis response
     * @throws AnalysisException if analysis fails
     */
    public NewsAnalysisResponse analyzeKeyword(String keyword, Long userId) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        if (normalizedKeyword.isEmpty()) {
            throw new AnalysisException("Keyword is required");
        }

        log.info("Starting news analysis for keyword: '{}', userId: {}", normalizedKeyword, userId);

        String rawResponse;
        JsonNode analysisNode;

        try {
            // Step 1: Fetch news from NewsAPI
            log.debug("Fetching news from NewsAPI for keyword: '{}'", normalizedKeyword);
            JsonNode newsResponse = newsAPIService.fetchNews(normalizedKeyword);

            // Step 2: Check if articles exist
            if (!newsLLMAnalysisService.hasValidArticles(newsResponse)) {
                log.warn("No news articles found for keyword: '{}'", normalizedKeyword);
                ObjectNode noNewsNode = objectMapper.createObjectNode();
                noNewsNode.put("message", "未找到相关新闻");
                noNewsNode.put("keyword", normalizedKeyword);
                analysisNode = noNewsNode;
                rawResponse = analysisNode.toString();
            } else {
                // Step 3: Analyze news with LLM
                int articleCount = newsLLMAnalysisService.getArticleCount(newsResponse);
                log.debug("Analyzing {} articles with LLM for keyword: '{}'", articleCount, normalizedKeyword);
                
                String llmAnalysis = newsLLMAnalysisService.analyzeNews(newsResponse, normalizedKeyword);

                // Step 4: Build response
                ObjectNode resultNode = objectMapper.createObjectNode();
                resultNode.put("keyword", normalizedKeyword);
                resultNode.put("article_count", articleCount);
                resultNode.put("analysis", llmAnalysis);
                resultNode.put("analyzed_at", LocalDateTime.now().toString());

                analysisNode = resultNode;
                rawResponse = analysisNode.toString();
                log.info("Successfully completed news analysis for keyword: '{}'", normalizedKeyword);
            }

        } catch (AnalysisException ex) {
            log.error("Analysis failed for keyword: '{}'", normalizedKeyword, ex);
            ObjectNode errorNode = objectMapper.createObjectNode();
            errorNode.put("error", ex.getMessage());
            errorNode.put("keyword", normalizedKeyword);
            analysisNode = errorNode;
            rawResponse = analysisNode.toString();
        } catch (Exception ex) {
            log.error("Unexpected error during news analysis for keyword: '{}'", normalizedKeyword, ex);
            ObjectNode errorNode = objectMapper.createObjectNode();
            errorNode.put("error", "分析过程中发生错误: " + ex.getMessage());
            errorNode.put("keyword", normalizedKeyword);
            analysisNode = errorNode;
            rawResponse = analysisNode.toString();
        }

        // Step 5: Persist to database
        NewsAnalysisRecord record = new NewsAnalysisRecord();
        record.setUserId(userId);
        record.setKeyword(normalizedKeyword);
        record.setRawResponse(rawResponse);
        record.setRequestedAt(LocalDateTime.now());
        newsAnalysisMapper.insert(record);

        return new NewsAnalysisResponse(record.getId(), normalizedKeyword, analysisNode, record.getRequestedAt());
    }

    /**
     * Fetches recent news analysis history for a user.
     * 
     * @param userId the user ID
     * @return list of recent analysis responses
     */
    public List<NewsAnalysisResponse> fetchRecentHistory(Long userId) {
        return newsAnalysisMapper.findRecent(userId, DEFAULT_HISTORY_LIMIT)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== Private Helper Methods ====================

    /**
     * Converts a database record to a response DTO.
     * 
     * @param record the database record
     * @return news analysis response
     */
    private NewsAnalysisResponse toResponse(NewsAnalysisRecord record) {
        JsonNode analysisNode = parseResponse(record.getRawResponse());
        return new NewsAnalysisResponse(record.getId(), record.getKeyword(), analysisNode, record.getRequestedAt());
    }

    /**
     * Parses raw response string into JsonNode.
     * 
     * @param rawResponse the raw response string
     * @return parsed JsonNode
     */
    private JsonNode parseResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(rawResponse);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse raw response as JSON, wrapping in object", ex);
            ObjectNode wrapper = objectMapper.createObjectNode();
            wrapper.put("rawResponse", rawResponse);
            return wrapper;
        }
    }
}
