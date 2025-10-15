# 🚀 新闻分析功能使用指南

## 📋 概述

新闻分析功能已从外部 n8n 工作流迁移到 Spring Boot 后端，现在可以直接使用 NewsAPI 和 DeepSeek LLM 进行新闻分析。

---

## ⚙️ 配置

### 1. application.properties

确保以下配置已添加：

```properties
# NewsAPI Configuration
newsapi.url=https://newsapi.org/v2/everything
newsapi.api-key=f34afd36c1234dacb7d7df5ccca062ec
newsapi.sort-by=popularity
newsapi.page-size=20
newsapi.timeout-seconds=30

# DeepSeek LLM Configuration (已存在)
deepseek.api-url=https://api.deepseek.com/chat/completions
deepseek.api-key=sk-9f86cc0c069e437abf1415f7208fbc23
deepseek.model=deepseek-chat
deepseek.timeout-seconds=120
```

### 2. 环境变量（可选）

可以通过环境变量覆盖配置：

```bash
# NewsAPI
export NEWSAPI_URL=https://newsapi.org/v2/everything
export NEWSAPI_KEY=your_newsapi_key
export NEWSAPI_SORT_BY=popularity
export NEWSAPI_PAGE_SIZE=20
export NEWSAPI_TIMEOUT=30

# DeepSeek
export DEEPSEEK_API_URL=https://api.deepseek.com/chat/completions
export DEEPSEEK_API_KEY=your_deepseek_key
export DEEPSEEK_MODEL=deepseek-chat
export DEEPSEEK_TIMEOUT_SECONDS=120
```

---

## 🎯 API 使用

### 端点 1: 分析关键词

**请求**:
```http
POST /api/news/analysis
Content-Type: application/json
Authorization: Bearer <your_jwt_token>

{
  "keyword": "NVIDIA"
}
```

**响应**:
```json
{
  "id": 123,
  "keyword": "NVIDIA",
  "analysis": {
    "keyword": "NVIDIA",
    "article_count": 15,
    "analysis": "根据最新的新闻报道，NVIDIA在人工智能芯片市场继续保持领先地位...",
    "analyzed_at": "2025-10-15T17:39:29"
  },
  "requestedAt": "2025-10-15T17:39:29"
}
```

**错误响应**:
```json
{
  "id": 124,
  "keyword": "INVALIDKEYWORD",
  "analysis": {
    "message": "未找到相关新闻",
    "keyword": "INVALIDKEYWORD"
  },
  "requestedAt": "2025-10-15T17:40:00"
}
```

### 端点 2: 获取历史记录

**请求**:
```http
GET /api/news/history
Authorization: Bearer <your_jwt_token>
```

**响应**:
```json
[
  {
    "id": 123,
    "keyword": "NVIDIA",
    "analysis": { ... },
    "requestedAt": "2025-10-15T17:39:29"
  },
  {
    "id": 122,
    "keyword": "Tesla",
    "analysis": { ... },
    "requestedAt": "2025-10-15T17:38:15"
  }
]
```

---

## 💻 代码示例

### Java 客户端

```java
RestTemplate restTemplate = new RestTemplate();

// 1. 分析关键词
String url = "http://localhost:8080/api/news/analysis";
HttpHeaders headers = new HttpHeaders();
headers.setBearerAuth(jwtToken);
headers.setContentType(MediaType.APPLICATION_JSON);

Map<String, String> request = Map.of("keyword", "NVIDIA");
HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

NewsAnalysisResponse response = restTemplate.postForObject(url, entity, NewsAnalysisResponse.class);
System.out.println("分析结果: " + response.getAnalysis());

// 2. 获取历史
String historyUrl = "http://localhost:8080/api/news/history";
HttpEntity<Void> historyEntity = new HttpEntity<>(headers);

ResponseEntity<List<NewsAnalysisResponse>> historyResponse = 
    restTemplate.exchange(historyUrl, HttpMethod.GET, historyEntity, 
        new ParameterizedTypeReference<List<NewsAnalysisResponse>>() {});
        
List<NewsAnalysisResponse> history = historyResponse.getBody();
```

### JavaScript/前端

```javascript
// 1. 分析关键词
async function analyzeKeyword(keyword) {
  const response = await fetch('http://localhost:8080/api/news/analysis', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${jwtToken}`
    },
    body: JSON.stringify({ keyword })
  });
  
  const result = await response.json();
  console.log('分析结果:', result.analysis);
  return result;
}

// 2. 获取历史
async function getHistory() {
  const response = await fetch('http://localhost:8080/api/news/history', {
    headers: {
      'Authorization': `Bearer ${jwtToken}`
    }
  });
  
  const history = await response.json();
  console.log('历史记录:', history);
  return history;
}

