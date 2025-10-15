<template>
  <div class="stock-structured">
    <el-card class="form-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="card-title">结构化分析</div>
          <el-button class="back-btn" @click="goBack">返回</el-button>
        </div>
      </template>
      <el-form
        ref="stockFormRef"
        :model="stockForm"
        :rules="stockRules"
        label-position="top"
        class="analysis-form"
      >
        <el-form-item label="股票代码" prop="stockCode">
          <el-autocomplete
            v-model="stockForm.stockCode"
            :fetch-suggestions="fetchStockSuggestions"
            :debounce="250"
            :loading="searchLoading"
            :trigger-on-focus="false"
            maxlength="12"
            value-key="value"
            placeholder="输入股票代码或关键词"
            class="stock-autocomplete"
            @select="handleSuggestionSelect"
            @keyup.enter="submit"
          >
            <template #default="{ item }">
              <div class="suggestion-option">
                <span class="suggestion-symbol">{{ item.value }}</span>
                <span class="suggestion-name">{{ item.display }}</span>
                <span class="suggestion-meta" v-if="item.meta">{{ item.meta }}</span>
              </div>
            </template>
          </el-autocomplete>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">生成结构化分析</el-button>
        </el-form-item>
      </el-form>
      <el-divider />
      <section>
        <h3 class="section-title">结构化速览</h3>
        <el-empty v-if="!data" description="提交股票代码后将显示结构化要点" />
        <template v-else>
          <StockAdvicePanel :data="data" />
          <div class="kline-wrap">
            <h4 class="section-sub-title">提取的 K 线</h4>
            <el-empty v-if="!candles.length" description="暂无时间序列数据" />
            <KLineChart v-else :candles="candles" :height="420" />
          </div>
        </template>
      </section>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { analyzeStock, extractTimeSeries, searchStockSymbols, toExtractedJson } from '../api/stockAnalysis';
import type { ExtractedJson, SingleStockApiResponse, StockSuggestion, TimeSeriesCandle } from '../types';
import { extractErrorMessage } from '../utils/errors';
import StockAdvicePanel from '../components/StockAdvicePanel.vue';
import KLineChart from '../components/KLineChart.vue';
import { useRouter } from 'vue-router';

interface StockFormModel {
  stockCode: string;
}

interface SuggestionOption {
  value: string;
  display: string;
  meta?: string;
  source: StockSuggestion;
}

const router = useRouter();
const goBack = () => router.push({ name: 'stocks-home' });

const stockFormRef = ref<FormInstance>();
const stockForm = reactive<StockFormModel>({ stockCode: '' });
const loading = ref(false);
const data = ref<ExtractedJson | null>(null);
const candles = ref<TimeSeriesCandle[]>([]);
const searchLoading = ref(false);

const stockRules = reactive<FormRules<StockFormModel>>({
  stockCode: [
    { required: true, message: '请输入股票代码或关键词', trigger: 'blur' },
    {
      pattern: /^[A-Za-z0-9.\-]{1,12}$/,
      message: '请输入有效的股票代码（仅限字母、数字、. 或 -），或从列表中选择',
      trigger: 'blur'
    }
  ]
});

const MIN_QUERY_LENGTH = 2;

function toSuggestionOption(suggestion: StockSuggestion): SuggestionOption {
  const name = suggestion.shortName || suggestion.longName || '';
  const metaParts = [suggestion.exchange, suggestion.region].filter(
    (part): part is string => !!part && part.trim().length > 0
  );
  return {
    value: suggestion.symbol,
    display: name || suggestion.symbol,
    meta: metaParts.join(' · ') || suggestion.type || undefined,
    source: suggestion
  };
}

async function fetchStockSuggestions(queryString: string, cb: (results: SuggestionOption[]) => void) {
  const trimmed = queryString.trim();
  if (trimmed.length < MIN_QUERY_LENGTH) {
    cb([]);
    return;
  }
  searchLoading.value = true;
  try {
    const suggestions = await searchStockSymbols(trimmed);
    cb(suggestions.map(toSuggestionOption));
  } catch (error) {
    console.debug('Failed to fetch stock suggestions', error);
    cb([]);
  } finally {
    searchLoading.value = false;
  }
}

function handleSuggestionSelect(option: SuggestionOption) {
  stockForm.stockCode = option.value;
  if (stockFormRef.value) {
    stockFormRef.value.clearValidate('stockCode');
  }
}

async function submit() {
  if (!stockFormRef.value) {
    return;
  }
  try {
    await stockFormRef.value.validate();
  } catch {
    return;
  }
  loading.value = true;
  try {
    const code = stockForm.stockCode.trim().toUpperCase();
    const resp = await analyzeStock({ stockCode: code, analysisType: 'STRUCTURED' });
    data.value = toExtractedJson(resp.analysis as SingleStockApiResponse);
    
    // Try to extract time_series from merged data first, then fall back to old method
    if (data.value && data.value.time_series && Array.isArray(data.value.time_series)) {
      candles.value = data.value.time_series;
    } else {
      candles.value = extractTimeSeries(resp.analysis as SingleStockApiResponse);
    }
    
    stockForm.stockCode = '';
    ElNotification.success({
      title: '分析完成',
      message: '"' + code + '"的结构化分析已生成',
      duration: 6000
    });
  } catch (err) {
    data.value = null;
    candles.value = [];
    ElMessage.error(extractErrorMessage(err));
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.stock-structured {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: 700;
  font-size: 18px;
  color: #32475b;
}

/* back-btn 样式已在 App.vue 中全局定义 */

.analysis-form {
  margin-bottom: 16px;
}

.section-title {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #3a8ee6;
}

.section-sub-title {
  margin: 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: #32475b;
}

.kline-wrap {
  margin-top: 12px;
}

.stock-autocomplete {
  width: 100%;
}

.suggestion-option {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
  padding: 4px 0;
}

.suggestion-symbol {
  font-weight: 600;
  color: #1f4e78;
}

.suggestion-name {
  font-size: 13px;
  color: #3c4858;
}

.suggestion-meta {
  font-size: 12px;
  color: #909399;
}
</style>
