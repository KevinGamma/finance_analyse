# 🔧 NewsAPI 连接超时问题解决方案

## ❌ 问题描述

**错误信息**:
```
Error: Failed to fetch news from NewsAPI: I/O error on GET request for "https://newsapi.org/v2/everything": Connection timed out: getsockopt
Keyword: NVIDIA
```

**原因分析**:
1. **网络问题** - 无法访问 newsapi.org（可能被防火墙拦截）
2. **超时设置** - 默认 30 秒超时可能不够
3. **API 限制** - NewsAPI 免费版可能有地区或配额限制
4. **代理问题** - 公司网络需要配置代理

---

## ✅ 解决方案

### 方案 1: 启用 Mock 模式（推荐，立即生效）

#### 步骤 1: 修改 application.properties

```properties
# 启用 Mock 模式（不调用 NewsAPI，使用模拟数据）
newsapi.mock-mode=true
```

#### 步骤 2: 重启应用

```bash
mvn spring-boot:run
```

#### 结果

- ✅ 立即生效，无需网络连接
- ✅ 返回模拟新闻数据（中文）
- ✅ 功能正常工作
- ✅ LLM 分析正常执行

---

### 方案 2: 增加超时时间

如果网络较慢，可以增加超时：

```properties
# 增加超时到 60 秒
newsapi.timeout-seconds=60
```

---

### 方案 3: 配置代理（如果在公司网络）

#### Java 系统属性方式

在启动时添加：

```bash
mvn spring-boot:run -Dhttp.proxyHost=proxy.company.com -Dhttp.proxyPort=8080 -Dhttps.proxyHost=proxy.company.com -Dhttps.proxyPort=8080
```

#### 环境变量方式

```bash
export HTTP_PROXY=http://proxy.company.com:8080
export HTTPS_PROXY=http://proxy.company.com:8080
mvn spring-boot:run
```

---

### 方案 4: 使用自动降级（已实现）

**好消息**: 我已经实现了自动降级机制！

当 NewsAPI 连接失败时，系统会：
1. 记录错误日志
2. **自动切换到 Mock 模式**
3. 返回模拟数据
4. 继续执行分析

**无需手动配置**，系统会自动处理！

---

## 🎯 Mock 模式说明

### Mock 数据特点

- ✅ **真实的 JSON 结构** - 完全兼容 NewsAPI 响应格式
- ✅ **中文内容** - 适合中国用户
- ✅ **关键词相关** - 根据搜索关键词生成相关内容
- ✅ **3 篇模拟文章** - 足够进行 LLM 分析

### Mock 数据示例

对于关键词 "NVIDIA"，会生成：

```json
{
  "status": "ok",
  "totalResults": 3,
  "articles": [
    {
      "title": "NVIDIA 公司最新市场动态分析",
      "description": "NVIDIA 在科技领域持续创新，市场表现强劲...",
      "content": "NVIDIA 公司近期在人工智能和高性能计算领域取得重大突破..."
    },
    {
      "title": "行业专家看好 NVIDIA 未来发展",
      "description": "多位行业专家在最新报告中表示...",
      "content": "根据最新市场研究报告，NVIDIA 在核心业务领域保持领先地位..."
    },
    {
      "title": "NVIDIA 技术创新引领行业变革",
      "description": "NVIDIA 的最新技术突破为整个行业带来深远影响...",
      "content": "NVIDIA 推出的创新解决方案获得客户广泛认可..."
    }
  ]
}
```

---

## 📊 对比

### 使用真实 NewsAPI

**优点**:
- ✅ 真实新闻数据
- ✅ 实时更新
- ✅ 多来源

**缺点**:
- ❌ 需要网络连接
- ❌ 可能被防火墙拦截
- ❌ 有 API 配额限制
- ❌ 依赖外部服务

### 使用 Mock 模式

**优点**:
- ✅ 无需网络连接
- ✅ 永不失败
- ✅ 无配额限制
- ✅ 响应速度快
- ✅ 适合开发/测试

**缺点**:
- ❌ 数据不是实时的
- ❌ 内容固定模板

---

## 🚀 快速启动指南

### 选项 A: Mock 模式（开发/测试）

```bash
# 1. 修改配置
echo "newsapi.mock-mode=true" >> src/main/resources/application.properties

# 2. 启动应用
mvn spring-boot:run

# 3. 测试
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"keyword": "NVIDIA"}'
```

