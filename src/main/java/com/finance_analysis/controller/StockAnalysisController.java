package com.finance_analysis.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance_analysis.dto.AnalysisProgressEvent;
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

    private static final Logger log = LoggerFactory.getLogger(StockAnalysisController.class);

    private final StockAnalysisService stockAnalysisService;
    private final IntradayMarketDataService intradayMarketDataService;
    private final AuthService authService;
    private final StockSymbolSearchService stockSymbolSearchService;
    private final ObjectMapper objectMapper;

    public StockAnalysisController(StockAnalysisService stockAnalysisService,
                                   IntradayMarketDataService intradayMarketDataService,
                                   AuthService authService,
                                   StockSymbolSearchService stockSymbolSearchService,
                                   ObjectMapper objectMapper) {
        this.stockAnalysisService = stockAnalysisService;
        this.intradayMarketDataService = intradayMarketDataService;
        this.authService = authService;
        this.stockSymbolSearchService = stockSymbolSearchService;
        this.objectMapper = objectMapper;
    }

    /**
     * 股票分析接口 - 普通同步响应
     */
    @PostMapping("/analysis")
    public StockAnalysisResponse analyze(@Valid @RequestBody StockAnalysisRequest request,
                                         @RequestHeader(value = "Authorization", required = false) String authorization) {
        UserDto user = authService.requireUser(authorization);
        String stockCode = request.getStockCode().toUpperCase();
        return stockAnalysisService.analyzeStockCode(stockCode, request.getAnalysisType(), user.getId());
    }

    /**
     * 股票分析接口 - Server-Sent Events (SSE) 流式响应
     * 实时推送分析进度：访问AlphaVantage → 数据格式化 → 访问LLM → 提取结果
     * 
     * 前端使用示例：
     * const eventSource = new EventSource('/api/stocks/analysis/stream?stockCode=AAPL&analysisType=STRUCTURED');
     * eventSource.onmessage = (event) => {
     *   const progress = JSON.parse(event.data);
     *   console.log(progress.stageDisplay, progress.progress + '%');
     *   if (progress.stage === 'COMPLETED') {
     *     console.log('结果:', progress.data);
     *     eventSource.close();
     *   }
     * };
     */
    @GetMapping(value = "/analysis/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter analyzeWithProgress(
            @RequestParam("stockCode") String stockCode,
            @RequestParam(value = "analysisType", defaultValue = "STRUCTURED") String analysisType,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        
        UserDto user = authService.requireUser(authorization);
        String normalizedCode = stockCode.toUpperCase();
        
        // 创建 SSE Emitter，超时时间 3 分钟
        SseEmitter emitter = new SseEmitter(180_000L);
        
        // 异步执行分析，避免阻塞主线程
        new Thread(() -> {
            try {
                stockAnalysisService.analyzeStockCodeWithProgress(
                    normalizedCode,
                    analysisType,
                    user.getId(),
                    progressEvent -> {
                        try {
                            // 将进度事件转换为 JSON 并发送
                            String json = objectMapper.writeValueAsString(progressEvent);
                            emitter.send(SseEmitter.event()
                                    .data(json)
                                    .name("progress"));
                            
                            // 如果是完成或错误事件，关闭连接
                            if (progressEvent.getStage() == AnalysisProgressEvent.Stage.COMPLETED ||
                                progressEvent.getStage() == AnalysisProgressEvent.Stage.ERROR) {
                                emitter.complete();
                            }
                        } catch (Exception ex) {
                            log.error("Failed to send SSE event", ex);
                            emitter.completeWithError(ex);
                        }
                    }
                );
            } catch (Exception ex) {
                log.error("Analysis failed in SSE stream", ex);
                try {
                    AnalysisProgressEvent errorEvent = AnalysisProgressEvent.error(normalizedCode, ex.getMessage());
                    String json = objectMapper.writeValueAsString(errorEvent);
                    emitter.send(SseEmitter.event().data(json).name("error"));
                } catch (Exception sendEx) {
                    log.error("Failed to send error event", sendEx);
                }
                emitter.completeWithError(ex);
            }
        }).start();
        
        // 设置超时和错误回调
        emitter.onTimeout(() -> {
            log.warn("SSE connection timeout for stock: {}", normalizedCode);
            emitter.complete();
        });
        
        emitter.onError(throwable -> {
            log.error("SSE connection error for stock: {}", normalizedCode, throwable);
        });
        
        return emitter;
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
