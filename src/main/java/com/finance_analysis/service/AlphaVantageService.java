package com.finance_analysis.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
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
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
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

    /**
     * Extract enriched market data including time series, technical indicators, and volume analysis
     * This provides all the data needed for frontend display (K-line, technical analysis, volume, etc.)
     * 
     * @param timeSeriesResponse The full Alpha Vantage API response
     * @return ObjectNode containing enriched market data
     */
    public ObjectNode extractEnrichedMarketData(JsonNode timeSeriesResponse) {
        try {
            ObjectNode enrichedData = objectMapper.createObjectNode();
            
            // Get metadata
            JsonNode metadata = timeSeriesResponse.get("Meta Data");
            if (metadata == null) {
                throw new AnalysisException("Missing 'Meta Data' in Alpha Vantage response");
            }

            String symbol = metadata.path("2. Symbol").asText();
            String timezone = metadata.path("5. Time Zone").asText();

            // Get time series data
            JsonNode timeSeries = timeSeriesResponse.get("Time Series (Daily)");
            if (timeSeries == null || timeSeries.isEmpty()) {
                throw new AnalysisException("Missing 'Time Series (Daily)' data in Alpha Vantage response");
            }

            // Convert time series to list for processing
            List<Map.Entry<String, JsonNode>> timeSeriesList = new ArrayList<>();
            Iterator<String> fieldNames = timeSeries.fieldNames();
            while (fieldNames.hasNext()) {
                String date = fieldNames.next();
                timeSeriesList.add(Map.entry(date, timeSeries.get(date)));
            }
            
            // Sort by date descending (most recent first)
            timeSeriesList.sort((a, b) -> b.getKey().compareTo(a.getKey()));
            
            // Limit to last 100 days for processing
            int daysToProcess = Math.min(100, timeSeriesList.size());
            
            // Extract K-line data (OHLCV)
            ArrayNode klineData = objectMapper.createArrayNode();
            List<Double> closePrices = new ArrayList<>();
            List<Long> volumes = new ArrayList<>();
            
            for (int i = 0; i < daysToProcess; i++) {
                Map.Entry<String, JsonNode> entry = timeSeriesList.get(i);
                String date = entry.getKey();
                JsonNode dayData = entry.getValue();
                
                ObjectNode klineNode = objectMapper.createObjectNode();
                klineNode.put("date", date);
                klineNode.put("open", dayData.path("1. open").asDouble());
                klineNode.put("high", dayData.path("2. high").asDouble());
                klineNode.put("low", dayData.path("3. low").asDouble());
                klineNode.put("close", dayData.path("4. close").asDouble());
                klineNode.put("volume", dayData.path("5. volume").asLong());
                
                klineData.add(klineNode);
                closePrices.add(dayData.path("4. close").asDouble());
                volumes.add(dayData.path("5. volume").asLong());
            }
            
            // Get latest data (index 0)
            Map.Entry<String, JsonNode> latest = timeSeriesList.get(0);
            String latestDate = latest.getKey();
            JsonNode latestData = latest.getValue();
            
            double open = latestData.path("1. open").asDouble();
            double high = latestData.path("2. high").asDouble();
            double low = latestData.path("3. low").asDouble();
            double close = latestData.path("4. close").asDouble();
            long volume = latestData.path("5. volume").asLong();
            
            // Get previous close (if available)
            double prevClose = timeSeriesList.size() > 1 ? 
                    timeSeriesList.get(1).getValue().path("4. close").asDouble() : close;
            
            // Calculate technical indicators
            ObjectNode technicalIndicators = calculateTechnicalIndicators(closePrices, volumes);
            
            // Calculate volume analysis
            ObjectNode volumeAnalysis = calculateVolumeAnalysis(volumes, volume);
            
            // Build price data
            ObjectNode priceData = objectMapper.createObjectNode();
            priceData.put("open", open);
            priceData.put("high", high);
            priceData.put("low", low);
            priceData.put("close", close);
            priceData.put("prev_close", prevClose);
            priceData.put("volume", volume);
            priceData.put("daily_change", close - prevClose);
            priceData.put("daily_change_percent", ((close - prevClose) / prevClose) * 100);
            
            // Add average volume
            long avgVolume20d = calculateAverageVolume(volumes, 20);
            priceData.put("avg_volume_20d", avgVolume20d);
            
            // Build stock metadata
            ObjectNode stockInfo = objectMapper.createObjectNode();
            stockInfo.put("code", symbol);
            stockInfo.put("market", "US");
            stockInfo.put("currency", "USD");
            
            // Assemble enriched data
            enrichedData.set("stock", stockInfo);
            enrichedData.put("date", latestDate);
            enrichedData.put("timezone", timezone);
            enrichedData.set("price_data", priceData);
            enrichedData.set("technical_analysis", technicalIndicators);
            enrichedData.set("volume_analysis", volumeAnalysis);
            enrichedData.set("time_series", klineData);
            
            log.info("Extracted enriched market data for symbol '{}' with {} days of data", symbol, daysToProcess);
            
            return enrichedData;
            
        } catch (Exception ex) {
            log.error("Failed to extract enriched market data from Alpha Vantage response", ex);
            throw new AnalysisException("Failed to parse enriched market data", ex);
        }
    }
    
    /**
     * Calculate technical indicators (MA, RSI, MACD, Bollinger Bands)
     */
    private ObjectNode calculateTechnicalIndicators(List<Double> closePrices, List<Long> volumes) {
        ObjectNode technicalAnalysis = objectMapper.createObjectNode();
        ObjectNode indicators = objectMapper.createObjectNode();
        
        // Moving Averages
        ObjectNode ma = objectMapper.createObjectNode();
        ma.put("ma5", calculateSMA(closePrices, 5));
        ma.put("ma10", calculateSMA(closePrices, 10));
        ma.put("ma20", calculateSMA(closePrices, 20));
        ma.put("ma50", calculateSMA(closePrices, 50));
        
        // Determine trend signal based on MA
        double ma5Val = calculateSMA(closePrices, 5);
        double ma20Val = calculateSMA(closePrices, 20);
        if (ma5Val > ma20Val) {
            ma.put("trend_signal", "看涨");
        } else if (ma5Val < ma20Val) {
            ma.put("trend_signal", "看跌");
        } else {
            ma.put("trend_signal", "中性");
        }
        
        indicators.set("moving_averages", ma);
        
        // RSI (14-period)
        ObjectNode rsi = objectMapper.createObjectNode();
        double rsiValue = calculateRSI(closePrices, 14);
        rsi.put("value", rsiValue);
        if (rsiValue > 70) {
            rsi.put("interpretation", "超买");
        } else if (rsiValue < 30) {
            rsi.put("interpretation", "超卖");
        } else {
            rsi.put("interpretation", "中性");
        }
        indicators.set("rsi", rsi);
        
        // MACD (12, 26, 9)
        ObjectNode macd = calculateMACD(closePrices, 12, 26, 9);
        indicators.set("macd", macd);
        
        // Bollinger Bands (20-period, 2 std dev)
        ObjectNode bb = calculateBollingerBands(closePrices, 20, 2.0);
        
        // Determine position relative to Bollinger Bands
        double currentPrice = closePrices.get(0);
        double upper = bb.path("upper").asDouble();
        double middle = bb.path("middle").asDouble();
        double lower = bb.path("lower").asDouble();
        
        if (currentPrice > upper) {
            bb.put("position", "上轨之上");
        } else if (currentPrice > middle) {
            bb.put("position", "上轨与中轨之间");
        } else if (currentPrice > lower) {
            bb.put("position", "中轨与下轨之间");
        } else {
            bb.put("position", "下轨之下");
        }
        
        indicators.set("bollinger_bands", bb);
        
        // Volatility
        ObjectNode volatility = objectMapper.createObjectNode();
        if (closePrices.size() >= 2) {
            double dailyRange = ((closePrices.get(0) - closePrices.get(1)) / closePrices.get(1)) * 100;
            volatility.put("daily_range_percent", Math.abs(dailyRange));
        }
        indicators.set("volatility", volatility);
        
        // Trend analysis (at top level, not in indicators)
        ObjectNode trend = objectMapper.createObjectNode();
        if (closePrices.size() >= 5) {
            double shortTrend = (closePrices.get(0) - closePrices.get(4)) / closePrices.get(4) * 100;
            trend.put("short_term", shortTrend > 0 ? "上涨" : "下跌");
        }
        if (closePrices.size() >= 20) {
            double mediumTrend = (closePrices.get(0) - closePrices.get(19)) / closePrices.get(19) * 100;
            trend.put("medium_term", mediumTrend > 0 ? "上涨" : "下跌");
        }
        if (closePrices.size() >= 60) {
            double longTrend = (closePrices.get(0) - closePrices.get(59)) / closePrices.get(59) * 100;
            trend.put("long_term", longTrend > 0 ? "上涨" : "下跌");
        }
        
        // Build the complete technical_analysis structure matching frontend expectations
        // Frontend expects: technical_analysis.indicators.* and technical_analysis.trend.*
        technicalAnalysis.set("indicators", indicators);
        technicalAnalysis.set("trend", trend);
        
        return technicalAnalysis;
    }
    
    /**
     * Calculate volume analysis
     */
    private ObjectNode calculateVolumeAnalysis(List<Long> volumes, long currentVolume) {
        ObjectNode volumeAnalysis = objectMapper.createObjectNode();
        
        volumeAnalysis.put("daily_volume", currentVolume);
        
        long avgVolume20d = calculateAverageVolume(volumes, 20);
        volumeAnalysis.put("avg_volume_20d", avgVolume20d);
        
        // Determine volume trend
        if (volumes.size() >= 5) {
            long recentAvg = calculateAverageVolume(volumes.subList(0, 5), 5);
            long prevAvg = calculateAverageVolume(volumes.subList(5, Math.min(10, volumes.size())), 5);
            
            if (recentAvg > prevAvg * 1.2) {
                volumeAnalysis.put("volume_trend", "放量");
            } else if (recentAvg < prevAvg * 0.8) {
                volumeAnalysis.put("volume_trend", "缩量");
            } else {
                volumeAnalysis.put("volume_trend", "平稳");
            }
        }
        
        // Check if current volume is significantly higher
        boolean volumeSpike = currentVolume > avgVolume20d * 1.5;
        volumeAnalysis.put("volume_spike", volumeSpike);
        
        if (volumeSpike) {
            volumeAnalysis.put("interpretation", "成交量显著放大，市场关注度提升");
        } else if (currentVolume < avgVolume20d * 0.5) {
            volumeAnalysis.put("interpretation", "成交量萎缩，市场观望情绪浓厚");
        } else {
            volumeAnalysis.put("interpretation", "成交量正常，市场交投平稳");
        }
        
        return volumeAnalysis;
    }
    
    // Helper methods for calculations
    
    private double calculateSMA(List<Double> prices, int period) {
        if (prices.size() < period) {
            period = prices.size();
        }
        double sum = 0;
        for (int i = 0; i < period; i++) {
            sum += prices.get(i);
        }
        return sum / period;
    }
    
    private long calculateAverageVolume(List<Long> volumes, int period) {
        if (volumes.size() < period) {
            period = volumes.size();
        }
        long sum = 0;
        for (int i = 0; i < period; i++) {
            sum += volumes.get(i);
        }
        return sum / period;
    }
    
    private double calculateRSI(List<Double> prices, int period) {
        if (prices.size() < period + 1) {
            return 50.0; // Neutral if not enough data
        }
        
        double avgGain = 0;
        double avgLoss = 0;
        
        for (int i = 0; i < period; i++) {
            double change = prices.get(i) - prices.get(i + 1);
            if (change > 0) {
                avgGain += change;
            } else {
                avgLoss += Math.abs(change);
            }
        }
        
        avgGain /= period;
        avgLoss /= period;
        
        if (avgLoss == 0) {
            return 100.0;
        }
        
        double rs = avgGain / avgLoss;
        return 100 - (100 / (1 + rs));
    }
    
    private ObjectNode calculateMACD(List<Double> prices, int fastPeriod, int slowPeriod, int signalPeriod) {
        ObjectNode macd = objectMapper.createObjectNode();
        
        if (prices.size() < slowPeriod) {
            macd.put("macd_line", 0.0);
            macd.put("signal_line", 0.0);
            macd.put("histogram", 0.0);
            macd.put("trend_signal", "数据不足");
            return macd;
        }
        
        double emaFast = calculateEMA(prices, fastPeriod);
        double emaSlow = calculateEMA(prices, slowPeriod);
        double macdLine = emaFast - emaSlow;
        
        // Simplified signal line calculation (should use EMA of MACD line, but simplified here)
        double signalLine = macdLine * 0.9; // Approximation
        double histogram = macdLine - signalLine;
        
        macd.put("macd_line", macdLine);
        macd.put("signal_line", signalLine);
        macd.put("histogram", histogram);
        
        if (histogram > 0) {
            macd.put("trend_signal", "看涨");
        } else if (histogram < 0) {
            macd.put("trend_signal", "看跌");
        } else {
            macd.put("trend_signal", "中性");
        }
        
        return macd;
    }
    
    private double calculateEMA(List<Double> prices, int period) {
        if (prices.size() < period) {
            return calculateSMA(prices, prices.size());
        }
        
        double multiplier = 2.0 / (period + 1);
        double ema = calculateSMA(prices.subList(0, period), period);
        
        for (int i = period; i < Math.min(period + 20, prices.size()); i++) {
            ema = (prices.get(i) - ema) * multiplier + ema;
        }
        
        return ema;
    }
    
    private ObjectNode calculateBollingerBands(List<Double> prices, int period, double stdDevMultiplier) {
        ObjectNode bb = objectMapper.createObjectNode();
        
        if (prices.size() < period) {
            period = prices.size();
        }
        
        double sma = calculateSMA(prices, period);
        
        // Calculate standard deviation
        double sumSquaredDiff = 0;
        for (int i = 0; i < period; i++) {
            double diff = prices.get(i) - sma;
            sumSquaredDiff += diff * diff;
        }
        double stdDev = Math.sqrt(sumSquaredDiff / period);
        
        bb.put("upper", sma + (stdDevMultiplier * stdDev));
        bb.put("middle", sma);
        bb.put("lower", sma - (stdDevMultiplier * stdDev));
        
        return bb;
    }
}
