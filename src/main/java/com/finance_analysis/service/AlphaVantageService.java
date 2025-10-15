package com.finance_analysis.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.config.StockAnalysisProperties;
import com.finance_analysis.exception.AnalysisException;

/**
 * Service for fetching stock market data from Alpha Vantage API
 */
@Service
public class AlphaVantageService {

    private static final Logger log = LoggerFactory.getLogger(AlphaVantageService.class);
    private static final String FUNCTION_TIME_SERIES_DAILY = "TIME_SERIES_DAILY";
    
    private final StockAnalysisProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AlphaVantageService(StockAnalysisProperties properties,
                              RestTemplate restTemplate,
                              ObjectMapper objectMapper) {
        this.properties = properties;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Fetch daily time series data for a stock symbol
     * @param symbol Stock symbol (e.g., "AAPL", "NVDA")
     * @return JsonNode containing the Alpha Vantage response
     */
    public JsonNode fetchDailyTimeSeries(String symbol) {
        if (properties.getAlphaVantageApiKey() == null || properties.getAlphaVantageApiKey().isBlank()) {
            throw new AnalysisException("Alpha Vantage API key is not configured");
        }

        String uri = UriComponentsBuilder
                .fromUri(properties.getAlphaVantageUrl())
                .queryParam("function", FUNCTION_TIME_SERIES_DAILY)
                .queryParam("symbol", symbol)
                .queryParam("apikey", properties.getAlphaVantageApiKey())
                .build(true)
                .toUriString();

        log.info("Fetching daily time series data for symbol '{}' from Alpha Vantage", symbol);

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(uri, String.class);
            
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new AnalysisException("Alpha Vantage API returned status: " + response.getStatusCode());
            }

            String body = response.getBody();
            if (body == null || body.isBlank()) {
                throw new AnalysisException("Alpha Vantage API returned empty response");
            }

            JsonNode jsonResponse = objectMapper.readTree(body);
            
            // Check for API error messages
            if (jsonResponse.has("Error Message")) {
                String errorMsg = jsonResponse.get("Error Message").asText();
                throw new AnalysisException("Alpha Vantage API error: " + errorMsg);
            }
            
            // Check for rate limit
            if (jsonResponse.has("Note")) {
                String note = jsonResponse.get("Note").asText();
                log.warn("Alpha Vantage API rate limit notice: {}", note);
                throw new AnalysisException("Alpha Vantage API rate limit exceeded");
            }

            return jsonResponse;

        } catch (RestClientException ex) {
            log.error("Failed to fetch data from Alpha Vantage for symbol '{}'", symbol, ex);
            throw new AnalysisException("Failed to call Alpha Vantage API", ex);
        } catch (Exception ex) {
            log.error("Error processing Alpha Vantage response for symbol '{}'", symbol, ex);
            throw new AnalysisException("Error processing market data", ex);
        }
    }

    /**
     * Extract the latest stock price data from Alpha Vantage time series response
     * @param timeSeriesResponse The full Alpha Vantage API response
     * @return Map containing extracted stock price data
     */
    public Map<String, Object> extractLatestStockData(JsonNode timeSeriesResponse) {
        try {
            // Get metadata
            JsonNode metadata = timeSeriesResponse.get("Meta Data");
            if (metadata == null) {
                throw new AnalysisException("Missing 'Meta Data' in Alpha Vantage response");
            }

            String symbol = metadata.path("2. Symbol").asText();
            String lastRefreshed = metadata.path("3. Last Refreshed").asText();
            String timezone = metadata.path("5. Time Zone").asText();

            // Get time series data
            JsonNode timeSeries = timeSeriesResponse.get("Time Series (Daily)");
            if (timeSeries == null || timeSeries.isEmpty()) {
                throw new AnalysisException("Missing 'Time Series (Daily)' data in Alpha Vantage response");
            }

            // Get the latest date (first key in the time series)
            String latestDate = timeSeries.fieldNames().next();
            JsonNode latestData = timeSeries.get(latestDate);

            String open = latestData.path("1. open").asText();
            String high = latestData.path("2. high").asText();
            String low = latestData.path("3. low").asText();
            String close = latestData.path("4. close").asText();
            String volume = latestData.path("5. volume").asText();

            // Build the extracted data map
            return Map.of(
                    "symbol", symbol,
                    "date", latestDate,
                    "last_refreshed", lastRefreshed,
                    "timezone", timezone,
                    "open", open,
                    "high", high,
                    "low", low,
                    "close", close,
                    "volume", volume
            );

        } catch (Exception ex) {
            log.error("Failed to extract stock data from Alpha Vantage response", ex);
            throw new AnalysisException("Failed to parse market data", ex);
        }
    }
}
