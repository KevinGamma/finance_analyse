<template>
  <div class="home-page">
    <section class="hero">
      <!-- 修复乱码：欢迎语 -->
      <h2>欢迎回来，{{ currentUser?.username }}！请选择要执行的任务</h2>
      <p>一个融合行情、资讯与策略分析的协同平台</p>
    </section>

    <el-row :gutter="20" class="option-grid">
      <el-col :xs="24" :md="8">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>股票分析中心</h3>
            <p>查看综合 / 结构化分析、K 线图、历史回测及指标趋势等。</p>
            <el-button type="primary" @click="goToStocks">进入股票模块</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <h3>资讯情报</h3>
            <p>追踪市场热点、情绪变化与潜在风险信号。</p>
            <el-button type="primary" plain @click="goToNews">前往资讯分析</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="option-card" shadow="hover">
          <div class="card-body">
            <!-- 原本已有正确实体编码，这里统一成直接中文也可 -->
            <h3>战术指挥台</h3>
            <p>借助 DeepSeek 剧本引擎，选择按钮即可推进回合。</p>
            <el-button type="primary" text @click="goToDecision">打开战术指挥台</el-button>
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
