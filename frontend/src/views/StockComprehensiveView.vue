<template>
  <div class="stock-comprehensive">
    <el-card class="form-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="card-title">综合分析</div>
          <el-button class="back-btn" text type="primary" @click="goBack">返回</el-button>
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
            @keyup.enter="submitStockForm"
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
          <el-button type="primary" :loading="stockLoading" @click="submitStockForm">生成综合分析</el-button>
        </el-form-item>
      </el-form>
      <el-divider />
      <section>
        <h3 class="section-title">最新综合分析结果</h3>
        <el-empty v-if="!stockAnalysisResult" description="提交股票代码后将显示分析报告" />
        <div v-else class="analysis-result">
          <p class="analysis-result__meta">
            <strong>{{ stockAnalysisResult.stockCode }}</strong>
            <span>{{ formatDate(stockAnalysisResult.requestedAt) }}</span>
          </p>
          <el-scrollbar class="analysis-result__scroll">
            <pre>{{ toReadableText(stockAnalysisResult.analysis) }}</pre>
          </el-scrollbar>
        </div>
      </section>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { analyzeStock, searchStockSymbols } from '../api/stockAnalysis';
import type { StockAnalysisResponse, StockSuggestion } from '../types';
import { formatDate, toReadableText } from '../utils/display';
import { extractErrorMessage } from '../utils/errors';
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
const stockLoading = ref(false);
const stockAnalysisResult = ref<StockAnalysisResponse | null>(null);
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

async function submitStockForm() {
  if (!stockFormRef.value) {
    return;
  }
  try {
    await stockFormRef.value.validate();
  } catch {
    return;
  }
  stockLoading.value = true;
  try {
    const code = stockForm.stockCode.trim().toUpperCase();
    const response = await analyzeStock({ stockCode: code, analysisType: 'COMPREHENSIVE' });
    stockAnalysisResult.value = response;
    stockForm.stockCode = '';
    ElNotification.success({
      title: '分析完成',
      message: '“' + response.stockCode + '”的综合分析已生成',
      duration: 6000
    });
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    stockLoading.value = false;
  }
}
</script>

<style scoped>
.stock-comprehensive {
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

.back-btn {
  font-weight: 500;
}

.analysis-form {
  margin-bottom: 16px;
}

.section-title {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
  color: #3a8ee6;
}

.analysis-result {
  background: #f7f9fc;
  border-radius: 10px;
  padding: 16px 14px;
}

.analysis-result__meta {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  margin-bottom: 8px;
  color: #3a8ee6;
  font-weight: 500;
}

.analysis-result__scroll {
  max-height: 320px;
  background: #f0f4fa;
  border-radius: 6px;
  padding: 8px 10px;
}

.analysis-result pre {
  margin: 0;
  font-family: 'Fira Code', Consolas, monospace;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 15px;
  color: #222;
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
