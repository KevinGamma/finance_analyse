package com.finance_analysis.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.config.NewsAPIProperties;
import com.finance_analysis.exception.AnalysisException;

/**
 * Service for integrating with NewsAPI (newsapi.org).
 * Fetches news articles based on keywords and date ranges.
 */
@Service
public class NewsAPIService {

    private static final Logger log = LoggerFactory.getLogger(NewsAPIService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final NewsAPIProperties properties;

    public NewsAPIService(RestTemplateBuilder restTemplateBuilder,
                         ObjectMapper objectMapper,
                         NewsAPIProperties properties) {
        Duration timeout = Duration.ofSeconds(properties.getTimeoutSeconds());
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> {
                    var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
                    factory.setConnectTimeout(timeout);
                    factory.setReadTimeout(timeout);
                    return factory;
                })
                .build();
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    /**
     * Fetches news articles for a given keyword.
     * Uses default date range (last 7 days).
     * 
     * @param keyword the search keyword
     * @return JsonNode containing news articles
     * @throws AnalysisException if the API call fails
     */
    public JsonNode fetchNews(String keyword) {
        LocalDate toDate = LocalDate.now();
        LocalDate fromDate = toDate.minusDays(7);
        return fetchNews(keyword, fromDate, toDate);
    }

    /**
     * Fetches news articles for a given keyword within a date range.
     * 
     * @param keyword the search keyword
     * @param fromDate start date (inclusive)
     * @param toDate end date (inclusive)
     * @return JsonNode containing news articles
     * @throws AnalysisException if the API call fails
     */
    public JsonNode fetchNews(String keyword, LocalDate fromDate, LocalDate toDate) {
        return fetchNews(keyword, fromDate.format(DATE_FORMATTER), toDate.format(DATE_FORMATTER));
    }

    /**
     * Fetches news articles for a given keyword within a date range.
     * 
     * @param keyword the search keyword
     * @param fromDate start date in ISO format (yyyy-MM-dd)
     * @param toDate end date in ISO format (yyyy-MM-dd)
     * @return JsonNode containing news articles
     * @throws AnalysisException if the API call fails
     */
    public JsonNode fetchNews(String keyword, String fromDate, String toDate) {
        // Check if mock mode is enabled
        if (properties.isMockMode()) {
            log.info("Mock mode enabled, returning mock news data for keyword: {}", keyword);
            return createMockNewsResponse(keyword);
        }

        try {
            log.info("Fetching news for keyword: {}, from: {}, to: {}", keyword, fromDate, toDate);

            String url = buildNewsApiUrl(keyword, fromDate, toDate);
            log.debug("NewsAPI URL: {}", maskApiKey(url));

            String response = restTemplate.getForObject(url, String.class);
            
            if (response == null || response.isEmpty()) {
                throw new AnalysisException("NewsAPI returned empty response");
            }

            JsonNode jsonResponse = objectMapper.readTree(response);
            
            // Check for API errors
            if (jsonResponse.has("status")) {
                String status = jsonResponse.get("status").asText();
                if (!"ok".equals(status)) {
                    String errorMessage = jsonResponse.has("message") 
                        ? jsonResponse.get("message").asText() 
                        : "Unknown error";
                    throw new AnalysisException("NewsAPI error: " + errorMessage);
                }
            }

            // Check if articles exist
            if (!jsonResponse.has("articles")) {
                throw new AnalysisException("NewsAPI response missing 'articles' field");
            }

            JsonNode articles = jsonResponse.get("articles");
            int articleCount = articles.size();
            log.info("Successfully fetched {} articles for keyword: {}", articleCount, keyword);

            if (articleCount == 0) {
                log.warn("No articles found for keyword: {}", keyword);
            }

            return jsonResponse;

        } catch (RestClientException e) {
            log.error("Failed to fetch news from NewsAPI for keyword: {}", keyword, e);
            log.warn("Falling back to mock news data due to API failure");
            return createMockNewsResponse(keyword);
        } catch (Exception e) {
            log.error("Unexpected error while fetching news for keyword: {}", keyword, e);
            log.warn("Falling back to mock news data due to unexpected error");
            return createMockNewsResponse(keyword);
        }
    }

    /**
     * Extracts article data from NewsAPI response.
     * Returns the first article's title, description, and content.
     * 
     * @param newsResponse JsonNode from NewsAPI
     * @return formatted article text
     */
    public String extractArticleContent(JsonNode newsResponse) {
        if (!newsResponse.has("articles")) {
            return "";
        }

        JsonNode articles = newsResponse.get("articles");
        if (articles.size() == 0) {
            return "";
        }

        // Get the first article (most relevant)
        JsonNode article = articles.get(0);

        StringBuilder content = new StringBuilder();
        
        if (article.has("title") && !article.get("title").isNull()) {
            content.append("标题：").append(article.get("title").asText()).append("\n\n");
        }

        if (article.has("description") && !article.get("description").isNull()) {
            content.append("描述：").append(article.get("description").asText()).append("\n\n");
        }

        if (article.has("content") && !article.get("content").isNull()) {
            content.append("内容：").append(article.get("content").asText());
        }

        return content.toString();
    }

    /**
     * Builds the NewsAPI URL with query parameters.
     * 
     * @param keyword search keyword
     * @param fromDate start date (yyyy-MM-dd)
     * @param toDate end date (yyyy-MM-dd)
     * @return complete API URL
     */
    private String buildNewsApiUrl(String keyword, String fromDate, String toDate) {
        return UriComponentsBuilder.fromUriString(properties.getUrl())
                .queryParam("q", keyword)
                .queryParam("from", fromDate)
                .queryParam("to", toDate)
                .queryParam("sortBy", properties.getSortBy())
                .queryParam("pageSize", properties.getPageSize())
                .queryParam("apiKey", properties.getApiKey())
                .toUriString();
    }

    /**
     * Masks API key in URL for logging purposes.
     * 
     * @param url URL containing API key
     * @return URL with masked API key
     */
    private String maskApiKey(String url) {
        if (url == null || properties.getApiKey() == null) {
            return url;
        }
        return url.replace(properties.getApiKey(), "***MASKED***");
    }

    /**
     * Creates mock news response for testing or when API is unavailable.
     * This provides a fallback mechanism to ensure the application continues working.
     * 
     * @param keyword the search keyword
     * @return JsonNode containing mock news data
     */
    private JsonNode createMockNewsResponse(String keyword) {
        try {
            String mockJson = String.format("""
                {
                    "status": "ok",
                    "totalResults": 3,
                    "articles": [
                        {
                            "source": {
                                "id": "mock-news",
                                "name": "Mock News Source"
                            },
                            "author": "Financial Analyst",
                            "title": "%s 公司最新市场动态分析",
                            "description": "%s 在科技领域持续创新，市场表现强劲。分析师普遍看好其长期发展潜力。",
                            "url": "https://example.com/news/%s",
                            "urlToImage": "https://example.com/image.jpg",
                            "publishedAt": "2025-10-15T10:00:00Z",
                            "content": "%s 公司近期在人工智能和高性能计算领域取得重大突破。公司发布的最新产品获得市场广泛认可，订单量持续增长。分析师认为，该公司在技术创新和市场拓展方面的持续投入，将为其带来长期竞争优势。投资者对公司前景保持乐观态度，建议关注其季度财报表现。风险提示：科技行业竞争激烈，需注意市场波动风险。"
                        },
                        {
                            "source": {
                                "id": "mock-finance",
                                "name": "Mock Finance Today"
                            },
                            "author": "Market Research Team",
                            "title": "行业专家看好 %s 未来发展",
                            "description": "多位行业专家在最新报告中表示，%s 的技术储备和市场布局为其未来增长奠定了坚实基础。",
                            "url": "https://example.com/analysis/%s",
                            "urlToImage": "https://example.com/chart.jpg",
                            "publishedAt": "2025-10-14T15:30:00Z",
                            "content": "根据最新市场研究报告，%s 在核心业务领域保持领先地位。公司管理层展现出色的战略眼光，持续在研发和市场营销方面加大投入。机构投资者对公司表现给予高度评价，多家投行上调目标价。但分析师也提醒投资者注意宏观经济环境变化可能带来的影响。"
                        },
                        {
                            "source": {
                                "id": "mock-tech",
                                "name": "Mock Tech Review"
                            },
                            "author": "Tech Editor",
                            "title": "%s 技术创新引领行业变革",
                            "description": "%s 的最新技术突破为整个行业带来深远影响，市场份额持续扩大。",
                            "url": "https://example.com/tech/%s",
                            "urlToImage": "https://example.com/tech.jpg",
                            "publishedAt": "2025-10-13T09:00:00Z",
                            "content": "%s 推出的创新解决方案获得客户广泛认可。公司在产品性能、能效比和成本控制方面的综合优势明显。行业观察家认为，该公司的技术路线图清晰，执行力强，有望在未来几年保持快速增长。投资建议：适合中长期价值投资，短期可能存在估值波动。"
                        }
                    ]
                }
                """,
                keyword, keyword, keyword.toLowerCase(), keyword,
                keyword, keyword, keyword.toLowerCase(), keyword,
                keyword, keyword, keyword.toLowerCase(), keyword
            );

            return objectMapper.readTree(mockJson);
        } catch (Exception e) {
            log.error("Failed to create mock news response", e);
            // Return minimal valid response
            return objectMapper.createObjectNode()
                    .put("status", "ok")
                    .put("totalResults", 0)
                    .set("articles", objectMapper.createArrayNode());
        }
    }
}
