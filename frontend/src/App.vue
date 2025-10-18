<template>
  <div class="app-shell">
    <el-container>
      <el-header class="app-header">
        <div class="app-header__content">
          <RouterLink class="brand" to="/">财经分析门户</RouterLink>
          <div class="spacer" />
          <template v-if="isAuthenticated">
            <nav class="nav-links">
              <RouterLink class="nav-link" :class="linkClass('home')" to="/">首页</RouterLink>
              <RouterLink class="nav-link" :class="linkClass('stocks')" to="/stocks">股票分析</RouterLink>
              <RouterLink class="nav-link" :class="linkClass('news')" to="/news">新闻分析</RouterLink>
            </nav>
            <el-divider direction="vertical" class="nav-divider" />
            <div class="user-meta">
              <span class="user-name">{{ currentUser?.username }}</span>
              <el-button link type="primary" @click="handle退出登录">退出登录</el-button>
            </div>
          </template>
          <RouterLink v-else class="nav-link" to="/login">登录 / 注册</RouterLink>
        </div>
      </el-header>
      <el-main class="app-main">
        <RouterView />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router';

import { useAuthState } from './services/auth';

const route = useRoute();
const router = useRouter();

const { currentUser, isAuthenticated, logout } = useAuthState();

const linkClass = (name: string) => ({ active: route.name === name });

const handle退出登录 = () => {
  logout();
  router.push({ name: 'login' });
};
</script>

<style scoped>

.app-shell {
  min-height: 100vh;
  background: linear-gradient(135deg, 
    #667eea 0%, 
    #764ba2 25%, 
    #f43f5e 50%, 
    #f97316 75%, 
    #eab308 100%);
  background-size: 400% 400%;
  animation: gradientShift 300s ease infinite;
  position: relative;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

.app-shell::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 50%, rgba(244, 63, 94, 0.2), transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(249, 115, 22, 0.2), transparent 50%),
    radial-gradient(circle at 50% 20%, rgba(102, 126, 234, 0.2), transparent 50%);
  pointer-events: none;
  animation: floatBubbles 180s ease-in-out infinite;
}

@keyframes floatBubbles {
  0%, 100% { 
    background-position: 20% 50%, 80% 80%, 50% 20%;
  }
  50% { 
    background-position: 30% 60%, 70% 70%, 60% 30%;
  }
}

.app-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  color: #2d3748;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.1);
  padding: 0 32px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  position: relative;
  z-index: 100;
}


.app-header__content {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 24px;
  height: 60px;
}

.brand {
  font-size: 22px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-decoration: none;
  letter-spacing: -0.5px;
  transition: all 0.3s ease;
}

.brand:hover {
  transform: scale(1.05);
  filter: brightness(1.1);
}

.spacer {
  flex: 1 1 auto;
}

.nav-links {
  display: flex;
  gap: 8px;
}

.nav-link {
  color: #4a5568;
  text-decoration: none;
  font-weight: 600;
  font-size: 15px;
  letter-spacing: -0.2px;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.nav-link:hover {
  color: #667eea;
  background: rgba(102, 126, 234, 0.08);
  transform: translateY(-1px);
}

.nav-link.active {
  color: #fff;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.nav-divider {
  height: 24px;
  margin: 0 12px;
  border-color: rgba(74, 85, 104, 0.2);
}

.user-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #4a5568;
  padding: 6px 12px;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 10px;
}

.user-name {
  font-weight: 600;
  font-size: 14px;
  color: #2d3748;
}

.app-main {
  padding: 40px 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  position: relative;
  z-index: 1;
}

.el-button.is-link {
  color: white;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.25) 100%);
  font-weight: 600;
  transition: all 0.3s ease;
  padding: 8px 16px;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.el-button.is-link:hover {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.25) 0%, rgba(255, 255, 255, 0.35) 100%);
  color: white;
  border-color: rgba(255, 255, 255, 0.5);
  transform: translateX(2px);
}

@media (max-width: 900px) {
  .app-header {
    padding: 0 16px;
  }
  
  .app-header__content {
    gap: 12px;
  }
  
  .brand {
    font-size: 18px;
  }
  
  .nav-links {
    gap: 4px;
  }
  
  .nav-link {
    font-size: 14px;
    padding: 6px 12px;
  }
  
  .app-main {
    padding: 24px 12px;
  }
  
  .user-meta {
    padding: 4px 8px;
  }
  
  .user-name {
    font-size: 13px;
  }
}

@media (max-width: 600px) {
  .nav-links {
    display: none;
  }
  
  .brand {
    font-size: 16px;
  }
}

</style>

<style>
/* 全局返回按钮配色方案 */
.back-btn,
.back-btn.el-button,
.el-button.back-btn {
  font-weight: 600 !important;
  color: white !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  border: none !important;
  border-radius: 12px !important;
  padding: 8px 20px !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3) !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.back-btn:hover,
.back-btn.el-button:hover,
.el-button.back-btn:hover {
  transform: translateY(-2px) !important;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4) !important;
  background: linear-gradient(135deg, #5568d3 0%, #653a8b 100%) !important;
  color: white !important;
}

.back-btn:active,
.back-btn.el-button:active,
.el-button.back-btn:active {
  transform: translateY(0) !important;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3) !important;
}

.back-btn:focus,
.back-btn.el-button:focus,
.el-button.back-btn:focus {
  color: white !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
}

/* text 类型的返回按钮 */
.back-btn.is-text,
.el-button.back-btn.is-text {
  background: transparent !important;
  color: #667eea !important;
  box-shadow: none !important;
  padding: 8px 12px !important;
  font-weight: 600 !important;
}

.back-btn.is-text:hover,
.el-button.back-btn.is-text:hover {
  color: #764ba2 !important;
  background: rgba(102, 126, 234, 0.08) !important;
  transform: translateX(-2px) !important;
  box-shadow: none !important;
}

.back-btn.is-text:active,
.el-button.back-btn.is-text:active {
  transform: translateX(0) !important;
}
</style>
