# 股票分析实时进度展示功能

## 📋 功能说明

在处理前端股票分析请求时，后端会通过 **Server-Sent Events (SSE)** 实时推送处理进度，让用户清楚地看到当前正在执行的步骤。

---

## 🔄 处理流程展示

### 完整流程阶段

1. **开始分析** (`STARTED`) - 0%
   - 展示: "开始分析股票 AAPL"

2. **访问 Alpha Vantage** (`FETCHING_DATA`) - 20%
   - 展示: "正在从 Alpha Vantage 获取市场数据..."

3. **数据格式化** (`FORMATTING_DATA`) - 40%
   - 展示: "正在提取最新交易数据..."

4. **访问 LLM** (`CALLING_LLM`) - 60%
   - 展示: "正在使用 DeepSeek 进行智能分析..."
   - 显示当前使用的 LLM 模型名称

5. **提取结果** (`RETRIEVING`) - 80%
   - 展示: "正在提取分析结果..."

6. **保存记录** (`PERSISTING`) - 90%
   - 展示: "正在保存分析记录..."

7. **分析完成** (`COMPLETED`) - 100%
   - 展示: "分析完成！"
   - 返回完整的分析结果数据

---

## 🔌 API 接口

### 1. SSE 流式接口（推荐）

**端点**: `GET /api/stocks/analysis/stream`

**参数**:
- `stockCode`: 股票代码（必需），例如 "AAPL"
- `analysisType`: 分析类型（可选），默认 "STRUCTURED"

**响应**: `text/event-stream`

**特点**:
- ✅ 实时推送进度更新
- ✅ 显示详细的处理步骤
- ✅ 显示当前使用的 LLM 模型
- ✅ 自动处理超时（3 分钟）

### 2. 传统同步接口

**端点**: `POST /api/stocks/analysis`

**请求体**:
```json
{
  "stockCode": "AAPL",
  "analysisType": "STRUCTURED"
}
```

**响应**: 直接返回分析结果（无进度展示）

---

## 💻 前端集成示例

### Vue 3 + TypeScript 示例

```typescript
// composables/useStockAnalysisStream.ts
import { ref } from 'vue'

interface ProgressEvent {
  stockCode: string
  stage: string
  stageDisplay: string
  stageCode: string
  message: string
  llmModel?: string
  progress: number
  timestamp: number
  data?: any
  error?: string
}

export function useStockAnalysisStream() {
  const currentProgress = ref<ProgressEvent | null>(null)
  const isAnalyzing = ref(false)
  const analysisResult = ref<any>(null)
  const error = ref<string | null>(null)

  const analyzeStock = (stockCode: string, analysisType: string = 'STRUCTURED') => {
    isAnalyzing.value = true
    error.value = null
    analysisResult.value = null

    const token = localStorage.getItem('token')
    const url = `/api/stocks/analysis/stream?stockCode=${stockCode}&analysisType=${analysisType}`
    
    const eventSource = new EventSource(url, {
      withCredentials: true
    })

    // 设置请求头（注意：EventSource 不直接支持自定义 headers）
    // 如需 Authorization，建议通过 Cookie 或 URL 参数传递

    eventSource.onmessage = (event) => {
      const progress: ProgressEvent = JSON.parse(event.data)
      currentProgress.value = progress

      console.log(`[${progress.progress}%] ${progress.stageDisplay}`, progress.message)

      if (progress.stage === 'COMPLETED') {
        analysisResult.value = progress.data
        isAnalyzing.value = false
        eventSource.close()
      } else if (progress.stage === 'ERROR') {
        error.value = progress.error || '分析失败'
        isAnalyzing.value = false
        eventSource.close()
      }
    }

    eventSource.onerror = (err) => {
      console.error('SSE connection error:', err)
      error.value = '连接失败，请重试'
      isAnalyzing.value = false
      eventSource.close()
    }

    return {
      close: () => eventSource.close()
    }
  }

  return {
    currentProgress,
    isAnalyzing,
    analysisResult,
    error,
    analyzeStock
  }
}
```

