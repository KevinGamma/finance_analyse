package com.finance_analysis.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for NewsAPI integration.
 * NewsAPI provides news articles from various sources worldwide.
 * 
 * @see <a href="https://newsapi.org/docs">NewsAPI Documentation</a>
 */
@Component
@ConfigurationProperties(prefix = "newsapi")
public class NewsAPIProperties {

    /**
     * Base URL for NewsAPI endpoints
     * Default: https://newsapi.org/v2/everything
     */
    private String url = "https://newsapi.org/v2/everything";

    /**
     * API key for NewsAPI authentication
     * Obtain from: https://newsapi.org/register
     */
    private String apiKey;

    /**
     * Default sort order for news results
     * Options: relevancy, popularity, publishedAt
     * Default: popularity
     */
    private String sortBy = "popularity";

    /**
     * Default page size for news results
     * Range: 1-100
     * Default: 20
     */
    private int pageSize = 20;

    /**
     * Request timeout in seconds
     * Default: 30
     */
    private int timeoutSeconds = 30;

    /**
     * Enable mock mode (for testing or when NewsAPI is unavailable)
     * Default: false
     */
    private boolean mockMode = false;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public boolean isMockMode() {
        return mockMode;
    }

    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
}
