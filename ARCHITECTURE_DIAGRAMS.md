# 架构重构对比图

## 重构前架构 (紧耦合)

```
┌─────────────────────────────────────────────────────────┐
│                    Controller 层                         │
│  StockAnalysisController  │  DecisionSupportController  │
└───────────────┬──────────────────────────┬──────────────┘
                │                          │
                ▼                          ▼
┌─────────────────────────────┐  ┌───────────────────────┐
│   StockAnalysisService      │  │ DecisionSupportService│
└───────────────┬─────────────┘  └───────────┬───────────┘
                │                            │
                ▼                            ▼
┌───────────────────────────┐      ┌─────────────────────┐
│ StockLLMAnalysisService   │      │   DeepSeekClient    │
│  (直接调用 DeepSeek API)   │      │  (直接调用 API)      │
└───────────────┬───────────┘      └──────────┬──────────┘
                │                             │
                └──────────┬──────────────────┘
                           ▼
                  ┌──────────────────┐
                  │   DeepSeek API   │
                  │ (硬编码依赖)      │
                  └──────────────────┘

问题：
❌ 紧耦合 - 业务逻辑直接依赖 DeepSeek
❌ 难以更换 - 切换 LLM 需要修改多处代码
❌ 难以测试 - 需要 Mock 具体实现类
❌ 厂商锁定 - 依赖特定 API 结构
```

---

## 重构后架构 (松耦合)

```
┌─────────────────────────────────────────────────────────┐
│                    Controller 层                         │
│  StockAnalysisController  │  DecisionSupportController  │
└───────────────┬──────────────────────────┬──────────────┘
                │                          │
                ▼                          ▼
┌─────────────────────────────┐  ┌───────────────────────┐
│   StockAnalysisService      │  │ DecisionSupportService│
└───────────────┬─────────────┘  └───────────┬───────────┘
                │                            │
                ▼                            ▼
┌───────────────────────────┐      ┌─────────────────────┐
│ StockLLMAnalysisService   │      │   依赖注入           │
│  (门面模式)               │      │                     │
└───────────────┬───────────┘      └──────────┬──────────┘
                │                             │
                └──────────┬──────────────────┘
                           ▼
                  ┌──────────────────┐
                  │   <<interface>>  │
                  │   LLMService     │
                  │                  │
                  │ + analyzeStock() │
                  │ + generateDecisionNarrative() │
                  │ + getModelName() │
                  │ + getProviderName() │
                  └──────────┬───────┘
                             │
                             │ implements
              ┌──────────────┼──────────────┐
              ▼              ▼              ▼
    ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
    │ DeepSeekLLM  │ │  OpenAILLM   │ │  ClaudeLLM   │
    │   Service    │ │   Service    │ │   Service    │
    │  (@Primary)  │ │  (可选)       │ │  (可选)       │
    └──────┬───────┘ └──────┬───────┘ └──────┬───────┘
           │                │                │
           ▼                ▼                ▼
    ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
    │ DeepSeek API │ │  OpenAI API  │ │ Claude API   │
    └──────────────┘ └──────────────┘ └──────────────┘

优势：
✅ 松耦合 - 业务逻辑只依赖接口
✅ 易于更换 - 只需实现接口并添加 @Primary
✅ 易于测试 - Mock 接口即可
✅ 避免锁定 - 可随时切换提供商
✅ 可扩展 - 支持多个 LLM 并存
```

---

## 依赖注入流程

```
启动时：
1. Spring 扫描所有 LLMService 实现
   ├── DeepSeekLLMService (@Primary) ✓
   ├── OpenAILLMService (如果存在)
   └── ClaudeLLMService (如果存在)

2. Spring 创建 Bean 实例
   └── DeepSeekLLMService (因为有 @Primary)

3. 注入到依赖类
   ├── StockLLMAnalysisService
   │   └── private final LLMService llmService; ← 注入
   └── DecisionSupportService
       └── private final LLMService llmService; ← 注入

运行时：
业务代码调用:
  llmService.analyzeStock(data)
          ↓
  实际执行:
  DeepSeekLLMService.analyzeStock(data)
```

---

## 配置驱动架构

```
┌─────────────────────────────────────────┐
│      application.properties             │
│                                         │
│  # 当前配置 (DeepSeek)                   │
│  deepseek.api-key=sk-9f86...           │
│  deepseek.model=deepseek-chat          │
│                                         │
│  # 未来可添加 (OpenAI)                   │
│  # openai.api-key=sk-xxx               │
│  # openai.model=gpt-4-turbo            │
│                                         │
│  # 未来可添加 (Claude)                   │
│  # claude.api-key=sk-xxx               │
│  # claude.model=claude-3-5-sonnet      │
└─────────────────────────────────────────┘
                    ↓
        ┌───────────────────────┐
        │  @ConfigurationProperties │
        ├───────────────────────┤
        │ DeepSeekProperties    │
        │ OpenAIProperties      │
        │ ClaudeProperties      │
        └───────────────────────┘
                    ↓
        ┌───────────────────────┐
        │   LLM Service 实现     │
        ├───────────────────────┤
        │ DeepSeekLLMService    │
        │ OpenAILLMService      │
        │ ClaudeLLMService      │
        └───────────────────────┘
```

