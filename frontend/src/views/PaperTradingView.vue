<template>
  <div class="paper-trading-page">
    <div class="page-actions">
      <el-button class="back-btn" type="primary" text @click="goBack">返回</el-button>
    </div>
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="order-card" shadow="hover">
          <template #header>
            <div class="card-title">模拟交易下单</div>
          </template>
          <el-form class="order-form" label-position="top">
            <el-form-item label="股票代码">
              <el-autocomplete
                v-model="orderForm.symbol"
                class="stock-autocomplete"
                :fetch-suggestions="fetchStockSuggestions"
                :debounce="250"
                :loading="searchLoading"
                :trigger-on-focus="false"
                maxlength="12"
                value-key="value"
                placeholder="输入股票代码或关键词"
                @keyup.enter="submitOrder"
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
            <el-form-item label="买卖方向">
              <el-radio-group v-model="orderForm.side">
                <el-radio-button label="BUY">买入</el-radio-button>
                <el-radio-button label="SELL">卖出</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="交易数量">
              <el-input-number
                v-model="orderForm.quantity"
                :min="orderQuantityMin"
                :max="orderQuantityMax"
                :step="100"
                :disabled="orderSubmitting"
                controls-position="right"
                class="quantity-input"
              />
              <div
                v-if="orderForm.side === 'SELL' && availableHoldings > 0"
                class="sell-quick-actions"
              >
                <span class="quick-actions-label">快捷数量：</span>
                <el-button size="small" plain @click="applySellQuantity('ALL')">全仓</el-button>
                <el-button size="small" plain @click="applySellQuantity(0.5)">1/2</el-button>
                <el-button size="small" plain @click="applySellQuantity(1 / 3)">1/3</el-button>
                <el-button size="small" plain @click="applySellQuantity(0.25)">1/4</el-button>
              </div>
            </el-form-item>
            <el-form-item label="行情时间维度">
              <el-select v-model="orderForm.interval" placeholder="选择行情间隔" style="width: 180px">
                <el-option v-for="item in intervals" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="orderSubmitting" @click="submitOrder">提交订单</el-button>
              <el-button text @click="refreshSummary" :loading="summaryLoading">刷新数据</el-button>
            </el-form-item>
          </el-form>
          <p class="last-updated">最近更新：{{ lastUpdated }}</p>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="account-card" shadow="hover">
          <template #header>
            <div class="card-title">账户概览</div>
          </template>
          <div v-if="summary" class="account-stats">
            <div class="stat-block">
              <div class="stat-label">可用现金</div>
              <div class="stat-value">{{ formatCurrency(summary.account.cashBalance) }}</div>
            </div>
            <div class="stat-block">
              <div class="stat-label">股票市值</div>
              <div class="stat-value">{{ formatCurrency(summary.account.totalMarketValue) }}</div>
            </div>
            <div class="stat-block">
              <div class="stat-label">总权益</div>
              <div class="stat-value primary">{{ formatCurrency(summary.account.totalEquity) }}</div>
            </div>
            <div class="stat-block">
              <div class="stat-label">累计盈亏</div>
              <div :class="['stat-value', summary.account.cumulativePnl >= 0 ? 'positive' : 'negative']">
                {{ formatCurrency(summary.account.cumulativePnl) }}
              </div>
            </div>
          </div>
          <el-empty v-else description="正在加载账户数据..." />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt20">
      <el-col :xs="24" :lg="12">
        <el-card class="positions-card" shadow="hover">
          <template #header>
            <div class="card-title">持仓列表</div>
          </template>
          <el-table
            :data="summary?.positions ?? []"
            :loading="summaryLoading"
            border
            height="420"
            empty-text="暂无持仓"
            highlight-current-row
            row-key="symbol"
            :current-row-key="selectedPositionSymbol"
            @row-click="handlePositionClick"
          >
            <el-table-column prop="symbol" label="股票" width="120" />
            <el-table-column prop="quantity" label="持仓股数" width="120" />
            <el-table-column label="持仓成本" width="140">
              <template #default="scope">{{ formatCurrency(scope.row.averageCost) }}</template>
            </el-table-column>
            <el-table-column label="最新价" width="140">
              <template #default="scope">{{ formatNullableCurrency(scope.row.marketPrice) }}</template>
            </el-table-column>
            <el-table-column label="市值" width="160">
              <template #default="scope">{{ formatNullableCurrency(scope.row.marketValue) }}</template>
            </el-table-column>
            <el-table-column label="浮动盈亏" min-width="160">
              <template #default="scope">
                <span
                  :class="scope.row.unrealizedPnl === null ? '' : scope.row.unrealizedPnl >= 0 ? 'positive' : 'negative'"
                >
                  {{ formatNullableCurrency(scope.row.unrealizedPnl) }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="orders-card" shadow="hover">
          <template #header>
            <div class="card-title">最近成交</div>
          </template>
          <el-table
            :data="summary?.recentOrders ?? []"
            :loading="summaryLoading"
            border
            height="420"
            empty-text="暂无成交记录"
          >
            <el-table-column prop="executedAt" label="成交时间" width="180">
              <template #default="scope">{{ formatDate(scope.row.executedAt) }}</template>
            </el-table-column>
            <el-table-column prop="symbol" label="股票" width="120" />
            <el-table-column prop="side" label="方向" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.side === 'BUY' ? 'success' : 'danger'">
                  {{ scope.row.side === 'BUY' ? '买入' : '卖出' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="100" />
            <el-table-column label="成交价" width="130">
              <template #default="scope">{{ formatCurrency(scope.row.executedPrice) }}</template>
            </el-table-column>
            <el-table-column label="成交金额" min-width="150">
              <template #default="scope">{{ formatCurrency(scope.row.executedValue) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import { useRouter } from 'vue-router';

import { fetchPaperTradingSummary, placePaperOrder } from '../api/paperTrading';
import { searchStockSymbols } from '../api/stockAnalysis';
import type { IntradayInterval, PaperOrderPayload, PaperTradingSummaryDto, StockSuggestion } from '../types';
import { formatDate } from '../utils/display';
import { extractErrorMessage } from '../utils/errors';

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

const summary = ref<PaperTradingSummaryDto | null>(null);
const summaryLoading = ref(false);
const orderSubmitting = ref(false);
const searchLoading = ref(false);
const selectedPositionSymbol = ref<string | null>(null);

const orderForm = reactive<PaperOrderPayload>({
  symbol: '',
  side: 'BUY',
  quantity: 100,
  interval: '5min'
});


type PaperPosition = PaperTradingSummaryDto['positions'][number];

const normalizedSymbol = computed(() => orderForm.symbol.trim().toUpperCase());

const matchedPosition = computed<PaperPosition | null>(() => {
  if (!summary.value) {
    return null;
  }
  const symbol = normalizedSymbol.value;
  if (!symbol) {
    return null;
  }
  return summary.value.positions.find((position) => position.symbol.toUpperCase() === symbol) ?? null;
});

const sellableQuantity = computed(() => {
  if (orderForm.side !== 'SELL') {
    return Number.MAX_SAFE_INTEGER;
  }
  return matchedPosition.value?.quantity ?? 0;
});

const availableHoldings = computed(() => matchedPosition.value?.quantity ?? 0);

const orderQuantityMin = computed(() => {
  if (orderForm.side !== 'SELL') {
    return 1;
  }
  return sellableQuantity.value === 0 ? 0 : 1;
});

const orderQuantityMax = computed(() => {
  if (orderForm.side !== 'SELL') {
    return Number.MAX_SAFE_INTEGER;
  }
  return Math.max(0, sellableQuantity.value);
});

const MIN_QUERY_LENGTH = 2;

const lastUpdated = computed(() => {
  if (!summary.value) {
    return '暂无数据';
  }
  return formatDate(summary.value.generatedAt);
});

function formatCurrency(value: number | null | undefined) {
  if (value == null) {
    return '—';
  }
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatNullableCurrency(value: number | null) {
  if (value == null) {
    return '—';
  }
  return formatCurrency(value);
}

function clampSellQuantity() {
  if (orderForm.side !== 'SELL') {
    if (orderForm.quantity < 1) {
      orderForm.quantity = 1;
    }
    return;
  }
  const limit = sellableQuantity.value;
  if (limit <= 0) {
    orderForm.quantity = 0;
    return;
  }
  if (orderForm.quantity > limit) {
    orderForm.quantity = limit;
  } else if (orderForm.quantity < 1) {
    orderForm.quantity = 1;
  }
}

watch(
  () => [orderForm.side, normalizedSymbol.value, sellableQuantity.value],
  () => {
    clampSellQuantity();
  },
  { immediate: true }
);

watch(summary, (value) => {
  if (!value) {
    selectedPositionSymbol.value = null;
    return;
  }
  if (selectedPositionSymbol.value) {
    const exists = value.positions.some((position) => position.symbol === selectedPositionSymbol.value);
    if (!exists) {
      selectedPositionSymbol.value = null;
    }
  }
});

watch(normalizedSymbol, (symbol) => {
  if (!summary.value) {
    selectedPositionSymbol.value = null;
    return;
  }
  if (!symbol) {
    selectedPositionSymbol.value = null;
    return;
  }
  const matched = summary.value.positions.find((position) => position.symbol.toUpperCase() === symbol);
  selectedPositionSymbol.value = matched ? matched.symbol : null;
});

async function refreshSummary() {
  summaryLoading.value = true;
  try {
    summary.value = await fetchPaperTradingSummary(orderForm.interval as IntradayInterval);
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    summaryLoading.value = false;
  }
}

async function submitOrder() {
  if (!orderForm.symbol.trim()) {
    ElMessage.warning('���������Ʊ����');
    return;
  }
  if (orderForm.side === 'SELL') {
    const holdings = matchedPosition.value?.quantity ?? 0;
    if (holdings <= 0) {
      ElMessage.warning('当前无可用持仓数量');
      return;
    }
    if (orderForm.quantity > holdings) {
      orderForm.quantity = holdings;
      ElMessage.warning('卖出数量已调整为持仓上限');
      return;
    }
  }
  if (orderForm.quantity <= 0) {
    ElMessage.warning('��������������� 0');
    return;
  }
  orderSubmitting.value = true;
  try {
    summary.value = await placePaperOrder({
      symbol: orderForm.symbol.trim().toUpperCase(),
      side: orderForm.side,
      quantity: orderForm.quantity,
      interval: orderForm.interval
    });
    ElNotification.success({
      title: 'ģ���µ��ɹ�',
      message: `��${orderForm.side === 'BUY' ? '����' : '����'} ${orderForm.quantity} �� ${orderForm.symbol.toUpperCase()}`,
      duration: 5000
    });
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    orderSubmitting.value = false;
  }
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
    const mapped = suggestions.map((suggestion) => {
      const name = suggestion.shortName || suggestion.longName || '';
      const metaParts = [suggestion.exchange, suggestion.region].filter((part): part is string => !!part && part.trim().length > 0);
      return {
        value: suggestion.symbol,
        display: name || suggestion.symbol,
        meta: metaParts.join(' · ') || suggestion.type || undefined,
        source: suggestion
      } as SuggestionOption;
    });
    cb(mapped);
  } catch (error) {
    console.debug('获取股票候选失败', error);
    cb([]);
  } finally {
    searchLoading.value = false;
  }
}

function handleSuggestionSelect(option: SuggestionOption) {
  orderForm.symbol = option.value;
}


function handlePositionClick(row: PaperPosition) {
  selectedPositionSymbol.value = row.symbol;
  orderForm.symbol = row.symbol;
  if (orderForm.side === 'SELL' && orderForm.quantity > row.quantity) {
    orderForm.quantity = row.quantity;
  }
}

function applySellQuantity(fraction: number | 'ALL') {
  if (orderForm.side !== 'SELL') {
    orderForm.side = 'SELL';
  }
  const holdings = matchedPosition.value?.quantity ?? 0;
  if (holdings <= 0) {
    ElMessage.warning('当前无可用持仓数量');
    return;
  }
  const nextQuantity = fraction === 'ALL' ? holdings : Math.max(1, Math.floor(holdings * fraction));
  orderForm.quantity = Math.min(holdings, nextQuantity);
}

onMounted(async () => {
  await refreshSummary();
});
</script>

<style scoped>
.paper-trading-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 4px;
}

.back-btn {
  font-weight: 600;
  color: var(--el-color-primary);
}

.back-btn:hover {
  color: var(--el-color-primary-dark-2, #337ecc);
}

.card-title {
  font-weight: 700;
  font-size: 18px;
  color: #32475b;
}

.order-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stock-autocomplete {
  width: 100%;
}

.suggestion-option {
  display: flex;
  flex-direction: column;
  gap: 4px;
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

.quantity-input {
  width: 200px;
}


.sell-quick-actions {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-actions-label {
  font-size: 13px;
  color: #6b7a90;
}

.account-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 16px;
}

.stat-block {
  background: #f7f9fc;
  border-radius: 10px;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-label {
  font-size: 13px;
  color: #6b7a90;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #32475b;
}

.stat-value.primary {
  color: #3a8ee6;
}

.stat-value.positive {
  color: #1f8a70;
}

.stat-value.negative {
  color: #d14343;
}

.last-updated {
  margin: 12px 0 0;
  font-size: 13px;
  color: #909399;
}

.mt20 {
  margin-top: 20px;
}

.positive {
  color: #1f8a70;
}

.negative {
  color: #d14343;
}

@media (max-width: 900px) {
  .account-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
