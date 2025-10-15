# 🧪 快速测试指南 - 股票数据增强功能

## ⚡ 5 分钟快速验证

### 步骤 1: 启动后端

```powershell
cd d:\Repositories\JavaFiles\finance\finance_analyse
mvn spring-boot:run
```

等待看到：
```
Started FinanceAnalysisApplication in X.XXX seconds
```

---

### 步骤 2: 测试 Alpha Vantage API（可选）

在浏览器中打开：
```
http://localhost:8080/stocks/analyze?code=AAPL
```

**期望结果**：返回包含以下字段的 JSON：
```json
{
  "stock": { "code": "AAPL", ... },
  "price_data": { "open": ..., "close": ..., ... },
  "technical_analysis": {
    "indicators": {
      "moving_averages": { "ma5": ..., "ma10": ..., "ma20": ... },
      "rsi": { "value": ..., "interpretation": "..." },
      "macd": { ... },
      "bollinger_bands": { ... }
    },
    "trend": { "short_term": "上涨/下跌", ... }
  },
  "volume_analysis": {
    "daily_volume": ...,
    "avg_volume_20d": ...,
    "volume_trend": "放量/缩量/平稳",
    "volume_spike": true/false,
    "interpretation": "..."
  },
  "time_series": [
    { "date": "2025-10-15", "open": ..., "high": ..., ... },
    ...
  ]
}
```

---

### 步骤 3: 启动前端

```powershell
cd frontend
npm run dev
```

打开浏览器：`http://localhost:5173`

---

### 步骤 4: 测试股票分析

1. **登录系统**
   - 如果没有账号，先注册

2. **进入股票分析**
   - 点击"股票分析"菜单
   - 点击"结构化分析"

3. **输入股票代码**
   ```
   测试代码: AAPL, NVDA, TSLA, MSFT, GOOGL
   ```

4. **点击"生成结构化分析"**

---

### 步骤 5: 验证数据显示

#### ✅ 检查点 1: 技术面板块

应该显示：
- ✅ 短期/中期/长期趋势（不是 "-"）
- ✅ MA5, MA10, MA20 数值
- ✅ RSI 数值和解读
- ✅ MACD 数值
- ✅ BOLL 位置
- ✅ 支撑位和阻力位标签

**如果显示 "-"**：
- 打开浏览器控制台（F12）
- 检查 `data.value.technical_analysis`
- 查看后端日志是否有错误

#### ✅ 检查点 2: 成交量分析板块

应该显示：
- ✅ 当日成交量（数字，不是 "-"）
- ✅ 20 日均量（数字）
- ✅ 趋势（"放量"/"缩量"/"平稳"）
- ✅ 放量标志（"是"/"否"）
- ✅ 解读文字

**如果显示 "-"**：
- 检查 `data.value.volume_analysis`
- 确认 Alpha Vantage API 返回了 volume 数据

#### ✅ 检查点 3: 基本面板块

应该显示：
- ✅ 市值、市盈率、每股收益（LLM 生成）
- ✅ 股息率、营收趋势、利润率
- ✅ 备注文字

**如果显示 "-"**：
- 这是正常的，基本面数据依赖 LLM 生成
- 确认 DeepSeek API 正常工作

#### ✅ 检查点 4: K 线图

应该显示：
- ✅ 至少 20 根 K 线
- ✅ 可以拖动和缩放
- ✅ 鼠标悬停显示详细信息（日期、开盘、收盘、最高、最低）

**如果不显示或只有 1-2 根**：
- 检查 `candles.value` 数组
- 确认 `data.value.time_series` 存在
- 查看浏览器控制台错误

---

### 步骤 6: 浏览器控制台调试

打开浏览器控制台（F12），执行：

```javascript
// 查看完整数据结构
console.log('data.value:', data.value);

// 查看技术指标
console.log('technical_analysis:', data.value?.technical_analysis);

// 查看成交量分析
console.log('volume_analysis:', data.value?.volume_analysis);

// 查看 K 线数据
console.log('time_series:', data.value?.time_series);
console.log('time_series length:', data.value?.time_series?.length);

// 查看 candles
console.log('candles:', candles.value);
```

---

## 🐛 常见问题

### 问题 1: "Alpha Vantage API rate limit exceeded"

**原因**：免费 API 限制每分钟 5 次请求

**解决方案**：
- 等待 1 分钟后重试
- 或升级 Alpha Vantage API 套餐

### 问题 2: 技术面所有值都是 "-"

**可能原因**：
1. Alpha Vantage API 返回数据不足
2. 计算过程出错

**调试步骤**：
```powershell
# 查看后端日志
tail -f logs/spring.log | grep -i "alpha\|technical\|enriched"
```

**期望看到**：
```
Extracted enriched market data for symbol 'AAPL' with 100 days of data
Successfully merged enriched market data with LLM analysis
```

### 问题 3: K 线图显示 "暂无时间序列数据"

**可能原因**：
1. `time_series` 数组为空
2. 前端提取逻辑失败

**调试步骤**：
```javascript
// 在浏览器控制台
console.log('Response:', resp);
console.log('Analysis:', resp.analysis);
console.log('Time Series:', resp.analysis?.time_series);
```

**修复方法**：
- 确认后端返回包含 `time_series` 字段
- 检查 `StockStructuredView.vue` 的提取逻辑

### 问题 4: 成交量分析显示 NaN

**可能原因**：
- Volume 字段为 null 或 undefined

**修复方法**：
```java
// 在 AlphaVantageService.java 中添加日志
log.info("Volume data: {}", volumes);
```

---

## 📊 完整测试用例

### 测试用例 1: 正常股票（如 AAPL）

**输入**：`AAPL`

