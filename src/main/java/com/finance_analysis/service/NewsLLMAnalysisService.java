package com.finance_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.finance_analysis.exception.AnalysisException;
import com.finance_analysis.utils.MarkdownCleanupUtils;

/**
 * Service for analyzing news articles using LLM (DeepSeek).
 * Performs financial impact analysis on news content.
 */
@Service
public class NewsLLMAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(NewsLLMAnalysisService.class);

    private final LLMService llmService;

    // Financial analysis prompt template based on n8n workflow
    private static final String FINANCIAL_ANALYSIS_PROMPT_TEMPLATE = 
        "你是一个专门分析市场趋势和公司财务的金融分析师。根据以下新闻文章，提取并分析关键的金融信息。" +
        "重点分析市场趋势、潜在的股市影响，以及与公司或行业相关的财务影响。\n\n" +
        "文章：\n%s\n\n" +
        "执行以下任务：\n" +
        "1. 确定文章中提到的公司或公司。\n" +
        "2. 分析文章中描述的事件对股市的潜在财务影响。\n" +
        "3. 考虑市场趋势、投资者情绪，以及由此事件带来的潜在风险或机会。\n" +
        "4. 总结这篇新闻可能如何影响公司的股价或财务前景。\n" +
        "5. 如果适用，提供有关公司增长、盈利能力和市场定位的见解。\n\n" +
        "确保分析简明扼要、专注，并基于财务推理。提供相关的财务指标或股市数据（如果有或适用）。";

    public NewsLLMAnalysisService(LLMService llmService) {
        this.llmService = llmService;
    }

    /**
     * Analyzes news articles using LLM.
     * 
     * @param newsResponse JsonNode from NewsAPI containing articles
     * @param keyword the search keyword
     * @return LLM analysis result
     * @throws AnalysisException if analysis fails
     */
    public String analyzeNews(JsonNode newsResponse, String keyword) {
        try {
            log.info("Starting LLM analysis for news keyword: {}", keyword);

            // Extract article content
            String articleContent = extractArticleContent(newsResponse);
            if (articleContent == null || articleContent.isEmpty()) {
                log.warn("No article content found for keyword: {}", keyword);
                return "未找到相关新闻文章，无法进行分析。";
            }

            // Build prompt
            String prompt = String.format(FINANCIAL_ANALYSIS_PROMPT_TEMPLATE, articleContent);
            log.debug("Generated prompt for LLM analysis (length: {} chars)", prompt.length());

            // Call LLM
            String llmResponse = llmService.chat(prompt);
            
            if (llmResponse == null || llmResponse.isEmpty()) {
                throw new AnalysisException("LLM returned empty response");
            }

            log.debug("Received LLM response (length: {} chars)", llmResponse.length());

            // Clean Markdown formatting
            String cleanedResponse = MarkdownCleanupUtils.cleanMarkdown(llmResponse);
            
            log.info("Successfully completed LLM analysis for keyword: {}", keyword);
            return cleanedResponse;

        } catch (AnalysisException e) {
            log.error("Analysis failed for keyword: {}", keyword, e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during news analysis for keyword: {}", keyword, e);
            throw new AnalysisException("Unexpected error during news analysis: " + e.getMessage(), e);
        }
    }

    /**
     * Analyzes a specific article text using LLM.
     * 
     * @param articleContent the article content to analyze
     * @param keyword the search keyword
     * @return LLM analysis result
     * @throws AnalysisException if analysis fails
     */
    public String analyzeArticleText(String articleContent, String keyword) {
        try {
            log.info("Starting LLM analysis for article text (keyword: {})", keyword);

            if (articleContent == null || articleContent.isEmpty()) {
                return "文章内容为空，无法进行分析。";
            }

            // Build prompt
            String prompt = String.format(FINANCIAL_ANALYSIS_PROMPT_TEMPLATE, articleContent);

            // Call LLM
            String llmResponse = llmService.chat(prompt);
            
            if (llmResponse == null || llmResponse.isEmpty()) {
                throw new AnalysisException("LLM returned empty response");
            }

            // Clean Markdown formatting
            String cleanedResponse = MarkdownCleanupUtils.cleanMarkdown(llmResponse);
            
            log.info("Successfully completed LLM analysis for article text");
            return cleanedResponse;

        } catch (Exception e) {
            log.error("Error analyzing article text", e);
            throw new AnalysisException("Failed to analyze article text: " + e.getMessage(), e);
        }
    }

    /**
     * Extracts article content from NewsAPI response.
     * Returns the first article's title, description, and content.
     * 
     * @param newsResponse JsonNode from NewsAPI
     * @return formatted article text
     */
    private String extractArticleContent(JsonNode newsResponse) {
        if (!newsResponse.has("articles")) {
            return "";
        }

        JsonNode articles = newsResponse.get("articles");
        if (articles.size() == 0) {
            return "";
        }

        // Get the first article (most relevant based on NewsAPI's sortBy parameter)
        JsonNode article = articles.get(0);

        StringBuilder content = new StringBuilder();
        
        if (article.has("title") && !article.get("title").isNull()) {
            content.append("标题：").append(article.get("title").asText()).append("\n\n");
        }

        if (article.has("description") && !article.get("description").isNull()) {
            content.append("描述：").append(article.get("description").asText()).append("\n\n");
        }

        if (article.has("content") && !article.get("content").isNull()) {
            String articleContent = article.get("content").asText();
            // NewsAPI often truncates content with "[+xxxx chars]", but we use what's available
            content.append("内容：").append(articleContent);
        }

        return content.toString();
    }

    /**
     * Validates if the news response contains valid articles.
     * 
     * @param newsResponse JsonNode from NewsAPI
     * @return true if valid articles exist, false otherwise
     */
    public boolean hasValidArticles(JsonNode newsResponse) {
        if (newsResponse == null || !newsResponse.has("articles")) {
            return false;
        }

        JsonNode articles = newsResponse.get("articles");
        return articles.size() > 0;
    }

    /**
     * Gets the count of articles in the news response.
     * 
     * @param newsResponse JsonNode from NewsAPI
     * @return number of articles
     */
    public int getArticleCount(JsonNode newsResponse) {
        if (newsResponse == null || !newsResponse.has("articles")) {
            return 0;
        }

        return newsResponse.get("articles").size();
    }
}
