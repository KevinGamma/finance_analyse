<template>
  <div class="stock-home">
    <section class="hero">
      <h2>股票分析功能</h2>
      <p>请选择要使用的功能模块。</p>
    </section>

    <el-row :gutter="20" class="icon-grid">
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-comprehensive')">
          <div class="icon">🧠</div>
          <h3>综合分析</h3>
          <p>根据您提交的股票代码，生成综合分析报告。</p>
          <el-button type="primary" text @click.stop="go('stocks-comprehensive')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-structured')">
          <div class="icon">🧩</div>
          <h3>结构化分析</h3>
          <p>获取结构化要点与建议，便于快速决策。</p>
          <el-button type="primary" text @click.stop="go('stocks-structured')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-kline')">
          <div class="icon">📈</div>
          <h3>K线图查看</h3>
          <p>选择股票与时间粒度，查看K线与成交量。</p>
          <el-button type="primary" text @click.stop="go('stocks-kline')">进入</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12" :lg="6">
        <el-card class="icon-card" shadow="hover" @click="go('stocks-history')">
          <div class="icon">🕒</div>
          <h3>历史记录</h3>
          <p>在这里浏览您的近期分析记录，查看历史详情。</p>
          <el-button type="primary" text @click.stop="go('stocks-history')">进入</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';

const router = useRouter();
const go = (name: string) => router.push({ name });
</script>

<style scoped>
.stock-home {
  display: flex;
  flex-direction: column;
  gap: 32px;
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  padding: 40px 36px;
  border-radius: 24px;
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.15),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
  position: relative;
  overflow: hidden;
}

.hero::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.hero h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.hero p {
  margin: 14px 0 0;
  color: #718096;
  font-size: 16px;
  font-weight: 500;
}

.icon-grid {
  margin-top: 8px;
}

.icon-card {
  border-radius: 20px;
  min-height: 240px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: flex-start;
  cursor: pointer;
  padding: 28px 24px;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  box-shadow: 
    0 10px 40px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
}

.icon-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  opacity: 0;
  transition: opacity 0.4s ease;
}

.icon-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 
    0 20px 60px rgba(102, 126, 234, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset;
}

.icon-card:hover::before {
  opacity: 1;
}

.icon {
  width: 72px;
  height: 72px;
  display: grid;
  place-items: center;
  font-size: 40px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
}

.icon-card:hover .icon {
  transform: scale(1.1) rotate(5deg);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.35);
}

.icon-card h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #2d3748;
  letter-spacing: -0.3px;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.icon-card:hover h3 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  transform: translateX(4px);
}

.icon-card p {
  margin: 0;
  color: #718096;
  font-size: 14px;
  line-height: 1.6;
  font-weight: 500;
  position: relative;
  z-index: 1;
  flex: 1;
}

.el-button {
  align-self: flex-start;
  font-weight: 600;
  padding: 10px 20px;
  border-radius: 10px;
  font-size: 14px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.el-button.is-text {
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.icon-card:hover .el-button.is-text {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  color: white;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

@media (max-width: 768px) {
  .hero {
    padding: 28px 24px;
  }
  
  .hero h2 {
    font-size: 24px;
  }
  
  .hero p {
    font-size: 14px;
  }
  
  .icon-card {
    min-height: 220px;
    padding: 24px 20px;
    margin-bottom: 16px;
  }
  
  .icon {
    width: 64px;
    height: 64px;
    font-size: 36px;
  }
  
  .icon-card h3 {
    font-size: 18px;
  }
}
</style>

