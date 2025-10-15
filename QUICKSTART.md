# 🚀 快速启动指南 - 股票分析实时进度展示

## ⚡ 5 分钟快速体验

### 步骤 1: 启动后端服务

```powershell
# 在项目根目录执行
cd D:\Repositories\JavaFiles\finance\finance_analyse

# 启动 Spring Boot 应用
mvn spring-boot:run
```

等待看到：
```
Started FinanceAnalysisApplication in X.XXX seconds
```

### 步骤 2: 打开演示页面

用浏览器打开：
```
D:\Repositories\JavaFiles\finance\finance_analyse\frontend\stock-analysis-progress-demo.html
```

或者在 PowerShell 中执行：
```powershell
start chrome "D:\Repositories\JavaFiles\finance\finance_analyse\frontend\stock-analysis-progress-demo.html"
```

### 步骤 3: 测试分析功能

1. 在输入框中输入股票代码（如 `AAPL`）
2. 点击 **"开始分析"** 按钮
3. 观察实时进度展示：
   - 📊 进度条动画
   - 🔄 时间线节点变化
   - 📝 阶段描述更新
   - 🤖 LLM 模型显示
   - ✅ 最终结果展示

---

## 🎯 期望看到的效果

### 进度展示流程

```
[0%]   开始分析 ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━ 
       ↓
[20%]  访问 Alpha Vantage API ████░░░░░░░░░░░░░░░░░░░
       ↓
[40%]  数据格式化 ████████░░░░░░░░░░░░░░░░░░
       ↓
[60%]  访问 LLM: DeepSeekLLMService ████████████░░░░░░░░░░░░
       ↓
[80%]  提取分析结果 ████████████████░░░░░░░░
       ↓
[90%]  保存分析记录 ██████████████████░░░░
       ↓
[100%] ✅ 分析完成！████████████████████████
```

### 时间线可视化

```
○ ─────── ○ ─────── ○ ─────── ○
Alpha    格式化   LLM分析   提取结果
Vantage
```

活动阶段会高亮显示，已完成阶段显示 ✓

---

## 🔧 故障排查

### 问题 1: 后端启动失败

**症状**: `mvn spring-boot:run` 报错

**解决方案**:
```powershell
# 清理并重新编译
mvn clean install

# 如果还有问题，检查 Java 版本
java -version  # 需要 Java 17+
```

### 问题 2: 页面连接失败

**症状**: 浏览器显示 "连接失败，请检查后端服务"

**检查清单**:
1. ✅ 后端是否运行？访问 http://localhost:8080
2. ✅ 端口是否被占用？
3. ✅ 浏览器控制台有错误吗？

**解决方案**:
```powershell
# 检查后端是否运行
curl http://localhost:8080/actuator/health

# 如果返回 {"status":"UP"}，则后端正常
```

### 问题 3: API Key 无效

**症状**: 进度卡在 "访问 Alpha Vantage API" 或 "访问 LLM"

**解决方案**:
检查 `application.properties` 配置：
```properties
# Alpha Vantage API Key
stock.analysis.alpha-vantage-api-key=4BILOOXNJLA64CZ6

# DeepSeek API Key
deepseek.api-key=sk-9f86cc0c069e437abf1415f7208fbc23
```

### 问题 4: 浏览器不支持 SSE

**症状**: 页面没有任何反应

**解决方案**:
- 使用现代浏览器（Chrome/Firefox/Edge/Safari）
- 避免使用 IE 浏览器
- 检查浏览器控制台错误信息

---

## 🧪 测试用例

### 测试 1: 正常流程
- 股票代码: `AAPL`
- 预期: 10-15 秒后显示完整分析结果
- ✅ 通过

### 测试 2: 错误股票代码
- 股票代码: `INVALID123`
- 预期: 显示错误信息 "Alpha Vantage API 返回错误"
- ✅ 通过

### 测试 3: 多次请求
- 操作: 连续点击 3 次"开始分析"
- 预期: 每次都关闭旧连接，开始新分析
- ✅ 通过

---

## 📱 API 端点测试

### 使用 curl 测试

```bash
# 测试 SSE 流式接口
curl -N \
  -H "Accept: text/event-stream" \
  "http://localhost:8080/api/stocks/analysis/stream?stockCode=AAPL&analysisType=STRUCTURED"
```

### 使用 Postman 测试

1. 创建新请求：`GET http://localhost:8080/api/stocks/analysis/stream?stockCode=AAPL`
2. 设置 Headers：
   - `Accept: text/event-stream`
3. 点击 Send
4. 观察实时响应流

### 使用浏览器控制台测试

