<template>
  <div class="home-page">
    <section class="hero">
      <!-- 修复乱码：欢迎语 -->
      <h2>欢迎回来，{{ currentUser?.username }}！请选择要执行的任务</h2>
      <p>一个融合行情、资讯与策略分析的协同平台</p>
    </section>

    <el-row :gutter="20" class="option-grid">
      <el-col :xs="24" :md="8">
        <el-card class="option-card card-blue-cyan" shadow="hover">
          <div class="card-body">
            <h3>股票分析中心</h3>
            <p>查看综合 / 结构化分析、K 线图、历史回测及指标趋势等。</p>
            <el-button type="primary" @click="goToStocks">进入股票模块</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="option-card card-emerald-lime" shadow="hover">
          <div class="card-body">
            <h3>资讯情报</h3>
            <p>追踪市场热点、情绪变化与潜在风险信号。</p>
            <el-button type="primary" plain @click="goToNews">前往资讯分析</el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card class="option-card card-orange-rose" shadow="hover">
          <div class="card-body">
            <!-- 原本已有正确实体编码，这里统一成直接中文也可 -->
            <h3>战术指挥台</h3>
            <p>借助 DeepSeek 剧本引擎，选择按钮即可推进回合。</p>
            <el-button type="primary" @click="goToDecision">打开战术指挥台</el-button>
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
  gap: 40px;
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
  padding: 48px 40px;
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
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #2d3748 0%, #4a5568 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.3;
  letter-spacing: -0.5px;
}

.hero p {
  margin: 16px 0 0;
  font-size: 17px;
  color: #718096;
  font-weight: 500;
  line-height: 1.6;
}

.option-grid {
  margin-top: 8px;
}

.option-card {
  border-radius: 20px;
  min-height: 260px;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  box-shadow: 
    0 10px 40px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
}

.option-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100%;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  opacity: 0;
  transition: opacity 0.4s ease;
}

.option-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 
    0 20px 60px rgba(102, 126, 234, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset;
}

.option-card:hover::before {
  opacity: 1;
}

/* 多彩卡片渐变边框 */
.card-blue-cyan::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #3b82f6 0%, #06b6d4 100%);
  border-radius: 20px 20px 0 0;
}

.card-blue-cyan:hover {
  box-shadow: 
    0 20px 60px rgba(59, 130, 246, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset !important;
}

.card-emerald-lime::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #10b981 0%, #84cc16 100%);
  border-radius: 20px 20px 0 0;
}

.card-emerald-lime:hover {
  box-shadow: 
    0 20px 60px rgba(16, 185, 129, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset !important;
}

.card-orange-rose::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #f97316 0%, #f43f5e 100%);
  border-radius: 20px 20px 0 0;
}

.card-orange-rose:hover {
  box-shadow: 
    0 20px 60px rgba(249, 115, 22, 0.3),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset !important;
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.card-body h3 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  letter-spacing: -0.3px;
  transition: all 0.3s ease;
}

.option-card:hover .card-body h3 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  transform: translateX(4px);
}

.card-body p {
  margin: 0;
  color: #718096;
  font-size: 15px;
  line-height: 1.7;
  font-weight: 500;
}

.el-button {
  align-self: flex-start;
  font-weight: 600 !important;
  padding: 12px 24px !important;
  border-radius: 12px !important;
  font-size: 15px !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2) !important;
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
  color: white !important;
}

.el-button--primary:hover {
  transform: translateY(-2px) !important;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4) !important;
  color: white !important;
}

.el-button.is-plain {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: white !important;
  border: none !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3) !important;
}

.el-button.is-plain:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%) !important;
  color: white !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4) !important;
}

.el-button.is-text {
  color: white !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
  padding: 12px 24px !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.25) !important;
}

.el-button.is-text:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%) !important;
  color: white !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.35) !important;
}

@media (max-width: 768px) {
  .hero {
    padding: 32px 24px;
    border-radius: 20px;
  }
  
  .hero h2 {
    font-size: 26px;
  }
  
  .hero p {
    font-size: 15px;
  }
  
  .option-card {
    min-height: 240px;
    margin-bottom: 16px;
  }
  
  .card-body h3 {
    font-size: 20px;
  }
  
  .card-body p {
    font-size: 14px;
  }
}
</style>