---

## 切换 LLM 提供商流程

### 方式 1: 编译时切换 (@Primary)

```java
// 步骤 1: 创建新实现
@Service
@Primary  // ← 添加这个注解
public class OpenAILLMService implements LLMService {
    // 实现接口方法
}

// 步骤 2: 从旧实现移除 @Primary
@Service
// @Primary  ← 注释掉或删除
public class DeepSeekLLMService implements LLMService {
    // ...
}

// 步骤 3: 重启应用
// 无需修改任何业务代码！
```

### 方式 2: 运行时切换 (策略模式)

```java
@Service
public class LLMServiceSelector {
    private final Map<String, LLMService> services;
    
    public LLMService select(String provider) {
        return services.get(provider);
    }
}

// 使用
LLMService llm = selector.select("OpenAI");
JsonNode result = llm.analyzeStock(data);
```

### 方式 3: 配置文件切换

```properties
# application.properties
llm.provider=deepseek  # 或 openai, claude

# 在代码中读取配置
@Value("${llm.provider}")
private String provider;
```

---

## 数据流对比

### 重构前：
```
Request → Controller → Service → StockLLMAnalysisService
                                        ↓
                                  直接调用 DeepSeek API
                                        ↓
                                   JSON 响应
                                        ↓
                                  手动解析 JSON
                                        ↓
                                   Response
```

### 重构后：
```
Request → Controller → Service → StockLLMAnalysisService
                                        ↓
                                  llmService (接口)
                                        ↓
                                  DeepSeekLLMService (实现)
                                        ↓
                                  调用 DeepSeek API
                                        ↓
                                  统一的 JSON 解析
                                        ↓
                                  JsonNode (标准格式)
                                        ↓
                                   Response
```

---

## 测试架构对比

### 重构前：
```java
@Test
void testStockAnalysis() {
    // 需要 Mock 具体实现
    StockLLMAnalysisService service = Mockito.mock(StockLLMAnalysisService.class);
    // 或者需要启动完整的 Spring Context
}
```

### 重构后：
```java
@Test
void testStockAnalysis() {
    // 只需 Mock 接口
    LLMService mockLLM = Mockito.mock(LLMService.class);
    Mockito.when(mockLLM.analyzeStock(any())).thenReturn(mockResult);
    
    // 创建被测试类
    StockLLMAnalysisService service = new StockLLMAnalysisService(mockLLM);
    
    // 执行测试
    JsonNode result = service.analyzeStock(testData);
    
    // 验证结果
    assertThat(result).isNotNull();
}
```

---

## 扩展性对比

### 重构前：
```
新增 LLM 提供商需要：
1. 修改 StockLLMAnalysisService 代码 ❌
2. 修改 DecisionSupportService 代码 ❌
3. 添加大量 if-else 判断 ❌
4. 重新测试所有业务逻辑 ❌
5. 可能引入 Bug ❌

估计工作量: 2-3 天
风险: 高
```

### 重构后：
```
新增 LLM 提供商需要：
1. 创建新的实现类 (实现 LLMService) ✅
2. 添加配置类 ✅
3. 添加 @Primary 注解 ✅
4. 业务代码无需修改 ✅
5. 原有测试无需修改 ✅

估计工作量: 2-4 小时
风险: 低
```

---

## 未来扩展示例

### 支持 A/B 测试
```java
@Service
public class ABTestLLMService implements LLMService {
    private final DeepSeekLLMService deepSeek;
    private final OpenAILLMService openAI;
    
    @Override
    public JsonNode analyzeStock(Map<String, Object> data) {
        // 随机选择 50% 使用 DeepSeek, 50% 使用 OpenAI
        if (Math.random() < 0.5) {
            return deepSeek.analyzeStock(data);
        } else {
            return openAI.analyzeStock(data);
        }
    }
}
```

### 支持降级策略
```java
@Service
@Primary
public class FallbackLLMService implements LLMService {
    private final List<LLMService> llmServices;
    
    @Override
    public JsonNode analyzeStock(Map<String, Object> data) {
        for (LLMService llm : llmServices) {
            try {
                return llm.analyzeStock(data);
            } catch (Exception e) {
                log.warn("LLM {} failed, trying next", llm.getProviderName());
            }
        }
        throw new AnalysisException("All LLM services failed");
    }
}
```

### 支持结果聚合
```java
@Service
public class EnsembleLLMService implements LLMService {
    private final List<LLMService> llmServices;
    
    @Override
    public JsonNode analyzeStock(Map<String, Object> data) {
        // 调用多个 LLM，取平均或投票
        List<JsonNode> results = llmServices.stream()
            .map(llm -> llm.analyzeStock(data))
            .collect(Collectors.toList());
            
        return aggregateResults(results);
    }
}
```

---

*文档更新时间: 2025-10-15*  
*版本: 1.0*
