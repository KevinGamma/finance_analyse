<template>
  <div class="stock-home">
    <section class="hero">
      <h2>股票分析工作台</h2>
      <p>选择需要使用的功能模块，快速完成行情洞察与研究。</p>
    </section>

    <el-row :gutter="20" class="icon-grid">
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-comprehensive')">
          <div class="icon">📊</div>
          <h3>综合分析</h3>
          <p>基于多维数据生成完整的综合分析报告，辅助宏观判断。</p>
          <el-button type="primary" text @click.stop="go('stocks-comprehensive')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-structured')">
          <div class="icon">🧩</div>
          <h3>结构化洞察</h3>
          <p>提炼重点指标与建议，快速理解个股优劣与风险提示。</p>
          <el-button type="primary" text @click.stop="go('stocks-structured')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-kline')">
          <div class="icon">📈</div>
          <h3>K 线图</h3>
          <p>查看多周期 K 线与成交量走势，辅助技术分析判断。</p>
          <el-button type="primary" text @click.stop="go('stocks-kline')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-history')">
          <div class="icon">🗂</div>
          <h3>分析历史</h3>
          <p>回顾以往请求的分析结果，追踪结论与模型表现。</p>
          <el-button type="primary" text @click.stop="go('stocks-history')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="goPaperTrading()">
          <div class="icon">🎮</div>
          <h3>模拟交易</h3>
          <p>在虚拟账户中下单，跟踪持仓与盈亏，验证策略可行性。</p>
          <el-button type="primary" text @click.stop="goPaperTrading()">进入</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';

const router = useRouter();
const go = (name: string) => router.push({ name });
const goPaperTrading = () => router.push({ name: 'paper-trading' });
</script>

<style scoped>
.stock-home {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.hero {
  background: #fff;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(50, 71, 91, 0.12);
}

.hero h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #32475b;
}

.hero p {
  margin: 10px 0 0;
  color: #6b7a90;
}

.icon-grid {
  margin-top: 8px;
}

.icon-card {
  border-radius: 16px;
  min-height: 200px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-start;
  cursor: pointer;
}

.icon {
  width: 64px;
  height: 64px;
  display: grid;
  place-items: center;
  font-size: 36px;
  border-radius: 16px;
  background: #f0f4fa;
}

.icon-card h3 {
  margin: 0;
  font-size: 20px;
  color: #1f2d3d;
}

.icon-card p {
  margin: 0;
  color: #6b7a90;
}
</style>
