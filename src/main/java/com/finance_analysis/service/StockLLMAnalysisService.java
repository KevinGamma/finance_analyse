package com.finance_analysis.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Service for analyzing stock data using LLM
 * 
 * 此服务作为股票分析的门面（Facade），委托给具体的 LLM 实现
 * 保持向后兼容，同时利用抽象的 LLMService 接口
 * 
 * 优势：
 * - 通过依赖注入 LLMService 接口，可以轻松切换不同的 LLM 提供商
 * - 无需修改业务代码即可更换模型
 * - 支持多种 LLM: DeepSeek, OpenAI GPT, Claude, 文心一言等
 * 
 * 使用示例：
 * 如果想切换到 OpenAI GPT，只需：
 * 1. 创建 OpenAILLMService implements LLMService
 * 2. 添加 @Primary 注解
 * 3. 配置 OpenAI API Key
 * 无需修改此类或 StockAnalysisService
 */
@Service
public class StockLLMAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(StockLLMAnalysisService.class);

    private final LLMService llmService;

    /**
     * 构造函数：通过依赖注入获取 LLM 服务
     * Spring 会自动注入标记为 @Primary 的实现（当前为 DeepSeekLLMService）
     * 
     * @param llmService LLM 服务接口实现
     */
    public StockLLMAnalysisService(LLMService llmService) {
        this.llmService = llmService;
        log.info("StockLLMAnalysisService initialized with LLM provider: {} (model: {})", 
                 llmService.getProviderName(), llmService.getModelName());
    }

    /**
     * Analyze stock data using the configured LLM service
     * 
     * @param stockData Extracted stock price data
     *                  Required fields: symbol, date, timezone, open, close, high, low, volume
     * @return JsonNode containing the analysis result
     */
    public JsonNode analyzeStock(Map<String, Object> stockData) {
        log.debug("Delegating stock analysis to {} LLM service", llmService.getProviderName());
        return llmService.analyzeStock(stockData);
    }
}