### Vue 组件使用示例

```vue
<template>
  <div class="stock-analysis">
    <h2>股票分析</h2>
    
    <!-- 输入表单 -->
    <div class="input-section">
      <input 
        v-model="stockCode" 
        placeholder="输入股票代码 (如 AAPL)"
        @keyup.enter="handleAnalyze"
      />
      <button @click="handleAnalyze" :disabled="isAnalyzing">
        {{ isAnalyzing ? '分析中...' : '开始分析' }}
      </button>
    </div>

    <!-- 进度展示 -->
    <div v-if="currentProgress" class="progress-section">
      <div class="progress-bar-container">
        <div 
          class="progress-bar" 
          :style="{ width: currentProgress.progress + '%' }"
        ></div>
      </div>
      
      <div class="progress-info">
        <div class="stage-display">
          {{ currentProgress.stageDisplay }}
        </div>
        <div class="message">
          {{ currentProgress.message }}
        </div>
        <div v-if="currentProgress.llmModel" class="llm-model">
          使用模型: {{ currentProgress.llmModel }}
        </div>
        <div class="progress-percent">
          {{ currentProgress.progress }}%
        </div>
      </div>
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-message">
      ❌ {{ error }}
    </div>

    <!-- 分析结果 -->
    <div v-if="analysisResult" class="result-section">
      <h3>✅ 分析完成</h3>
      <pre>{{ JSON.stringify(analysisResult, null, 2) }}</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useStockAnalysisStream } from '@/composables/useStockAnalysisStream'

const stockCode = ref('AAPL')
const { currentProgress, isAnalyzing, analysisResult, error, analyzeStock } = useStockAnalysisStream()

const handleAnalyze = () => {
  if (!stockCode.value.trim()) {
    alert('请输入股票代码')
    return
  }
  analyzeStock(stockCode.value.toUpperCase())
}
</script>

<style scoped>
.progress-bar-container {
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #4CAF50, #8BC34A);
  transition: width 0.3s ease;
}

.progress-info {
  margin-top: 16px;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 8px;
}

.stage-display {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.message {
  margin-top: 8px;
  color: #666;
}

.llm-model {
  margin-top: 4px;
  font-size: 14px;
  color: #2196F3;
}

.progress-percent {
  margin-top: 8px;
  font-size: 24px;
  font-weight: bold;
  color: #4CAF50;
}

.error-message {
  padding: 16px;
  background: #ffebee;
  border-left: 4px solid #f44336;
  color: #c62828;
}
</style>
```

---

## 📱 React 示例

```typescript
// hooks/useStockAnalysisStream.ts
import { useState, useCallback } from 'react'

interface ProgressEvent {
  stockCode: string
  stage: string
  stageDisplay: string
  message: string
  llmModel?: string
  progress: number
  data?: any
  error?: string
}

export function useStockAnalysisStream() {
  const [currentProgress, setCurrentProgress] = useState<ProgressEvent | null>(null)
  const [isAnalyzing, setIsAnalyzing] = useState(false)
  const [analysisResult, setAnalysisResult] = useState<any>(null)
  const [error, setError] = useState<string | null>(null)

  const analyzeStock = useCallback((stockCode: string, analysisType: string = 'STRUCTURED') => {
    setIsAnalyzing(true)
    setError(null)
    setAnalysisResult(null)

    const url = `/api/stocks/analysis/stream?stockCode=${stockCode}&analysisType=${analysisType}`
    const eventSource = new EventSource(url)

    eventSource.onmessage = (event) => {
      const progress: ProgressEvent = JSON.parse(event.data)
      setCurrentProgress(progress)

      if (progress.stage === 'COMPLETED') {
        setAnalysisResult(progress.data)
        setIsAnalyzing(false)
        eventSource.close()
      } else if (progress.stage === 'ERROR') {
        setError(progress.error || '分析失败')
        setIsAnalyzing(false)
        eventSource.close()
      }
    }

    eventSource.onerror = () => {
      setError('连接失败，请重试')
      setIsAnalyzing(false)
      eventSource.close()
    }

    return () => eventSource.close()
  }, [])

  return {
    currentProgress,
    isAnalyzing,
    analysisResult,
    error,
    analyzeStock
  }
}
```

