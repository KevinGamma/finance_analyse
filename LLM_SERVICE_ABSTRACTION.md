# LLM 服务抽象层使用说明

## 📋 概述

本项目已将大语言模型（LLM）访问逻辑抽象为接口 `LLMService`，使得未来更换不同的 LLM 提供商变得非常简单。

---

## 🏗️ 架构设计

### 接口层
```
LLMService (接口)
    ├── analyzeStock()           // 股票分析
    ├── generateDecisionNarrative()  // 决策支持
    ├── getModelName()           // 获取模型名称
    └── getProviderName()        // 获取提供商名称
```

### 实现层
```
DeepSeekLLMService (当前默认实现，@Primary)
    └── 实现 LLMService 接口
    └── 使用 DeepSeek API
    └── 模型: deepseek-chat / deepseek-reasoner
```

### 门面层（Facade）
```
StockLLMAnalysisService
    └── 委托给 LLMService 接口
    └── 为股票分析提供简化的 API

DecisionSupportService
    └── 委托给 LLMService 接口  
    └── 为决策支持提供业务逻辑
```

---

## 🔧 配置说明

### application.properties

```properties
# DeepSeek LLM Configuration
deepseek.api-url=${DEEPSEEK_API_URL:https://api.deepseek.com/chat/completions}
deepseek.api-key=${DEEPSEEK_API_KEY:sk-9f86cc0c069e437abf1415f7208fbc23}
deepseek.model=${DEEPSEEK_MODEL:deepseek-chat}
deepseek.timeout-seconds=${DEEPSEEK_TIMEOUT_SECONDS:120}
```

### 环境变量（推荐用于生产环境）

```bash
# Windows PowerShell
$env:DEEPSEEK_API_KEY="sk-9f86cc0c069e437abf1415f7208fbc23"
$env:DEEPSEEK_MODEL="deepseek-reasoner"

# Linux/Mac
export DEEPSEEK_API_KEY="sk-9f86cc0c069e437abf1415f7208fbc23"
export DEEPSEEK_MODEL="deepseek-reasoner"
```

---

## 🔄 如何切换到其他 LLM 提供商

### 示例 1: 切换到 OpenAI GPT

#### 步骤 1: 创建 OpenAI 实现类

```java
package com.finance_analysis.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
// ... 其他导入

/**
 * OpenAI GPT LLM 服务实现
 */
@Service
@Primary  // 设置为默认实现
public class OpenAILLMService implements LLMService {

    private final OpenAIProperties properties;  // 新建配置类
    private final RestTemplate restTemplate;
    
    @Override
    public JsonNode analyzeStock(Map<String, Object> stockData) {
        // 调用 OpenAI API: https://api.openai.com/v1/chat/completions
        // 使用 GPT-4 模型
        // ... 实现逻辑
    }
    
    @Override
    public DeepSeekDecisionResult generateDecisionNarrative(String systemPrompt, String userPrompt) {
        // 调用 OpenAI API
        // ... 实现逻辑
    }
    
    @Override
    public String getModelName() {
        return properties.getModel(); // "gpt-4-turbo"
    }
    
    @Override
    public String getProviderName() {
        return "OpenAI";
    }
}
```

#### 步骤 2: 创建配置类

```java
package com.finance_analysis.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openai")
public class OpenAIProperties {
    private String apiUrl = "https://api.openai.com/v1/chat/completions";
    private String apiKey;
    private String model = "gpt-4-turbo";
    private int timeoutSeconds = 120;
    
    // Getters and Setters
}
```

#### 步骤 3: 添加配置

```properties
# application.properties
openai.api-url=https://api.openai.com/v1/chat/completions
openai.api-key=${OPENAI_API_KEY:your-openai-key}
openai.model=${OPENAI_MODEL:gpt-4-turbo}
openai.timeout-seconds=120
```

#### 步骤 4: 启用配置类

```java
@SpringBootApplication
@EnableConfigurationProperties({
    DeepSeekProperties.class,
    OpenAIProperties.class  // 新增
})
public class FinanceAnalysisApplication {
    // ...
}
```

#### 完成！

- ✅ 无需修改 `StockAnalysisService`
- ✅ 无需修改 `DecisionSupportService`
- ✅ 无需修改 `StockLLMAnalysisService`
- ✅ 只需将 `@Primary` 从 `DeepSeekLLMService` 移到 `OpenAILLMService`

---

### 示例 2: 切换到 Anthropic Claude

```java
@Service
@Primary
public class ClaudeLLMService implements LLMService {
    
    private final ClaudeProperties properties;
    
    @Override
    public JsonNode analyzeStock(Map<String, Object> stockData) {
        // 调用 Anthropic API: https://api.anthropic.com/v1/messages
        // 使用 Claude 3.5 Sonnet
        // ...
    }
    
    @Override
    public String getProviderName() {
        return "Anthropic Claude";
    }
    
    @Override
    public String getModelName() {
        return "claude-3-5-sonnet-20241022";
    }
}
```

配置：
```properties
claude.api-url=https://api.anthropic.com/v1/messages
claude.api-key=${CLAUDE_API_KEY:your-key}
claude.model=claude-3-5-sonnet-20241022
```

---

### 示例 3: 支持多个 LLM 并通过策略模式切换

#### 创建 LLM 选择器

```java
@Service
public class LLMServiceSelector {
    
    private final Map<String, LLMService> llmServices;
    
    public LLMServiceSelector(List<LLMService> services) {
        this.llmServices = services.stream()
            .collect(Collectors.toMap(
                LLMService::getProviderName,
                Function.identity()
            ));
    }
    
    public LLMService selectService(String providerName) {
        return llmServices.getOrDefault(
            providerName,
            llmServices.get("DeepSeek")  // 默认
        );
    }
}
```

