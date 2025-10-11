<template>
  <div class="stock-kline">
    <el-card class="kline-card" shadow="hover">
      <template #header>
        <div class="kline-card-header">
          <div class="left">
            <h3 class="card-title">K 线图查看</h3>
            <p v-if="klineMetaDetails" class="kline-meta">{{ klineMetaDetails }}</p>
          </div>
          <div class="right">
            <el-form class="kline-form" inline size="small" @submit.prevent>
              <el-form-item>
                <el-autocomplete
                  v-model="form.symbol"
                  class="stock-autocomplete"
                  :fetch-suggestions="fetchStockSuggestions"
                  :debounce="250"
                  :loading="searchLoading"
                  :trigger-on-focus="false"
                  maxlength="12"
                  value-key="value"
                  placeholder="输入股票代码或关键词"
                  @keyup.enter="load"
                  @select="handleSuggestionSelect"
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
                <el-select v-model="form.interval" placeholder="时间间隔" style="width: 120px">
                  <el-option v-for="item in intervals" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="load">获取 K 线</el-button>
              </el-form-item>
            </el-form>
            <el-button class="back-btn" text type="primary" @click="goBack">返回</el-button>
          </div>
        </div>
      </template>
      <div class="kline-body">
        <KLineChart v-if="candles.length" :candles="candles" :height="560" />
        <el-empty v-else description="请输入股票代码并选择时间间隔以查看 K 线图" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import KLineChart from '../components/KLineChart.vue';
import { fetchIntradaySeries, mapIntradayToCandles, searchStockSymbols } from '../api/stockAnalysis';
import type { IntradayInterval, StockSuggestion, TimeSeriesCandle } from '../types';
import { extractErrorMessage } from '../utils/errors';
import { useRouter } from 'vue-router';

interface SuggestionOption {
  value: string;
  display: string;
  meta?: string;
  source: StockSuggestion;
}

const router = useRouter();
const goBack = () => router.push({ name: 'stocks-home' });

const intervals = [
  { label: '1 分钟', value: '1min' },
  { label: '5 分钟', value: '5min' },
  { label: '15 分钟', value: '15min' },
  { label: '30 分钟', value: '30min' },
  { label: '60 分钟', value: '60min' }
] as const;

const form = reactive({ symbol: '', interval: '1min' as IntradayInterval });
const loading = ref(false);
const candles = ref<TimeSeriesCandle[]>([]);
const lastRefreshed = ref<string | null>(null);
const timezone = ref<string | null>(null);
const searchLoading = ref(false);

const MIN_QUERY_LENGTH = 2;

const klineMetaDetails = computed(() => {
  const parts: string[] = [];
  if (lastRefreshed.value) {
    parts.push('最后刷新：' + fmt(lastRefreshed.value));
  }
  if (timezone.value) {
    parts.push('时区：' + timezone.value);
  }
  return parts.join(' | ');
});

function fmt(ts: string) {
  const d = new Date(ts.replace(' ', 'T'));
  if (Number.isNaN(d.getTime())) {
    return ts;
  }
  const pad = (n: number) => String(n).padStart(2, '0');
  return (
    d.getFullYear() +
    '-' +
    pad(d.getMonth() + 1) +
    '-' +
    pad(d.getDate()) +
    ' ' +
    pad(d.getHours()) +
    ':' +
    pad(d.getMinutes()) +
    ':' +
    pad(d.getSeconds())
  );
}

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
    console.debug('获取股票候选失败', error);
    cb([]);
  } finally {
    searchLoading.value = false;
  }
}

function handleSuggestionSelect(option: SuggestionOption) {
  form.symbol = option.value;
}

async function load() {
  const symbol = form.symbol.trim().toUpperCase();
  if (!symbol) {
    ElMessage.warning('请输入股票代码');
    return;
  }
  if (!/^[A-Za-z.\-]{1,20}$/.test(symbol)) {
    ElMessage.warning('股票代码格式不正确');
    return;
  }
  loading.value = true;
  try {
    const series = await fetchIntradaySeries(symbol, form.interval);
    lastRefreshed.value = series.lastRefreshed ?? null;
    timezone.value = series.timezone ?? null;
    candles.value = mapIntradayToCandles(series);
    if (!candles.value.length) {
      ElMessage.info('未获取到该区间的 K 线数据');
    }
  } catch (e) {
    candles.value = [];
    ElMessage.error(extractErrorMessage(e));
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.stock-kline {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.kline-card {
  border-radius: 16px;
}

.kline-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  margin: 0;
  font-weight: 700;
  font-size: 18px;
  color: #32475b;
}

.kline-meta {
  margin: 6px 0 0;
  color: #6b7a90;
  font-size: 13px;
}

.right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-btn {
  font-weight: 500;
}

.stock-autocomplete {
  width: 220px;
}

.suggestion-option {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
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