---

## 🌐 原生 JavaScript 示例

```javascript
function analyzeStockWithProgress(stockCode) {
  const url = `/api/stocks/analysis/stream?stockCode=${stockCode}&analysisType=STRUCTURED`
  const eventSource = new EventSource(url)

  eventSource.onmessage = (event) => {
    const progress = JSON.parse(event.data)
    
    // 更新 UI
    document.getElementById('progress-bar').style.width = progress.progress + '%'
    document.getElementById('stage-display').textContent = progress.stageDisplay
    document.getElementById('message').textContent = progress.message
    
    if (progress.llmModel) {
      document.getElementById('llm-model').textContent = '模型: ' + progress.llmModel
    }

    // 处理完成
    if (progress.stage === 'COMPLETED') {
      console.log('分析结果:', progress.data)
      document.getElementById('result').textContent = JSON.stringify(progress.data, null, 2)
      eventSource.close()
    }
    
    // 处理错误
    if (progress.stage === 'ERROR') {
      console.error('分析失败:', progress.error)
      alert('分析失败: ' + progress.error)
      eventSource.close()
    }
  }

  eventSource.onerror = (error) => {
    console.error('连接错误:', error)
    alert('连接失败，请重试')
    eventSource.close()
  }
}

// 使用
document.getElementById('analyze-btn').addEventListener('click', () => {
  const stockCode = document.getElementById('stock-code').value
  analyzeStockWithProgress(stockCode)
})
```

---

## 📊 进度事件数据结构

```typescript
interface AnalysisProgressEvent {
  stockCode: string          // 股票代码，如 "AAPL"
  stage: string              // 阶段枚举值
  stageDisplay: string       // 阶段中文显示名称
  stageCode: string          // 阶段代码
  message: string            // 当前阶段的描述信息
  llmModel?: string          // LLM 模型名称（仅在 CALLING_LLM 阶段）
  progress: number           // 进度百分比 0-100
  timestamp: number          // 时间戳（毫秒）
  data?: any                 // 最终结果数据（仅在 COMPLETED 阶段）
  error?: string             // 错误信息（仅在 ERROR 阶段）
}
```

### 阶段枚举

| Stage | 显示名称 | Progress | 说明 |
|-------|---------|----------|------|
| `STARTED` | 开始分析 | 0% | 初始化分析流程 |
| `FETCHING_DATA` | 访问 Alpha Vantage API | 20% | 从 Alpha Vantage 获取市场数据 |
| `FORMATTING_DATA` | 数据格式化 | 40% | 提取和格式化最新交易数据 |
| `CALLING_LLM` | 访问 LLM | 60% | 调用 LLM 进行智能分析 |
| `RETRIEVING` | 提取分析结果 | 80% | 从 LLM 响应中提取 JSON 结果 |
| `PERSISTING` | 保存分析记录 | 90% | 将结果保存到数据库 |
| `COMPLETED` | 分析完成 | 100% | 流程成功完成 |
| `ERROR` | 分析失败 | 0% | 流程出错 |

---

## 🎨 UI 设计建议

### 1. 进度条样式

```css
.progress-container {
  position: relative;
  width: 100%;
  height: 6px;
  background: linear-gradient(90deg, #e0e0e0 0%, #f5f5f5 100%);
  border-radius: 3px;
  overflow: hidden;
  box-shadow: inset 0 1px 3px rgba(0,0,0,0.1);
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, 
    #667eea 0%, 
    #764ba2 50%, 
    #f093fb 100%
  );
  background-size: 200% 100%;
  animation: shimmer 2s infinite;
  transition: width 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
```

### 2. 阶段图标