#### 在业务代码中使用

```java
@Service
public class StockLLMAnalysisService {
    
    private final LLMServiceSelector llmSelector;
    
    public JsonNode analyzeStock(Map<String, Object> stockData, String provider) {
        LLMService llm = llmSelector.selectService(provider);
        return llm.analyzeStock(stockData);
    }
}
```

#### API 支持选择 LLM

```java
@PostMapping("/api/stocks/analysis")
public StockAnalysisResponse analyzeStock(
    @RequestBody StockAnalysisRequest request,
    @RequestParam(defaultValue = "DeepSeek") String llmProvider
) {
    // 根据 llmProvider 参数选择不同的 LLM
    return stockAnalysisService.analyze(request, llmProvider);
}
```

---

## 🎯 优势总结

### 1. **解耦业务逻辑与 LLM 实现**
- 业务代码只依赖 `LLMService` 接口
- 更换 LLM 提供商不影响业务逻辑

### 2. **易于测试**
```java
@Test
void testStockAnalysis() {
    LLMService mockLLM = Mockito.mock(LLMService.class);
    Mockito.when(mockLLM.analyzeStock(any())).thenReturn(mockResult);
    
    StockLLMAnalysisService service = new StockLLMAnalysisService(mockLLM);
    // 测试业务逻辑
}
```

### 3. **支持多种 LLM 提供商**
- DeepSeek (当前)
- OpenAI GPT
- Anthropic Claude
- Azure OpenAI
- 百度文心一言
- 阿里通义千问
- 腾讯混元
- ...任何符合接口规范的 LLM

### 4. **配置驱动**
通过配置文件或环境变量切换 LLM，无需修改代码：

```properties
# 切换到 DeepSeek
# deepseek.api-key=sk-xxx

# 切换到 OpenAI
# openai.api-key=sk-xxx

# 只需移动 @Primary 注解即可
```

### 5. **降低厂商锁定风险**
- 不依赖特定 LLM 提供商的 SDK
- 可以快速迁移到其他服务商
- 避免单点故障

---

## 🧪 测试建议

### 单元测试

```java
@Test
void testDeepSeekLLMService() {
    DeepSeekLLMService llm = new DeepSeekLLMService(...);
    
    Map<String, Object> stockData = Map.of(
        "symbol", "AAPL",
        "close", "150.00"
    );
    
    JsonNode result = llm.analyzeStock(stockData);
    assertThat(result).isNotNull();
}
```

### 集成测试

```java
@SpringBootTest
class LLMServiceIntegrationTest {
    
    @Autowired
    private LLMService llmService;
    
    @Test
    void testActualAPICall() {
        // 测试真实 API 调用
        JsonNode result = llmService.analyzeStock(realStockData);
        assertThat(result.has("investment_advice")).isTrue();
    }
}
```

---

## 📊 性能对比（预估）

| LLM 提供商 | 平均响应时间 | 成本（每1000 tokens） | 中文支持 |
|-----------|------------|-------------------|----------|
| DeepSeek | 8-12s | $0.14 | ⭐⭐⭐⭐⭐ |
| OpenAI GPT-4 | 5-8s | $30.00 | ⭐⭐⭐⭐ |
| Claude 3.5 | 6-10s | $15.00 | ⭐⭐⭐⭐ |
| 文心一言 | 3-6s | ¥0.012/千tokens | ⭐⭐⭐⭐⭐ |
| 通义千问 | 4-7s | ¥0.008/千tokens | ⭐⭐⭐⭐⭐ |

---

## 🔐 安全建议

### 1. 不要在代码中硬编码 API Key

❌ **错误做法**:
```properties
deepseek.api-key=sk-9f86cc0c069e437abf1415f7208fbc23
```

✅ **正确做法**:
```properties
deepseek.api-key=${DEEPSEEK_API_KEY}
```

### 2. 使用环境变量或密钥管理服务

```bash
# 本地开发
export DEEPSEEK_API_KEY="sk-xxx"

# 生产环境 - 使用 Azure Key Vault
az keyvault secret set --vault-name mykeyvault --name DEEPSEEK-API-KEY --value "sk-xxx"
```

### 3. 定期轮换 API Key

建议每 90 天轮换一次 API Key

---

## 📚 参考资源

- [LLMService 接口文档](./src/main/java/com/finance_analysis/service/LLMService.java)
- [DeepSeekLLMService 实现](./src/main/java/com/finance_analysis/service/DeepSeekLLMService.java)
- [DeepSeek API 文档](https://platform.deepseek.com/api-docs/)
- [OpenAI API 文档](https://platform.openai.com/docs/api-reference)
- [Anthropic Claude 文档](https://docs.anthropic.com/)

---

## ✅ 检查清单

在切换 LLM 提供商前，请确认：

- [ ] 已创建新的 LLM 服务实现类
- [ ] 实现了 `LLMService` 接口的所有方法
- [ ] 添加了对应的配置类（xxxProperties）
- [ ] 在 `application.properties` 中添加了配置
- [ ] 设置了环境变量（生产环境）
- [ ] 添加了 `@Primary` 注解到新实现
- [ ] 从旧实现移除了 `@Primary` 注解
- [ ] 编写了单元测试
- [ ] 进行了集成测试
- [ ] 更新了文档

---

*文档更新时间: 2025-10-15*  
*版本: 1.0*  
*作者: AI Assistant*
