package com.finance_analysis.service;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.config.StockAnalysisProperties;
import com.finance_analysis.dto.StockSuggestion;
import com.finance_analysis.exception.AnalysisException;

@Service
public class StockSymbolSearchService {

    private static final Logger log = LoggerFactory.getLogger(StockSymbolSearchService.class);
    private static final int DEFAULT_LIMIT = 8;
    private static final int MAX_LIMIT = 20;
    private static final Duration CACHE_TTL = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 2;
    private static final Duration RETRY_DELAY = Duration.ofMillis(400);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final StockAnalysisProperties properties;
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public StockSymbolSearchService(RestTemplateBuilder restTemplateBuilder,
                                    ObjectMapper objectMapper,
                                    StockAnalysisProperties properties) {
        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> {
                    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                    factory.setConnectTimeout(5000);
                    factory.setReadTimeout(5000);
                    return factory;
                })
                .build();
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public List<StockSuggestion> search(String keyword, Integer limitOverride) {
        String sanitized = sanitize(keyword);
        int limit = resolveLimit(limitOverride);
        String cacheKey = cacheKey(sanitized);
        List<StockSuggestion> cached = getCached(cacheKey, limit);
        if (cached != null) {
            return cached;
        }

        List<StockSuggestion> primary = fetchFromYahoo(sanitized, limit);
        if (!primary.isEmpty()) {
            putCache(cacheKey, primary);
            return primary;
        }

        List<StockSuggestion> fallback = fetchFromAlphaVantage(sanitized, limit);
        if (!fallback.isEmpty()) {
            log.info("Symbol lookup fallback to Alpha Vantage for query '{}'", sanitized);
            putCache(cacheKey, fallback);
            return fallback;
        }

        return Collections.emptyList();
    }