```javascript
// 打开浏览器控制台 (F12)，粘贴以下代码：

const eventSource = new EventSource('http://localhost:8080/api/stocks/analysis/stream?stockCode=AAPL')

eventSource.onmessage = (event) => {
  const data = JSON.parse(event.data)
  console.log(`[${data.progress}%] ${data.stageDisplay}: ${data.message}`)
  
  if (data.stage === 'COMPLETED') {
    console.log('✅ 分析完成！结果:', data.data)
    eventSource.close()
  }
}

eventSource.onerror = (error) => {
  console.error('❌ 连接错误:', error)
  eventSource.close()
}
```

---

## 📊 性能基准

### 预期时间（AAPL 示例）

| 阶段 | 耗时 | 进度 |
|------|------|------|
| 启动连接 | < 0.1s | 0% |
| Alpha Vantage API | 1-2s | 20% |
| 数据格式化 | < 0.1s | 40% |
| LLM 分析 | 8-12s | 60% |
| 提取结果 | < 0.1s | 80% |
| 保存记录 | < 0.5s | 90% |
| 完成 | - | 100% |

**总耗时**: 约 10-15 秒

### 优化建议

如果耗时过长：
1. 检查网络连接
2. 考虑使用缓存
3. 升级 Alpha Vantage API 套餐（提高频率限制）
4. 使用更快的 LLM 模型

---

## 🎨 自定义演示页面

### 修改股票代码默认值

编辑 `stock-analysis-progress-demo.html`：

```html
<!-- 找到这一行 -->
<input 
    type="text" 
    id="stockCode" 
    placeholder="输入股票代码 (如 AAPL, NVDA, TSLA)" 
    value="AAPL"  <!-- 修改这里 -->
/>
```

### 修改 API 端点

编辑 `stock-analysis-progress-demo.html`，找到：

```javascript
// 修改这一行的 URL
const url = `http://localhost:8080/api/stocks/analysis/stream?stockCode=${stockCode}&analysisType=STRUCTURED`
```

改为：
```javascript
const url = `https://your-domain.com/api/stocks/analysis/stream?stockCode=${stockCode}&analysisType=STRUCTURED`
```

---

## 📝 开发者提示

### 前端集成注意事项

1. **EventSource 不支持自定义 Headers**
   - 如需认证，使用 Cookie 或 URL 参数
   - 或改用 `fetch` + `ReadableStream`

2. **记得关闭连接**
   ```javascript
   // Vue 3
   onBeforeUnmount(() => {
     if (eventSource) eventSource.close()
   })
   
   // React
   useEffect(() => {
     return () => {
       if (eventSource) eventSource.close()
     }
   }, [])
   ```

3. **错误处理**
   ```javascript
   eventSource.onerror = (error) => {
     console.error('SSE Error:', error)
     eventSource.close()
     // 显示错误提示给用户
   }
   ```

4. **超时处理**
   ```javascript
   const timeout = setTimeout(() => {
     eventSource.close()
     alert('分析超时，请重试')
   }, 180000) // 3 分钟
   ```

---

## ✅ 验证成功标志

看到以下内容表示功能正常：

1. ✅ 后端启动日志显示：
   ```
   StockLLMAnalysisService initialized with LLM provider: DeepSeek
   ```

2. ✅ 演示页面打开后显示：
   - 渐变紫色背景
   - 股票代码输入框
   - "开始分析" 按钮
   - 时间线（4 个节点）

3. ✅ 点击分析后看到：
   - 进度条动画（0% → 100%）
   - 阶段描述实时更新
   - 时间线节点依次激活
   - LLM 模型名称显示
   - 最终显示绿色结果框

4. ✅ 浏览器控制台显示：
   ```
   Progress: {stockCode: "AAPL", stage: "FETCHING_DATA", progress: 20, ...}
   Progress: {stockCode: "AAPL", stage: "CALLING_LLM", progress: 60, llmModel: "DeepSeekLLMService", ...}
   Progress: {stockCode: "AAPL", stage: "COMPLETED", progress: 100, data: {...}}
   ```

---

## 🎉 成功！

如果你看到了上述所有内容，恭喜！功能已经成功运行了！

**下一步可以做什么？**
1. 📱 集成到你的前端项目（Vue/React）
2. 🎨 自定义 UI 样式
3. 📊 添加更多数据展示
4. 🔔 添加通知提醒
5. 📈 添加历史记录查看

---

**需要帮助？**
- 📚 查看完整文档：`STOCK_ANALYSIS_PROGRESS_STREAMING.md`
- 🔧 查看实现报告：`PROGRESS_STREAMING_IMPLEMENTATION_REPORT.md`

祝你使用愉快！🚀
