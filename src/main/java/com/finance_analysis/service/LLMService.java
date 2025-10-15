package com.finance_analysis.service;

import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.finance_analysis.dto.DeepSeekDecisionResult;

/**
 * 大语言模型服务接口
 * 定义了与 LLM 交互的统一接口，便于未来更换不同的 LLM 提供商
 * 
 * 支持的模型提供商：
 * - DeepSeek (当前实现)
 * - 未来可扩展：OpenAI GPT、Claude、文心一言、通义千问等
 */
public interface LLMService {

    /**
     * 分析股票数据并生成投资建议
     * 
     * @param stockData 股票市场数据，包含价格、成交量等信息
     *                  必需字段: symbol, date, timezone, open, close, high, low, volume
     * @return JsonNode 包含完整分析结果的 JSON 对象
     *         返回格式包含: 股票基本信息、技术分析、投资建议、风险评估等
     * @throws com.finance_analysis.exception.AnalysisException 当分析失败时
     */
    JsonNode analyzeStock(Map<String, Object> stockData);

    /**
     * 生成决策支持叙述
     * 用于投资决策支持场景，生成结构化的决策建议
     * 
     * @param systemPrompt 系统提示词，定义 AI 的角色和行为规范
     * @param userPrompt 用户输入的问题或场景描述
     * @return DeepSeekDecisionResult 包含决策叙述、建议行动和风险监控项
     * @throws com.finance_analysis.exception.DecisionSupportException 当生成失败时
     */
    DeepSeekDecisionResult generateDecisionNarrative(String systemPrompt, String userPrompt);

    /**
     * 获取当前使用的模型名称
     * 
     * @return 模型名称，例如 "deepseek-chat", "gpt-4", "claude-3" 等
     */
    String getModelName();

    /**
     * 通用聊天接口
     * 发送提示词到 LLM 并获取响应
     * 
     * @param prompt 用户提示词
     * @return LLM 的响应文本
     * @throws com.finance_analysis.exception.AnalysisException 当调用失败时
     */
    String chat(String prompt);

    /**
     * 获取 LLM 提供商名称
     * 
     * @return 提供商名称，例如 "DeepSeek", "OpenAI", "Anthropic" 等
     */
    String getProviderName();
}
