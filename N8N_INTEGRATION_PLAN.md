# 🔄 N8N 工作流集成计划

## 📊 当前状态分析

### 已集成的功能 ✅

#### 1. **股票结构化分析** (ai_stock_analysis.json)
- **状态**: ✅ 已完全集成到 `StockAnalysisService`
- **端点**: `POST /api/stocks/analysis`
- **功能**:
  - Alpha Vantage API 调用
  - 数据提取和格式化
  - DeepSeek LLM 分析
  - JSON 提取（已集成到 `DeepSeekLLMService`）
  - 结果持久化

**实现位置**:
- `AlphaVantageService.java` - Alpha Vantage API 集成
- `StockAnalysisService.java` - 主要业务逻辑
- `DeepSeekLLMService.java` - LLM 调用和 JSON 提取

---

### 需要集成的功能 ❌

根据 `ai_news_and_strategic.json`，还有以下功能需要集成：

#### 2. **新闻分析** (NewsAPI 集成)
- **状态**: ❌ 仍在调用 n8n
- **n8n 端点**: `GET /news-analysis`
- **目标端点**: `POST /api/news/analysis`
- **功能**:
  - NewsAPI 调用（获取新闻）
  - DeepSeek LLM 分析新闻
  - Markdown 格式清理
  - 结果返回

**N8N 工作流**:
```
Webhook (keyword, fromtime, totime)
  → NewsAPI (获取新闻)
  → DeepSeek LLM (分析新闻影响)
  → 清理 Markdown
  → 返回结果
```

**当前实现**: `NewsAnalysisService.java` 调用 n8n webhook

#### 3. **决策支持分析** (DecisionSupport)
- **状态**: ❌ 仍在调用 n8n  
- **n8n 端点**: 未明确定义（可能在 n8n 中）
- **目标端点**: `POST /api/decision-support/analyze`
- **功能**:
  - 接收用户输入（目标、资金、风险偏好等）
  - DeepSeek LLM 生成决策建议
  - 结果持久化

**当前实现**: `DecisionSupportService.java` 调用 DeepSeek（已集成部分）

---

## 🎯 集成任务清单

### ✅ 任务 1: 新闻分析功能集成 (已完成)

#### ✅ 1.1 创建 NewsAPIService

**文件**: `src/main/java/com/finance_analysis/service/NewsAPIService.java`

