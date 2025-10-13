package com.finance_analysis.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.finance_analysis.dto.IntradayTimeSeriesResponse;
import com.finance_analysis.dto.StockAnalysisRequest;
import com.finance_analysis.dto.StockAnalysisResponse;
import com.finance_analysis.dto.StockSuggestion;
import com.finance_analysis.dto.UserDto;
import com.finance_analysis.service.AuthService;
import com.finance_analysis.service.IntradayMarketDataService;
import com.finance_analysis.service.StockAnalysisService;
import com.finance_analysis.service.StockSymbolSearchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/stocks")
@Validated
public class StockAnalysisController {

    private final StockAnalysisService stockAnalysisService;
    private final IntradayMarketDataService intradayMarketDataService;
    private final AuthService authService;
    private final StockSymbolSearchService stockSymbolSearchService;

    public StockAnalysisController(StockAnalysisService stockAnalysisService,
                                   IntradayMarketDataService intradayMarketDataService,
                                   AuthService authService,
                                   StockSymbolSearchService stockSymbolSearchService) {
        this.stockAnalysisService = stockAnalysisService;
        this.intradayMarketDataService = intradayMarketDataService;
        this.authService = authService;
        this.stockSymbolSearchService = stockSymbolSearchService;
    }

    @PostMapping("/analysis")
    public StockAnalysisResponse analyze(@Valid @RequestBody StockAnalysisRequest request,
                                         @RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        String stockCode = request.getStockCode().toUpperCase();
        return stockAnalysisService.analyzeStockCode(stockCode, request.getAnalysisType(), user.getId());
    }

    @GetMapping("/history")
    public List<StockAnalysisResponse> history(@RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        return stockAnalysisService.fetchRecentHistory(user.getId());
    }

    @GetMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyzeRaw(@RequestParam("code") String code,
                                             @RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.requireUser(authorization);
        String body = stockAnalysisService.analyzeSingleStockRaw(code);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
    }

    @GetMapping("/intraday")
    public IntradayTimeSeriesResponse intraday(@RequestParam("symbol") String symbol,
                                               @RequestParam("interval") String interval,
                                               @RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.requireUser(authorization);
        return intradayMarketDataService.fetchIntradaySeries(symbol, interval);
    }

    @GetMapping("/search")
    public List<StockSuggestion> search(@RequestParam("query") String query,
                                        @RequestParam(value = "limit", required = false) Integer limit) {
        return stockSymbolSearchService.search(query, limit);
    }
}
