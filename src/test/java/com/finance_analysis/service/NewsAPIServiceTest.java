package com.finance_analysis.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.fasterxml.jackson.databind.JsonNode;
import com.finance_analysis.exception.AnalysisException;

/**
 * Integration test for NewsAPIService.
 * Tests the NewsAPI integration and response parsing.
 */
@SpringBootTest
class NewsAPIServiceTest {

    @Autowired
    private NewsAPIService newsAPIService;

    @Autowired
    private NewsLLMAnalysisService newsLLMAnalysisService;

    @Test
    void testFetchNews_ValidKeyword() {
        // Test fetching news for a valid keyword
        String keyword = "NVIDIA";
        
        JsonNode newsResponse = newsAPIService.fetchNews(keyword);
        
        assertNotNull(newsResponse, "News response should not be null");
        assertTrue(newsResponse.has("status"), "Response should have status field");
        assertEquals("ok", newsResponse.get("status").asText(), "Status should be 'ok'");
        assertTrue(newsResponse.has("articles"), "Response should have articles field");
        
        System.out.println("Successfully fetched news for keyword: " + keyword);
        System.out.println("Total articles: " + newsResponse.get("articles").size());
    }

    @Test
    void testExtractArticleContent() {
        // Test extracting article content
        String keyword = "Tesla";
        
        JsonNode newsResponse = newsAPIService.fetchNews(keyword);
        String articleContent = newsAPIService.extractArticleContent(newsResponse);
        
        assertNotNull(articleContent, "Article content should not be null");
        assertFalse(articleContent.isEmpty(), "Article content should not be empty");
        assertTrue(articleContent.contains("标题"), "Content should contain title");
        
        System.out.println("Extracted article content (first 200 chars):");
        System.out.println(articleContent.substring(0, Math.min(200, articleContent.length())));
    }

    @Test
    void testHasValidArticles() {
        // Test checking if response has valid articles
        String keyword = "Apple";
        
        JsonNode newsResponse = newsAPIService.fetchNews(keyword);
        boolean hasArticles = newsLLMAnalysisService.hasValidArticles(newsResponse);
        
        assertTrue(hasArticles, "Should have valid articles");
        
        int articleCount = newsLLMAnalysisService.getArticleCount(newsResponse);
        assertTrue(articleCount > 0, "Article count should be greater than 0");
        
        System.out.println("Article count: " + articleCount);
    }

    @Test
    void testFetchNews_EmptyKeyword() {
        // Test error handling for empty keyword
        assertThrows(AnalysisException.class, () -> {
            newsAPIService.fetchNews("");
        });
    }

    @Test
    void testFetchNews_WithDateRange() {
        // Test fetching news with date range
        String keyword = "Microsoft";
        String fromDate = "2025-10-01";
        String toDate = "2025-10-15";
        
        JsonNode newsResponse = newsAPIService.fetchNews(keyword, fromDate, toDate);
        
        assertNotNull(newsResponse, "News response should not be null");
        assertTrue(newsResponse.has("articles"), "Response should have articles field");
        
        System.out.println("Successfully fetched news with date range");
    }
}
