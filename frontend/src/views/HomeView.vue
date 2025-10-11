<template>
  <div class="home-page">
    <section class="hero">
      <h2>欢迎回来，{{ currentUser?.username }}！请选择需要执行的功能。</h2>
      <p>行情洞察、新闻分析、策略支持与模拟交易，一站式完成。</p>
    </section>

    <el-row :gutter="20" class="option-grid">
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>股票分析中心</h3>
            <p>查看综合/结构化分析、K 线图、历史记录与指标洞察。</p>
            <el-button type="primary" @click="goToStocks">进入股票模块</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>新闻智能解读</h3>
            <p>捕捉热点新闻脉络，洞察市场变化与潜在风险信号。</p>
            <el-button type="primary" plain @click="goToNews">前往新闻分析</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>模拟交易</h3>
            <p>使用虚拟资金实时下单，跟踪持仓、盈亏与交易记录。</p>
            <el-button type="primary" plain @click="goToPaperTrading">开启模拟下单</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>策略指挥台</h3>
            <p>借助智能对话与情景推演，为复杂决策提供灵感与支持。</p>
            <el-button type="primary" text @click="goToDecision">进入策略指挥台</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAuthState } from '../services/auth';

const router = useRouter();
const { currentUser } = useAuthState();

const goToStocks = () => router.push({ name: 'stocks-home' });
const goToNews = () => router.push({ name: 'news' });
const goToPaperTrading = () => router.push({ name: 'paper-trading' });
const goToDecision = () => router.push({ name: 'decision-support' });
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.hero {
  background: #ffffff;
  padding: 32px;
  border-radius: 16px;
  box-shadow: 0 12px 32px rgba(50, 71, 91, 0.12);
}

.hero h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #32475b;
}

.hero p {
  margin: 12px 0 0;
  font-size: 16px;
  color: #6b7a90;
}

.option-grid {
  margin-top: 8px;
}

.option-card {
  border-radius: 16px;
  min-height: 220px;
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-body h3 {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}

.card-body p {
  margin: 0;
  color: #6b7a90;
}

.el-button {
  align-self: flex-start;
}
</style>