**功能**:
- 调用 NewsAPI (https://newsapi.org/v2/everything)
- 参数: `keyword`, `from`, `to`, `sortBy`, `apiKey`
- 返回: 新闻列表 JSON

**代码结构**:
```java
@Service
public class NewsAPIService {
    private final RestTemplate restTemplate;
    private final String apiKey = "f34afd36c1234dacb7d7df5ccca062ec";
    
    public JsonNode fetchNews(String keyword, String from, String to) {
        // 调用 NewsAPI
        // 返回新闻数据
    }
}
```

#### ✅ 1.2 创建 NewsLLMAnalysisService (已完成)

**文件**: `src/main/java/com/finance_analysis/service/NewsLLMAnalysisService.java`

**功能**:
- 接收新闻数据
- 调用 DeepSeek LLM 分析新闻对市场的影响
- Prompt: 根据 n8n 工作流中的 prompt

**代码结构**:
```java
@Service
public class NewsLLMAnalysisService {
    private final LLMService llmService;
    
    public String analyzeNews(JsonNode newsData) {
        // 构建 prompt
        // 调用 LLM
        // 清理 Markdown 格式
        // 返回结果
    }
    
    private String cleanMarkdown(String text) {
        // 清理 Markdown 标记
    }
}
```

#### ✅ 1.3 重构 NewsAnalysisService (已完成)

**修改**: `src/main/java/com/finance_analysis/service/NewsAnalysisService.java`

**功能**:
- 移除 n8n webhook 调用
- 集成 NewsAPIService 和 NewsLLMAnalysisService
- 保持 API 兼容性

**代码结构**:
```java
@Service
public class NewsAnalysisService {
    private final NewsAPIService newsAPIService;
    private final NewsLLMAnalysisService newsLLMAnalysisService;
    private final NewsAnalysisMapper newsAnalysisMapper;
    
    public NewsAnalysisResponse analyzeKeyword(String keyword, Long userId) {
        // 1. 调用 NewsAPIService 获取新闻
        // 2. 调用 NewsLLMAnalysisService 分析新闻
        // 3. 持久化结果
        // 4. 返回响应
    }
}
```

#### ✅ 1.4 配置文件更新 (已完成)

**文件**: `src/main/resources/application.properties`

**添加**:
```properties
# NewsAPI Configuration
news.api.url=https://newsapi.org/v2/everything
news.api.key=f34afd36c1234dacb7d7df5ccca062ec
news.api.sort-by=popularity
```

**创建**: `NewsAPIProperties.java`
```java
@Component
@ConfigurationProperties(prefix = "news.api")
public class NewsAPIProperties {
    private String url;
    private String key;
    private String sortBy;
    // getters and setters
}
```

---

### 任务 2: 决策支持功能完善 (中优先级)

**当前状态**: `DecisionSupportService` 已经集成了 DeepSeek LLM，无需调用 n8n

**需要验证**:
- ✅ LLM 调用是否正常
- ✅ Prompt 是否符合业务需求
- ✅ 结果格式是否正确

**建议**: 添加 Markdown 清理功能（参考 NewsLLMAnalysisService）

---

### 任务 3: 移除 n8n 依赖 (低优先级)

#### 3.1 移除配置
**文件**: `application.properties`

**删除**:
```properties
news.analysis.n8n-url=${NEWS_ANALYSIS_N8N_URL:}
stock.analysis.n8n-url=${STOCK_ANALYSIS_N8N_URL:}
```

#### 3.2 移除配置类
**删除**:
- `NewsAnalysisProperties.n8nUrl` 字段
- `StockAnalysisProperties.n8nUrl` 字段（如果有）

#### 3.3 更新文档
- 更新部署文档，移除 n8n 服务器要求
- 更新架构图，显示直接集成

---

## 📋 实现步骤

### 步骤 1: 创建 NewsAPIService (30 分钟)

```bash
# 创建文件
src/main/java/com/finance_analysis/service/NewsAPIService.java
src/main/java/com/finance_analysis/config/NewsAPIProperties.java

# 更新配置
src/main/resources/application.properties
```

### 步骤 2: 创建 NewsLLMAnalysisService (45 分钟)

```bash
# 创建文件
src/main/java/com/finance_analysis/service/NewsLLMAnalysisService.java

# 实现功能
- LLM 调用
- Prompt 构建
- Markdown 清理
```

### 步骤 3: 重构 NewsAnalysisService (30 分钟)

```bash
# 修改文件
src/main/java/com/finance_analysis/service/NewsAnalysisService.java

# 修改内容
- 移除 n8n 调用
- 集成新服务
- 保持 API 兼容性
```

### 步骤 4: 测试验证 (30 分钟)

```bash
# 启动后端
mvn spring-boot:run

# 测试端点
POST /api/news/analysis
Body: { "keyword": "NVIDIA" }

# 预期响应
{
  "id": 1,
  "keyword": "NVIDIA",
  "analysis": { ... },
  "requestedAt": "2025-10-15T..."
}
```

### 步骤 5: 清理 n8n 依赖 (15 分钟)

```bash
# 移除配置
# 更新文档
# 提交代码
```

---

## 🧪 测试计划

### 单元测试

#### NewsAPIServiceTest
```java
@Test
void testFetchNews() {
    JsonNode news = newsAPIService.fetchNews("NVIDIA", "2025-10-01", "2025-10-15");
    assertNotNull(news);
    assertTrue(news.has("articles"));
}
```

#### NewsLLMAnalysisServiceTest
```java
@Test
void testAnalyzeNews() {
    JsonNode mockNews = createMockNewsData();
    String analysis = newsLLMAnalysisService.analyzeNews(mockNews);
    assertNotNull(analysis);
    assertFalse(analysis.contains("```"));
}
```

#### NewsAnalysisServiceTest
```java
@Test
void testAnalyzeKeyword() {
    NewsAnalysisResponse response = newsAnalysisService.analyzeKeyword("AAPL", 1L);
    assertNotNull(response);
    assertEquals("AAPL", response.getKeyword());
}
```

### 集成测试

#### 端到端测试
```bash
# 1. 启动后端
mvn spring-boot:run

# 2. 测试新闻分析
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"keyword": "NVIDIA"}'

# 3. 验证响应
# - 包含新闻分析
# - 格式正确
# - 没有 Markdown 标记
```

---

## 📊 数据流对比

### 🔴 修改前（使用 n8n）

```
前端请求
    ↓
NewsAnalysisController
    ↓
NewsAnalysisService.analyzeKeyword()
    ↓
RestTemplate → n8n Webhook
    ↓
n8n 工作流:
  → NewsAPI
  → DeepSeek LLM
  → Markdown 清理
    ↓
返回结果
    ↓
持久化
    ↓
返回给前端
```

**问题**:
- ❌ 依赖外部 n8n 服务器
- ❌ 额外的网络延迟
- ❌ 部署复杂度高
- ❌ 调试困难

### 🟢 修改后（直接集成）

```
前端请求
    ↓
NewsAnalysisController
    ↓
NewsAnalysisService.analyzeKeyword()
    ↓
┌────────────────────────┐
│ NewsAPIService         │ → NewsAPI (获取新闻)
└──────────┬─────────────┘
           ↓
┌────────────────────────┐
│ NewsLLMAnalysisService │ → DeepSeek LLM (分析)
│ - cleanMarkdown()      │ → 清理 Markdown
└──────────┬─────────────┘
           ↓
持久化 (NewsAnalysisMapper)
           ↓
