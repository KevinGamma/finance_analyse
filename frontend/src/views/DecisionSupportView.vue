<template>
  <div class="decision-support">
    <el-page-header content="公司跑团" icon="" class="page-heading">
      <template #title>
        <span>&#x6218;&#x672F;&#x6307;&#x6325;&#x53F0; ? Text RPG</span>
      </template>
      <template #content>
        <span class="subtitle">挑选好与坏的剧情选项，驱动公司的命运前进。</span>
      </template>
    </el-page-header>

    <el-card v-if="currentGameState" class="game-intro" shadow="hover">
      <div class="game-intro__header">
        <h3>{{ currentGameState.turnTitle }}</h3>
        <el-tag size="small" type="info">{{ currentGameState.momentumSummary }}</el-tag>
      </div>
      <p class="gm-tip">{{ currentGameState.gmTip }}</p>
      <p class="situation">{{ currentGameState.situationSummary }}</p>
    </el-card>
    <el-card v-else class="game-intro placeholder" shadow="hover">
      <p>还没有开局，取个公司代号，掷出第一颗骰子吧。</p>
    </el-card>

    <el-row v-if="currentGameState?.stats?.length" :gutter="16" class="stat-grid">
      <el-col v-for="stat in currentGameState.stats" :key="stat.name" :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card__header">
            <span>{{ stat.name }}</span>
            <el-tag size="small" type="success">{{ stat.mood }}</el-tag>
          </div>
          <div class="stat-card__value">{{ stat.currentValue }}</div>
          <div class="stat-card__range">预期：{{ stat.projectedRange }}</div>
          <el-progress :percentage="stat.momentum" :stroke-width="6" show-text="false" />
        </el-card>
      </el-col>
    </el-row>

    <el-card class="form-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>指令面板</span>
          <el-tag size="small" type="info">好或坏都算数，关键看你敢不敢选</el-tag>
        </div>
      </template>
      <el-form :model="form" label-width="120px" class="decision-form">
        <el-form-item label="&#x516c;&#x53f8;&#x4EE3;&#x53F7;">
          <el-input v-model="form.companyCode" placeholder="&#x4F8B;&#x5982;&#xFF1A;ACME" maxlength="16" />
        </el-form-item>

        <el-form-item label="&#x6307;&#x4EE4;&#x6A21;&#x5F0F;">
          <el-radio-group v-model="form.decisionMode">
            <el-radio-button label="OPTION">&#x9009;&#x9879;&#x56DE;&#x5408;</el-radio-button>
            <el-radio-button label="FREE_FORM">&#x81EA;&#x5B9A;&#x4E49;&#x5267;&#x672C;</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.decisionMode === 'OPTION'" label="&#x672C;&#x56DE;&#x5408;&#x884C;&#x52A8;">
          <div class="choice-grid">
            <div
              v-for="choice in decisionChoices"
              :key="choice.id"
              class="choice-card"
              :class="[
                `tone-${choice.tone || 'ally'}`,
                { active: form.selectedOption === choice.id }
              ]"
              @click="selectChoice(choice.id)"
            >
              <div class="choice-card__header">
                <el-tag size="small" :type="toneTagType(choice.tone)">
                  {{ toneLabels[choice.tone] ?? fallbackToneLabel }}
                </el-tag>
                <span class="choice-card__title">{{ choice.label }}</span>
                <el-icon v-if="form.selectedOption === choice.id" class="choice-card__icon">
                  <Check />
                </el-icon>
              </div>
              <p class="choice-card__desc">{{ choice.description }}</p>
              <p class="choice-card__hint">{{ choice.consequence }}</p>
            </div>
          </div>
        </el-form-item>

        <el-form-item v-else label="&#x5267;&#x60C5;&#x8349;&#x7A3F;">
          <el-input
            v-model="form.freeFormInput"
            type="textarea"
            :rows="4"
            placeholder="&#x5199;&#x4E0B;&#x5947;&#x8C0B;&#x5999;&#x8BA1;&#x6216;&#x98CE;&#x9669;&#x63D0;&#x793A;"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="isSubmitting" @click="submitDecision">&#x6267;&#x884C;&#x6307;&#x4EE4;</el-button>
          <el-button text :loading="isHistoryLoading" @click="loadHistory">&#x5237;&#x65B0;&#x5B58;&#x6863;</el-button>
          <el-button text type="warning" :loading="isResetting" @click="resetSession">&#x91CD;&#x65B0;&#x5F00;&#x59CB;</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" v-if="currentResult" class="result-row">
      <el-col :xs="24" :md="14">
        <el-card shadow="hover" class="result-card">
          <template #header>
            <div class="card-header">
              <span>故事发展</span>
              <el-tag type="success" v-if="currentResult.scenarioName">{{ currentResult.scenarioName }}</el-tag>
            </div>
          </template>
          <div class="narrative">
            <p v-for="(paragraph, index) in narrativeParagraphs" :key="index">{{ paragraph }}</p>
          </div>
          <div class="actions" v-if="currentResult.recommendedActions?.length">
            <h4>GM 建议的下一步</h4>
            <el-timeline>
              <el-timeline-item
                v-for="(action, index) in currentResult.recommendedActions"
                :key="index"
                :timestamp="`动作 ${index + 1}`"
                type="success"
              >
                {{ action }}
              </el-timeline-item>
            </el-timeline>
          </div>
          <div class="risks" v-if="currentResult.risksToMonitor?.length">
            <h4>风险观察</h4>
            <ul>
              <li v-for="risk in currentResult.risksToMonitor" :key="risk">{{ risk }}</li>
            </ul>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card shadow="hover" class="result-card">
          <template #header>
            <span>指标反馈</span>
          </template>
          <el-table :data="currentResult.indicatorImpacts" size="small" border>
            <el-table-column prop="indicator" label="指标" min-width="160" />
            <el-table-column prop="sentiment" label="倾向" width="80" />
            <el-table-column label="预期区间" min-width="200">
              <template #default="{ row }: { row: IndicatorImpactRangeDto }">
                {{ formatRange(row.baseline, row.expectedMin, row.expectedMax, row.units) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card shadow="hover" class="result-card backtest-card">
          <template #header>
            <span>历史战绩</span>
          </template>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="最佳窗口">
              {{ currentResult.backtestSummary.bestWindow.windowPeriod }} · 累计 {{ toPercent(currentResult.backtestSummary.bestWindow.cumulativeReturn) }}
            </el-descriptions-item>
            <el-descriptions-item label="中位窗口">
              {{ currentResult.backtestSummary.medianWindow.windowPeriod }} · 累计 {{ toPercent(currentResult.backtestSummary.medianWindow.cumulativeReturn) }}
            </el-descriptions-item>
            <el-descriptions-item label="最差窗口">
              {{ currentResult.backtestSummary.worstWindow.windowPeriod }} · 累计 {{ toPercent(currentResult.backtestSummary.worstWindow.cumulativeReturn) }}
            </el-descriptions-item>
            <el-descriptions-item label="胜率 / 波动">
              {{ toPercent(currentResult.backtestSummary.hitRate) }} · {{ toPercent(currentResult.backtestSummary.annualizedVolatility) }}
            </el-descriptions-item>
            <el-descriptions-item label="最大回撤 / 置信">
              {{ toPercent(currentResult.backtestSummary.maxDrawdown) }} · {{ currentResult.backtestSummary.confidenceDescription }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="history-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>存档时间线</span>
          <el-tag size="small">共 {{ history.length }} 条</el-tag>
        </div>
      </template>
      <el-empty v-if="!history.length && !isHistoryLoading" description="还没有存档" />
      <el-table
        v-else
        :data="history"
        size="small"
        @row-click="handleRowClick"
        class="history-table"
      >
        <el-table-column prop="companyCode" label="公司" width="120" />
        <el-table-column prop="scenarioName" label="场景" min-width="200" />
        <el-table-column label="剧情摘要" min-width="260">
          <template #default="{ row }">
            {{ row.llmNarrative?.slice(0, 120) }}<span v-if="row.llmNarrative && row.llmNarrative.length > 120">...</span>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="180">
          <template #default="{ row }">{{ formatDate(row.evaluatedAt) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { Check } from '@element-plus/icons-vue';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';

import { evaluateDecisionSupport, fetchDecisionSupportHistory, resetDecisionSupportHistory } from '../api/decisionSupport';
import type {
  DecisionMode,
  DecisionSupportRequestPayload,
  DecisionSupportResponseDto,
  IndicatorImpactRangeDto,
  StrategyGameChoice
} from '../types';
import { formatDate } from '../utils/display';

interface DecisionForm extends DecisionSupportRequestPayload {
  companyCode: string;
  decisionMode: DecisionMode;
  selectedOption?: string;
  freeFormInput?: string;
}

const defaultGameChoices: StrategyGameChoice[] = [
  {
    id: 'market_expansion',
    label: '【探索】试探新赛道',
    description: '派出小队先行踩点，逐步累计渠道经验。',
    tone: 'steady',
    consequence: '收益慢热，但几乎没有反噬'
  },
  {
    id: 'cost_reset',
    label: '【阵地】砍掉繁琐流程',
    description: '重构预算与流程，释放一点现金流护甲。',
    tone: 'bold',
    consequence: '成本下降明显，但士气需要额外照顾'
  },
  {
    id: 'ecosystem_partnership',
    label: '【联营】找同盟抱团发展',
    description: '寻找生态伙伴共享资源与 Buff。',
    tone: 'ally',
    consequence: '收益取决于协同执行力'
  },
  {
    id: 'reckless_publicity',
    label: '【豪赌】硬冲话题战',
    description: '把研发预算砸向整季广告战，换一次全城热度。',
    tone: 'chaotic',
    consequence: '声量可能爆炸，也可能被嘲到撤退'
  }
];

const toneLabels: Record<string, string> = {
  bold: '\u731b\u653b',
  steady: '\u7a33\u5065',
  chaotic: '\u5192\u9669',
  ally: '\u7ed3\u76df'
};
const fallbackToneLabel = '\u7b56\u7565';

const toneTagType = (tone: string) => {
  switch (tone) {
    case 'bold':
      return 'danger';
    case 'steady':
      return 'success';
    case 'chaotic':
      return 'warning';
    case 'ally':
      return 'info';
    default:
      return 'info';
  }
};



const form = reactive<DecisionForm>({
  companyCode: 'ACME',
  decisionMode: 'OPTION',
  selectedOption: defaultGameChoices[0]?.id ?? '',
  freeFormInput: '',
});

const currentResult = ref<DecisionSupportResponseDto | null>(null);
const history = ref<DecisionSupportResponseDto[]>([]);
const isSubmitting = ref(false);
const isHistoryLoading = ref(false);
const isResetting = ref(false);

const decisionChoices = computed<StrategyGameChoice[]>(() => {
  if (currentResult.value?.gameState?.choices?.length) {
    return currentResult.value.gameState.choices;
  }
  return defaultGameChoices;
});

const currentGameState = computed(() => currentResult.value?.gameState ?? null);

const narrativeParagraphs = computed(() => {

  if (!currentResult.value?.llmNarrative) {

    return [] as string[];

  }

  return currentResult.value.llmNarrative

    .split(/\r?\n+/)

    .map((paragraph) => paragraph.trim())

    .filter((paragraph) => paragraph.length > 0);

});

watch(decisionChoices, (choices) => {
  if (!choices.length) {
    form.selectedOption = '';
    return;
  }
  if (!choices.some((choice) => choice.id === form.selectedOption)) {
    form.selectedOption = choices[0].id;
  }
});

const selectChoice = (choiceId: string) => {
  form.selectedOption = choiceId;
  form.decisionMode = 'OPTION';
};

const submitDecision = async () => {
  if (!form.companyCode.trim()) {
    ElMessage.warning('GM：先给公司起个代号，才能刻章入册。');
    return;
  }
  if (form.decisionMode === 'OPTION' && !form.selectedOption) {
    ElMessage.warning('GM：掷骰前先挑一条冒险指令。');
    return;
  }
  if (form.decisionMode === 'FREE_FORM' && !form.freeFormInput?.trim()) {
    ElMessage.warning('GM：写点剧情草稿，让骰子知道往哪滚。');
    return;
  }

  const payload: DecisionSupportRequestPayload = {
    companyCode: form.companyCode.trim().toUpperCase(),
    decisionMode: form.decisionMode,
  };
  if (form.decisionMode === 'OPTION') {
    payload.selectedOption = form.selectedOption;
  } else {
    payload.freeFormInput = form.freeFormInput?.trim();
  }

  try {
    isSubmitting.value = true;
    const result = await evaluateDecisionSupport(payload);
    currentResult.value = result;
    history.value = [result, ...history.value.filter((item) => item.id !== result.id)];
    ElMessage.success('GM：新的剧情回合已解锁！');
  } catch (error) {
    ElMessage.error('GM：这次骰子从桌上掉了，再试一次。');
    console.error(error);
  } finally {
    isSubmitting.value = false;
  }
};

const loadHistory = async () => {
  try {
    isHistoryLoading.value = true;
    history.value = await fetchDecisionSupportHistory();
  } catch (error) {
    console.error(error);
    ElMessage.error('GM\uff1a\u5237\u65b0\u5386\u53f2\u65f6\u53d1\u751f\u4e0d\u5e78\u4e8b\u6545\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5\u3002');
  } finally {
    isHistoryLoading.value = false;
  }
};

const resetSession = async () => {
  try {
    isResetting.value = true;
    await resetDecisionSupportHistory();
    await loadHistory();
    currentResult.value = null;
    history.value = [];
    form.decisionMode = 'OPTION';
    form.freeFormInput = '';
    const defaultChoice = decisionChoices.value[0];
    form.selectedOption = defaultChoice ? defaultChoice.id : '';
    ElMessage.success('GM\uff1a\u91cd\u65b0\u5f00\u59cb\u6210\u529f\uff01');
  } catch (error) {
    console.error(error);
    ElMessage.error('GM\uff1a\u91cd\u7f6e\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5\u3002');
  } finally {
    isResetting.value = false;
  }
};

const handleRowClick = (row: DecisionSupportResponseDto) => {
  currentResult.value = row;
};

const formatRange = (baseline: number, min: number, max: number, units: string) => {
  const normalizedUnits = (units || '').toLowerCase();
  const formatValue = (value: number) => {
    if (Number.isNaN(value)) {
      return '-';
    }
    if (normalizedUnits === 'turns') {
      return `${value.toFixed(2)}x`;
    }
    if (units === '%') {
      return toPercent(value);
    }
    if (!units) {
      return value.toFixed(2);
    }
    return `${value.toFixed(2)} ${units}`;
  };
  const minText = formatValue(min);
  const maxText = formatValue(max);
  const baselineText = formatValue(baseline);
  return `${minText} ~ ${maxText}（基准 ${baselineText}）`;
};

const toPercent = (value: number) => {
  if (Number.isNaN(value)) {
    return '-';
  }
  return `${(value * 100).toFixed(1)}%`;
};

onMounted(async () => {
  await loadHistory();
  if (history.value.length) {
    currentResult.value = history.value[0];
  }
});
</script>

<style scoped>
.decision-support {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding-bottom: 32px;
}

.page-heading {
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 8px 24px rgba(50, 71, 91, 0.08);
}

.subtitle {
  color: #6b7a90;
  font-size: 14px;
}

.game-intro {
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(90, 141, 238, 0.12), rgba(132, 94, 247, 0.08));
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.game-intro.placeholder {
  background: #fff;
  color: #6b7a90;
}

.game-intro__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.game-intro__header h3 {
  margin: 0;
  font-size: 20px;
  color: #32475b;
}

.gm-tip {
  margin: 0;
  color: #4b64d3;
  font-weight: 600;
}

.situation {
  margin: 0;
  color: #32475b;
}

.stat-grid {
  margin-bottom: 8px;
}

.stat-card {
  border-radius: 16px;
  border: none;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-card__value {
  font-size: 24px;
  font-weight: 600;
  color: #1f2d3d;
}

.stat-card__range {
  color: #6b7a90;
}

.choice-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
  width: 100%;
}

.choice-card {
  border: 1px solid #e0e6f1;
  border-radius: 12px;
  padding: 16px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-height: 160px;
}

.choice-card:hover {
  border-color: #5a8dee;
}

.choice-card.active {
  border-color: #5a8dee;
  box-shadow: 0 12px 28px rgba(90, 141, 238, 0.24);
  transform: translateY(-2px);
}

.choice-card__header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.choice-card__title {
  font-weight: 600;
  color: #1f2d3d;
}

.choice-card__icon {
  margin-left: auto;
  color: #5a8dee;
}

.choice-card__desc {
  margin: 0;
  color: #32475b;
}

.choice-card__hint {
  margin: 0;
  color: #6b7a90;
  font-size: 13px;
}

.tone-bold {
  border-top: 4px solid #f76a6a;
}

.tone-steady {
  border-top: 4px solid #5ec987;
}

.tone-chaotic {
  border-top: 4px solid #f4b740;
}

.tone-ally {
  border-top: 4px solid #7a88ff;
}

.form-card {
  border-radius: 16px;
}

.decision-form {
  max-width: 820px;
}

.result-row {
  margin-bottom: 12px;
}

.result-card {
  border-radius: 16px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.narrative p {
  line-height: 1.6;
  color: #32475b;
}

.actions {
  margin-top: 16px;
}

.actions h4,
.risks h4 {
  margin-bottom: 8px;
  color: #1f2d3d;
}

.risks ul {
  margin: 0;
  padding-left: 18px;
  color: #6b7a90;
}

.backtest-card {
  margin-top: 20px;
}

.history-card {
  border-radius: 16px;
}

.history-table {
  cursor: pointer;
}

@media (max-width: 768px) {
  .decision-form {
    max-width: 100%;
  }
  .choice-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  }
  .result-card {
    margin-bottom: 16px;
  }
}
</style>