**期望输出**：
- ✅ 所有四个板块都有数据
- ✅ K 线图显示 50-100 根 K 线
- ✅ 技术指标都有数值（MA5 > 0, RSI 在 0-100 之间）
- ✅ 成交量分析有解读文字

### 测试用例 2: 热门股票（如 NVDA）

**输入**：`NVDA`

**期望输出**：
- ✅ 成交量可能显示"放量"（因为 NVDA 交易活跃）
- ✅ RSI 可能接近 70（超买）或 30（超卖）
- ✅ 趋势分析准确反映近期走势

### 测试用例 3: 低流动性股票

**输入**：小盘股代码（如果有）

**期望输出**：
- ✅ 可能显示"缩量"
- ✅ 技术指标仍然计算正确
- ⚠️ 基本面数据可能较少（LLM 限制）

---

## ✅ 验证成功标志

### 后端日志

```
2025-10-15 17:00:00.123  INFO --- AlphaVantageService : Fetching daily time series data for symbol 'AAPL' from Alpha Vantage
2025-10-15 17:00:01.456  INFO --- AlphaVantageService : Extracted enriched market data for symbol 'AAPL' with 100 days of data
2025-10-15 17:00:02.789  DEBUG --- StockAnalysisService : Successfully merged enriched market data with LLM analysis
2025-10-15 17:00:03.012  INFO --- StockAnalysisService : Analysis completed for stock 'AAPL'
```

### 前端控制台

```javascript
data.value: {
  stock: { code: "AAPL", market: "US", currency: "USD" },
  price_data: { open: 178.5, close: 179.95, ... },
  technical_analysis: {
    indicators: {
      moving_averages: { ma5: 179.2, ma10: 178.5, ma20: 177.3, trend_signal: "看涨" },
      rsi: { value: 65.2, interpretation: "中性" },
      ...
    },
    trend: { short_term: "上涨", medium_term: "上涨", long_term: "上涨" }
  },
  volume_analysis: {
    daily_volume: 52341000,
    avg_volume_20d: 48200000,
    volume_trend: "放量",
    volume_spike: true,
    interpretation: "成交量显著放大，市场关注度提升"
  },
  time_series: [ /* 100 个元素 */ ]
}

candles.value: [ /* 100 个 K 线数据 */ ]
```

### 前端页面显示

**技术面板块**：
```
短期: 上涨
中期: 上涨
长期: 上涨
备注: 多空趋势一致看涨

MA5: 179.20    MA10: 178.50    MA20: 177.30
RSI: 65.2      MACD: 1.25      BOLL 位置: 上轨与中轨之间

支撑: 177.50 · 强    175.00 · 中
阻力: 182.00 · 强    185.00 · 中
```

**成交量分析板块**：
```
当日成交量: 52,341,000
20 日均量: 48,200,000
趋势: 放量
放量: 是
解读: 成交量显著放大，市场关注度提升
```

**K 线图**：
- 显示 50-100 根红绿相间的 K 线
- 平滑的价格走势
- 鼠标悬停显示详细数据

---

## 🎯 性能基准

### 预期响应时间

| 步骤 | 耗时 |
|------|------|
| 调用 Alpha Vantage API | 1-2 秒 |
| 提取和计算技术指标 | 0.1-0.2 秒 |
| LLM 分析 | 8-12 秒 |
| 数据合并 | < 0.1 秒 |
| **总计** | **10-15 秒** |

### 数据量

| 项目 | 大小 |
|------|------|
| Alpha Vantage 响应 | ~50-80 KB |
| 处理后的 K 线数据 | 100 条记录 |
| 技术指标 | ~20 个字段 |
| 最终 JSON | ~100-150 KB |

---

## 🔧 调试命令速查

### 后端日志

```powershell
# 查看所有日志
mvn spring-boot:run

# 查看 Alpha Vantage 相关日志
mvn spring-boot:run | Select-String "AlphaVantage"

# 查看错误日志
mvn spring-boot:run | Select-String "ERROR"
```

### 前端构建

```powershell
# 开发模式
npm run dev

# 构建生产版本
npm run build

# 类型检查
npm run type-check
```

### API 测试（PowerShell）

```powershell
# 测试股票分析端点
$headers = @{ "Authorization" = "Bearer YOUR_TOKEN_HERE" }
$body = @{ stockCode = "AAPL"; analysisType = "STRUCTURED" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/stocks/analysis" -Method POST -Headers $headers -Body $body -ContentType "application/json"
```

---

## 📝 测试清单

在提交代码前，确认以下项目：

- [ ] 后端编译成功（`mvn clean compile`）
- [ ] 后端测试通过（`mvn test`）
- [ ] 前端构建成功（`npm run build`）
- [ ] Alpha Vantage API 正常调用
- [ ] 技术指标计算正确（MA5 < MA10 < MA20 符合逻辑）
- [ ] 成交量分析有解读文字
- [ ] K 线图正常显示（至少 20 根）
- [ ] 所有 4 个板块都有数据（不是全部 "-"）
- [ ] 浏览器控制台无错误
- [ ] 后端日志无 ERROR 级别错误
- [ ] 响应时间在 15 秒内

---

## 🎉 成功！

如果所有检查点都通过，恭喜！功能已经成功实现了！

**下一步可以做什么？**
1. 📊 优化 K 线图显示（添加 MA 线）
2. 🔔 添加实时数据推送
3. 📈 增加更多技术指标（KDJ, CCI）
4. 💾 缓存 Alpha Vantage 数据（避免频繁请求）
5. 🎨 美化 UI 显示

---

**需要帮助？**
- 📚 查看完整文档：`STOCK_DATA_ENHANCEMENT.md`
- 🔧 查看代码：`AlphaVantageService.java`, `StockAnalysisService.java`
- 🐛 报告问题：检查后端日志和浏览器控制台

祝你测试顺利！🚀