// 使用示例
analyzeKeyword('NVIDIA').then(result => {
  document.getElementById('analysis').innerText = result.analysis.analysis;
});

getHistory().then(history => {
  history.forEach(item => {
    console.log(`${item.keyword}: ${item.analysis.analysis}`);
  });
});
```

### cURL

```bash
# 1. 分析关键词
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"keyword": "NVIDIA"}'

# 2. 获取历史
curl -X GET http://localhost:8080/api/news/history \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🔍 工作流程

### 完整流程图

```
用户请求
    ↓
1. 验证用户身份 (JWT Token)
    ↓
2. NewsAnalysisService.analyzeKeyword()
    ↓
3. NewsAPIService.fetchNews()
    → 调用 newsapi.org
    → 获取最近 7 天的新闻
    → 返回新闻列表 JSON
    ↓
4. 检查是否有文章
    ↓
5. NewsLLMAnalysisService.analyzeNews()
    → 提取第一篇文章内容
    → 构建金融分析 Prompt
    → 调用 DeepSeek LLM
    → 清理 Markdown 格式
    → 返回分析结果
    ↓
6. 构建响应 JSON
    ↓
7. 持久化到数据库 (news_analysis_record)
    ↓
8. 返回结果给前端
```

### 时序图

```
用户          Controller        NewsAnalysisService      NewsAPIService      NewsLLMAnalysisService      DeepSeek LLM      数据库
 │                │                      │                      │                       │                      │            │
 │─POST /news/analysis─>│                      │                      │                       │                      │            │
 │                │                      │                      │                       │                      │            │
 │                │──analyzeKeyword()───>│                      │                       │                      │            │
 │                │                      │                      │                       │                      │            │
 │                │                      │──fetchNews()────────>│                       │                      │            │
 │                │                      │                      │                       │                      │            │
 │                │                      │                      │──GET newsapi.org─────>│                      │            │
 │                │                      │                      │<─────JSON articles────│                      │            │
 │                │                      │<─────newsResponse────│                       │                      │            │
 │                │                      │                      │                       │                      │            │
 │                │                      │──analyzeNews()──────────────────────────────>│                      │            │
 │                │                      │                      │                       │                      │            │
 │                │                      │                      │                       │──POST /chat──────────>│            │
 │                │                      │                      │                       │<─────LLM response────│            │
 │                │                      │                      │                       │                      │            │
 │                │                      │                      │                       │──cleanMarkdown()─────│            │
 │                │                      │<─────────────analysis result─────────────────│                      │            │
 │                │                      │                      │                       │                      │            │
 │                │                      │──persist()───────────────────────────────────────────────────────────>│            │
 │                │                      │<─────────────────────────────────────────────────────────────────────│            │
 │                │<─────response────────│                      │                       │                      │            │
 │<──JSON response────────│                      │                      │                       │                      │            │
```

---

## 🧪 测试

### 运行测试

```bash
# 运行所有测试
mvn test

# 仅运行 NewsAPIService 测试
mvn test -Dtest=NewsAPIServiceTest

# 运行特定测试方法
mvn test -Dtest=NewsAPIServiceTest#testFetchNews_ValidKeyword
```

### 手动测试

#### 1. 启动应用

```bash
mvn spring-boot:run
```

#### 2. 测试 NewsAPI 集成

打开浏览器或使用 Postman 测试：

```bash
# 获取 JWT Token（假设你有登录端点）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "test", "password": "test123"}'

# 使用返回的 token 进行新闻分析
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"keyword": "NVIDIA"}'
```

#### 3. 验证结果

检查响应：
- ✅ `id` 存在
- ✅ `keyword` 匹配输入
- ✅ `analysis.article_count` > 0
- ✅ `analysis.analysis` 包含中文分析文本
- ✅ `requestedAt` 是有效时间戳

---

## 🐛 故障排查

### 常见问题

#### 1. NewsAPI 返回空结果

**症状**:
```json
{
  "message": "未找到相关新闻",
  "keyword": "XXX"
}
```

**原因**:
- 关键词太生僻
- 日期范围内没有相关新闻
- NewsAPI 限制（免费版每天 100 次）

**解决**:
- 尝试更常见的关键词
- 检查 NewsAPI 配额
- 查看日志中的 NewsAPI 响应

#### 2. DeepSeek LLM 超时

**症状**:
```
AnalysisException: DeepSeek chat API call failed: timeout
```

**原因**:
- 网络延迟
- LLM 响应慢
- 超时设置太短

**解决**:
```properties
# 增加超时时间
deepseek.timeout-seconds=180
```

#### 3. API Key 无效

**症状**:
```
AnalysisException: NewsAPI error: Invalid API key
```