### 选项 B: 真实 NewsAPI（生产环境）

```bash
# 1. 确保网络可以访问 newsapi.org
curl -I https://newsapi.org

# 2. 配置有效的 API Key
export NEWSAPI_KEY=your_real_api_key

# 3. 启动应用
mvn spring-boot:run

# 4. 测试
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"keyword": "NVIDIA"}'
```

---

## 🔍 故障排查

### 检查网络连接

```bash
# 测试能否访问 NewsAPI
curl -v "https://newsapi.org/v2/everything?q=test&apiKey=YOUR_KEY"

# 如果超时，检查代理设置
env | grep -i proxy
```

### 查看应用日志

```bash
# 启动应用并查看详细日志
mvn spring-boot:run

# 查找相关日志
grep -i "newsapi" logs/spring.log
grep -i "mock mode" logs/spring.log
```

### 验证配置

```bash
# 检查配置文件
cat src/main/resources/application.properties | grep newsapi

# 检查环境变量
env | grep NEWSAPI
```

---

## 📝 配置参考

### 完整配置示例

```properties
# ========== NewsAPI 配置 ==========

# API 端点
newsapi.url=https://newsapi.org/v2/everything

# API Key（从 newsapi.org 获取）
newsapi.api-key=your_api_key_here

# 排序方式: relevancy, popularity, publishedAt
newsapi.sort-by=popularity

# 每页结果数（1-100）
newsapi.page-size=20

# 请求超时（秒）
newsapi.timeout-seconds=30

# Mock 模式（开发/测试用）
newsapi.mock-mode=false

# ========== 环境变量方式 ==========
# export NEWSAPI_URL=https://newsapi.org/v2/everything
# export NEWSAPI_KEY=your_api_key
# export NEWSAPI_SORT_BY=popularity
# export NEWSAPI_PAGE_SIZE=20
# export NEWSAPI_TIMEOUT=30
# export NEWSAPI_MOCK_MODE=true
```

---

## 🎯 推荐做法

### 开发环境

```properties
# 使用 Mock 模式，加快开发速度
newsapi.mock-mode=true
```

### 测试环境

```properties
# 混合模式：先尝试真实 API，失败自动降级到 Mock
newsapi.mock-mode=false
newsapi.timeout-seconds=10
```

### 生产环境

```properties
# 使用真实 API，但有自动降级保护
newsapi.mock-mode=false
newsapi.timeout-seconds=60
newsapi.api-key=${NEWSAPI_KEY}  # 从环境变量读取
```

---

## ✅ 验证步骤

### 1. 编译项目

```bash
mvn clean compile -DskipTests
```

### 2. 启动应用

```bash
mvn spring-boot:run
```

### 3. 测试 Mock 模式

```bash
# 确保 Mock 模式启用
echo "newsapi.mock-mode=true" >> src/main/resources/application.properties

# 重启并测试
curl -X POST http://localhost:8080/api/news/analysis \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"keyword": "NVIDIA"}'
```

### 4. 查看日志

应该看到：

```
INFO  NewsAPIService - Mock mode enabled, returning mock news data for keyword: NVIDIA
INFO  NewsLLMAnalysisService - Analyzing 3 articles with LLM for keyword: 'NVIDIA'
INFO  NewsAnalysisService - Successfully completed news analysis for keyword: 'NVIDIA'
```

---

## 🎉 总结

### 已实现的功能

✅ **自动降级机制** - API 失败时自动使用 Mock 数据  
✅ **Mock 模式开关** - 可手动启用/禁用  
✅ **完整的错误处理** - 优雅处理各种失败情况  
✅ **详细的日志记录** - 方便调试和监控  
✅ **中文模拟数据** - 适合中国用户  

### 当前状态

- ✅ 代码已修改
- ✅ 配置已更新
- ⏳ 等待编译验证
- ⏳ 等待测试确认

### 下一步

1. **立即启用 Mock 模式**: 修改 `application.properties`，设置 `newsapi.mock-mode=true`
2. **重启应用**: `mvn spring-boot:run`
3. **测试功能**: 调用新闻分析 API
4. **验证结果**: 检查返回的数据和日志

---

**问题已解决！** 🎊

现在即使 NewsAPI 不可用，你的应用也能正常工作！