```vue
<template>
  <div class="stage-icons">
    <div 
      v-for="stage in stages" 
      :key="stage.code"
      :class="['stage-icon', { active: isActive(stage), completed: isCompleted(stage) }]"
    >
      <i :class="stage.icon"></i>
      <span>{{ stage.name }}</span>
    </div>
  </div>
</template>

<script setup>
const stages = [
  { code: 'fetching_data', name: 'Alpha Vantage', icon: 'cloud-download' },
  { code: 'formatting_data', name: '格式化', icon: 'file-code' },
  { code: 'calling_llm', name: 'AI 分析', icon: 'brain' },
  { code: 'retrieving', name: '提取结果', icon: 'check-circle' }
]
</script>
```

### 3. 动画效果

```css
/* 脉冲动画 */
.analyzing-pulse {
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.05); }
}

/* 旋转加载 */
.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
```

---

## 🔒 认证说明

由于 EventSource API 不支持自定义请求头，建议使用以下方式之一进行认证：

### 方式 1: Cookie 认证（推荐）
后端设置 HTTP-only Cookie，前端自动携带。

### 方式 2: URL 参数
```javascript
const token = localStorage.getItem('token')
const url = `/api/stocks/analysis/stream?stockCode=${stockCode}&token=${token}`
```

### 方式 3: 使用 fetch + ReadableStream（更灵活）
```javascript
const response = await fetch('/api/stocks/analysis/stream?stockCode=AAPL', {
  headers: {
    'Authorization': `Bearer ${token}`
  }
})

const reader = response.body.getReader()
const decoder = new TextDecoder()

while (true) {
  const { done, value } = await reader.read()
  if (done) break
  
  const text = decoder.decode(value)
  const events = text.split('\n\n')
  
  for (const event of events) {
    if (event.startsWith('data: ')) {
      const data = JSON.parse(event.substring(6))
      console.log(data)
    }
  }
}
```

---

## 🚀 性能优化

1. **连接复用**: 对同一股票的重复请求应先关闭旧连接
2. **超时处理**: 设置合理的超时时间（默认 3 分钟）
3. **错误重试**: 连接失败时提供重试机制
4. **资源清理**: 组件卸载时关闭 EventSource

```typescript
// Vue 3 示例
onBeforeUnmount(() => {
  if (eventSource) {
    eventSource.close()
  }
})

// React 示例
useEffect(() => {
  return () => {
    if (eventSource) {
      eventSource.close()
    }
  }
}, [])
```

---

## 📝 测试示例

### 使用 curl 测试

```bash
curl -N \
  -H "Accept: text/event-stream" \
  "http://localhost:8080/api/stocks/analysis/stream?stockCode=AAPL&analysisType=STRUCTURED"
```

预期输出：
```
data: {"stockCode":"AAPL","stage":"STARTED","stageDisplay":"开始分析","progress":0,...}

data: {"stockCode":"AAPL","stage":"FETCHING_DATA","stageDisplay":"访问 Alpha Vantage API","progress":20,...}

data: {"stockCode":"AAPL","stage":"FORMATTING_DATA","stageDisplay":"数据格式化","progress":40,...}

data: {"stockCode":"AAPL","stage":"CALLING_LLM","stageDisplay":"访问 LLM","llmModel":"DeepSeek","progress":60,...}

data: {"stockCode":"AAPL","stage":"RETRIEVING","stageDisplay":"提取分析结果","progress":80,...}

data: {"stockCode":"AAPL","stage":"PERSISTING","stageDisplay":"保存分析记录","progress":90,...}

data: {"stockCode":"AAPL","stage":"COMPLETED","stageDisplay":"分析完成","progress":100,"data":{...}}
```

---

## ✅ 总结

- ✅ 实时展示处理进度（7 个阶段）
- ✅ 显示当前使用的 LLM 模型
- ✅ 支持进度百分比（0-100%）
- ✅ 完整的错误处理
- ✅ 自动超时控制（3 分钟）
- ✅ 前端示例代码（Vue/React/原生 JS）
- ✅ 向后兼容（保留原有同步接口）

**推荐**: 在前端使用 SSE 流式接口以获得更好的用户体验！🎉

---

*文档更新时间: 2025-10-15*  
*版本: 1.0*  
*作者: AI Assistant*