返回给前端
```

**优势**:
- ✅ 无外部依赖
- ✅ 更低延迟
- ✅ 部署简单
- ✅ 易于调试和监控
- ✅ 更好的错误处理

---

## 🎯 Prompt 模板

### 新闻分析 Prompt

根据 n8n 工作流，应使用以下 prompt：

```
你是一个专门分析市场趋势和公司财务的金融分析师。根据以下新闻文章，提取并分析关键的金融信息。重点分析市场趋势、潜在的股市影响，以及与公司或行业相关的财务影响。

文章：
标题：{{ article.title }}
描述：{{ article.description }}
内容：{{ article.content }}

执行以下任务：
1. 确定文章中提到的公司或公司。
2. 分析文章中描述的事件对股市的潜在财务影响。
3. 考虑市场趋势、投资者情绪，以及由此事件带来的潜在风险或机会。
4. 总结这篇新闻可能如何影响公司的股价或财务前景。
5. 如果适用，提供有关公司增长、盈利能力和市场定位的见解。

确保分析简明扼要、专注，并基于财务推理。提供相关的财务指标或股市数据（如果有或适用）。
```

### 单日股票分析 Prompt

```
以下是单日交易数据（仅基于此数据做分析）：

{
  "symbol": {{ symbol }},
  "date": {{ date }}
  "open": {{ open }}
  "close": {{ close }}
  "high": {{ high }}
  "low": {{ low }}
  "volume": {{ volume }}
}

任务：你是一个资深量化/股票分析师（专业、客观、结构化），请基于上面单日数据做出清晰、可机器解析的分析报告。请包括并严格按照下面的输出结构返回（JSON 格式）：

输出字段（JSON）：
{
  "标题": "一句话总结价格方向/关键观点（不超过20字）",
  "价格行为": {
    "绝对变化": "<收盘价-开盘价的绝对变化，浮点数>",
    "百分比变化": "<相对开盘价的百分比变化，保留4位小数，单位%>",
    "波动幅度百分比": "<(最高价-最低价)/开盘价 的百分比，保留4位小数，单位%>",
    "解读": "对当日价格走势的简要解读（2-3句）"
  },
  "成交量分析": {
    "成交量": "<成交量整数>",
    "成交量说明": "仅基于当日成交量对市场强弱进行判断"
  },
  "技术信号": {
    "支撑位估算": "基于当日最低价与收盘价估算的短期支撑位",
    "阻力位估算": "基于当日最高价与收盘价估算的短期阻力位",
    "短期偏向建议": "多头 / 空头 / 中性（并给出一句话理由）"
  },
  "风险与后续措施": [
    "列出2-4条仅基于当日数据的风险或注意事项",
    "列出2-4条建议的后续数据或操作"
  ],
  "置信度": "模型仅基于当日数据判断的置信度（低/中/高），并给出一句话说明"
}

额外规则：
- 必须保证输出为有效的 JSON（顶层为对象），不要额外输出无关文本。
- 所有数值字段必须为数字类型（不要当成字符串）。
- 语言：中文。字数控制不要太啰嗦，每个解释控制在1-3句内。
```

---

## ✅ 验证清单

### 功能验证

- [ ] NewsAPIService 正常调用 NewsAPI
- [ ] NewsLLMAnalysisService 正常调用 DeepSeek
- [ ] Markdown 清理功能正常
- [ ] NewsAnalysisService 不再调用 n8n
- [ ] 前端 API 兼容（响应格式不变）
- [ ] 数据库正常持久化
- [ ] 历史记录正常查询

### 性能验证

- [ ] 响应时间 < 30 秒（原 n8n 工作流）
- [ ] 无外部服务依赖
- [ ] 错误处理完善

### 代码质量

- [ ] 代码编译无错误
- [ ] 单元测试通过
- [ ] 集成测试通过
- [ ] 代码符合规范
- [ ] 文档更新完整

---

## 📚 相关文档

- **N8N 工作流文件**:
  - `n8nWorkflowResouce/ai_stock_analysis.json`
  - `n8nWorkflowResouce/ai_news_and_strategic.json`

- **后端代码**:
  - `AlphaVantageService.java` - ✅ 已集成
  - `StockAnalysisService.java` - ✅ 已集成
  - `DeepSeekLLMService.java` - ✅ 已集成
  - `NewsAnalysisService.java` - ❌ 需要重构
  - `DecisionSupportService.java` - ✅ 已集成

- **配置文件**:
  - `application.properties`
  - `NewsAPIProperties.java` - 需要创建
  - `DeepSeekProperties.java` - ✅ 已存在

---

## 🚀 开始实施

**准备好开始集成了吗？**

建议顺序：
1. ✅ 先完成 NewsAPI 集成（核心功能）
2. ✅ 测试验证
3. ✅ 清理 n8n 依赖
4. ✅ 更新文档

需要我开始实施吗？我可以：
- 创建 NewsAPIService
- 创建 NewsLLMAnalysisService
- 重构 NewsAnalysisService
- 添加测试
- 更新文档

告诉我从哪里开始！🎯