**解决**:
- 检查 `newsapi.api-key` 配置
- 访问 https://newsapi.org 验证 API Key
- 确保没有多余的空格

#### 4. 数据库连接失败

**症状**:
```
SQLException: Connection refused
```

**解决**:
- 检查 MySQL 是否运行
- 验证数据库连接配置
- 确保 `news_analysis_record` 表存在

---

## 📊 监控

### 日志级别

在 `application.properties` 中配置：

```properties
# 详细日志
logging.level.com.finance_analysis.service.NewsAPIService=DEBUG
logging.level.com.finance_analysis.service.NewsLLMAnalysisService=DEBUG
logging.level.com.finance_analysis.service.NewsAnalysisService=DEBUG

# 仅错误日志
logging.level.com.finance_analysis.service=ERROR
```

### 关键日志

**成功流程**:
```
INFO  NewsAnalysisService - Starting news analysis for keyword: 'NVIDIA', userId: 1
DEBUG NewsAPIService - Fetching news for keyword: NVIDIA, from: 2025-10-08, to: 2025-10-15
INFO  NewsAPIService - Successfully fetched 15 articles for keyword: NVIDIA
DEBUG NewsLLMAnalysisService - Analyzing 15 articles with LLM for keyword: 'NVIDIA'
INFO  NewsLLMAnalysisService - Successfully completed LLM analysis for keyword: NVIDIA
INFO  NewsAnalysisService - Successfully completed news analysis for keyword: 'NVIDIA'
```

**错误流程**:
```
ERROR NewsAPIService - Failed to fetch news from NewsAPI for keyword: NVIDIA
ERROR NewsAnalysisService - Analysis failed for keyword: 'NVIDIA'
```

---

## 🔐 安全

### API Key 管理

**不要**:
- ❌ 将 API Key 提交到 Git
- ❌ 在日志中输出完整 API Key
- ❌ 在前端暴露 API Key

**应该**:
- ✅ 使用环境变量
- ✅ 使用密钥管理服务（AWS Secrets Manager, Azure Key Vault）
- ✅ 日志中脱敏 API Key（已实现）

### 示例

```bash
# 生产环境
export NEWSAPI_KEY=your_production_key
export DEEPSEEK_API_KEY=your_production_key

# 使用 Docker Secrets
docker secret create newsapi_key newsapi_key.txt
docker service create --secret newsapi_key your-app
```

---

## 📈 性能优化

### 1. 缓存（可选）

添加 Redis 缓存：

```java
@Cacheable(value = "news", key = "#keyword")
public JsonNode fetchNews(String keyword) {
    // ... existing code
}
```

### 2. 异步处理（可选）

对于批量分析：

```java
@Async
public CompletableFuture<NewsAnalysisResponse> analyzeKeywordAsync(String keyword, Long userId) {
    return CompletableFuture.completedFuture(analyzeKeyword(keyword, userId));
}
```

### 3. 限流

```java
@RateLimiter(name = "newsAnalysis", fallbackMethod = "fallback")
public NewsAnalysisResponse analyzeKeyword(String keyword, Long userId) {
    // ... existing code
}
```

---

## 📚 参考资料

### 官方文档

- [NewsAPI 文档](https://newsapi.org/docs)
- [DeepSeek API 文档](https://platform.deepseek.com/docs)
- [Spring Boot 文档](https://docs.spring.io/spring-boot/docs/current/reference/html/)

### 内部文档

- `N8N_INTEGRATION_PLAN.md` - 集成计划
- `NEWS_INTEGRATION_COMPLETE.md` - 完成报告
- JavaDoc 注释在各个类中

---

## ❓ FAQ

### Q: 为什么要移除 n8n？
A: 为了降低系统复杂度、减少外部依赖、提高可靠性和性能。

### Q: 原来的 n8n 工作流还能用吗？
A: 可以，但不推荐。新的集成更稳定、更快、更易维护。

### Q: 前端需要修改吗？
A: 不需要。API 接口保持兼容，响应格式相同。

### Q: 如何切换到其他 LLM？
A: 实现 `LLMService` 接口，注入到 `NewsLLMAnalysisService` 即可。

### Q: NewsAPI 有请求限制吗？
A: 免费版每天 100 次请求。如需更多，请升级到付费版。

### Q: 如何添加更多新闻源？
A: 可以扩展 `NewsAPIService`，添加其他新闻 API（如 Google News API）。

---

## 🎉 结语

新闻分析功能现已完全集成到 Spring Boot 后端！

**优势**:
- ✅ 无外部依赖
- ✅ 更高性能
- ✅ 更易维护
- ✅ 更好的错误处理

**如有问题，请查看**:
- 日志文件
- `NEWS_INTEGRATION_COMPLETE.md`
- JavaDoc 注释

祝使用愉快！🚀