    private List<StockSuggestion> fetchFromYahoo(String query, int limit) {
        URI requestUri = buildYahooRequestUri(query, limit);
        RestClientException lastException = null;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                ResponseEntity<String> response = restTemplate.getForEntity(requestUri, String.class);
                if (!response.getStatusCode().is2xxSuccessful()) {
                    log.warn("Symbol lookup API responded with status {} for query '{}'", response.getStatusCode().value(), query);
                    return Collections.emptyList();
                }
                String body = response.getBody();
                if (body == null || body.isBlank()) {
                    log.warn("Symbol lookup API returned empty response for query '{}'", query);
                    return Collections.emptyList();
                }
                return parseYahooResponse(body, limit);
            } catch (HttpClientErrorException.TooManyRequests ex) {
                log.warn("Symbol lookup API rate limited query '{}' (attempt {}/{})", query, attempt + 1, MAX_ATTEMPTS);
                if (attempt < MAX_ATTEMPTS - 1) {
                    sleepQuietly(RETRY_DELAY);
                    continue;
                }
                return Collections.emptyList();
            } catch (HttpClientErrorException ex) {
                log.warn("Symbol lookup API responded with status {} for query '{}'", ex.getStatusCode().value(), query);
                return Collections.emptyList();
            } catch (RestClientException ex) {
                lastException = ex;
                log.warn("Symbol lookup request failed for query '{}' (attempt {}/{})", query, attempt + 1, MAX_ATTEMPTS, ex);
                if (attempt < MAX_ATTEMPTS - 1) {
                    sleepQuietly(RETRY_DELAY);
                    continue;
                }
            }
        }
        if (lastException != null) {
            log.warn("Symbol lookup failed for query '{}'", query, lastException);
        }
        return Collections.emptyList();
    }

    private List<StockSuggestion> fetchFromAlphaVantage(String query, int limit) {
        String apiKey = properties.getAlphaVantageApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            log.debug("Alpha Vantage API key not configured; skipping fallback search");
            return Collections.emptyList();
        }
        URI baseUri = properties.getAlphaVantageUrl();
        if (baseUri == null) {
            log.warn("Alpha Vantage base URL is not configured");
            return Collections.emptyList();
        }
        URI requestUri = UriComponentsBuilder.fromUri(baseUri)
                .queryParam("function", "SYMBOL_SEARCH")
                .queryParam("keywords", query)
                .queryParam("apikey", apiKey)
                .build(true)
                .toUri();
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(requestUri, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.warn("Alpha Vantage responded with status {} for query '{}'", response.getStatusCode().value(), query);
                return Collections.emptyList();
            }
            String body = response.getBody();
            if (body == null || body.isBlank()) {
                return Collections.emptyList();
            }
            return parseAlphaVantageResponse(body, limit);
        } catch (RestClientException ex) {
            log.warn("Alpha Vantage symbol search failed for query '{}'", query, ex);
            return Collections.emptyList();
        }
    }

    private URI buildYahooRequestUri(String query, int limit) {
        URI baseUri = properties.getSymbolSearchUrl();
        if (baseUri == null) {
            throw new AnalysisException("Stock symbol search URL is not configured");
        }
        return UriComponentsBuilder.fromUri(baseUri)
                .queryParam("q", query)
                .queryParam("lang", "en-US")
                .queryParam("region", "US")
                .queryParam("quotesCount", limit)
                .queryParam("newsCount", 0)
                .build(true)
                .toUri();
    }

    private List<StockSuggestion> parseYahooResponse(String body, int limit) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode quotes = root.path("quotes");
            List<StockSuggestion> suggestions = new ArrayList<>();
            if (!quotes.isArray()) {
                return suggestions;
            }
            for (JsonNode node : quotes) {
                if (suggestions.size() >= limit) {
                    break;
                }
                String symbol = textOrNull(node, "symbol");
                if (symbol == null || symbol.isBlank()) {
                    continue;
                }
                StockSuggestion suggestion = new StockSuggestion();
                suggestion.setSymbol(symbol.toUpperCase(Locale.ENGLISH));
                suggestion.setShortName(textOrNull(node, "shortname"));
                suggestion.setLongName(textOrNull(node, "longname"));
                suggestion.setExchange(textOrNull(node, "exchDisp"));
                suggestion.setRegion(textOrNull(node, "region"));
                suggestion.setType(textOrNull(node, "quoteType"));
                suggestion.setScore(numberOrNull(node, "score"));
                suggestions.add(suggestion);
            }
            return suggestions;
        } catch (JsonProcessingException ex) {
            log.warn("Unable to parse Yahoo symbol lookup response", ex);
            return Collections.emptyList();
        }
    }

    private List<StockSuggestion> parseAlphaVantageResponse(String body, int limit) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode matches = root.path("bestMatches");
            List<StockSuggestion> suggestions = new ArrayList<>();
            if (!matches.isArray()) {
                return suggestions;
            }
            for (JsonNode node : matches) {
                if (suggestions.size() >= limit) {
                    break;
                }
                String symbol = textOrNull(node, "1. symbol");
                if (symbol == null || symbol.isBlank()) {
                    continue;
                }
                StockSuggestion suggestion = new StockSuggestion();
                suggestion.setSymbol(symbol.toUpperCase(Locale.ENGLISH));
                suggestion.setShortName(textOrNull(node, "2. name"));
                suggestion.setLongName(textOrNull(node, "2. name"));
                suggestion.setType(textOrNull(node, "3. type"));
                suggestion.setRegion(textOrNull(node, "4. region"));
                suggestion.setExchange(textOrNull(node, "4. region"));
                suggestion.setScore(numberOrNull(node, "9. matchScore"));
                suggestions.add(suggestion);
            }
            return suggestions;
        } catch (JsonProcessingException ex) {
            log.warn("Unable to parse Alpha Vantage symbol lookup response", ex);
            return Collections.emptyList();
        }
    }

    private String sanitize(String keyword) {
        if (keyword == null) {
            throw new AnalysisException("Search keyword is required");
        }
        String trimmed = keyword.trim();
        if (trimmed.isEmpty()) {
            throw new AnalysisException("Search keyword is required");
        }
        return trimmed;
    }

    private int resolveLimit(Integer limit) {
        if (limit == null) {
            return DEFAULT_LIMIT;
        }
        return Math.max(1, Math.min(limit, MAX_LIMIT));
    }

    private String cacheKey(String sanitizedQuery) {
        return sanitizedQuery.toLowerCase(Locale.ENGLISH);
    }

    private List<StockSuggestion> getCached(String key, int limit) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        if (Instant.now().isAfter(entry.expiresAt())) {
            cache.remove(key);
            return null;
        }
        return truncate(entry.suggestions(), limit);
    }

    private void putCache(String key, List<StockSuggestion> suggestions) {
        cache.put(key, new CacheEntry(List.copyOf(suggestions), Instant.now().plus(CACHE_TTL)));
    }

    private List<StockSuggestion> truncate(List<StockSuggestion> suggestions, int limit) {
        if (suggestions.size() <= limit) {
            return suggestions;
        }
        return List.copyOf(suggestions.subList(0, limit));
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        String text = value.asText();
        return text == null || text.isBlank() ? null : text;
    }

    private Double numberOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isNumber()) {
            return value.doubleValue();
        }
        try {
            return Double.valueOf(value.asText());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void sleepQuietly(Duration delay) {
        try {
            Thread.sleep(delay.toMillis());
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private record CacheEntry(List<StockSuggestion> suggestions, Instant expiresAt) {
    }
}
