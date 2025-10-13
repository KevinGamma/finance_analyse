<template>
  <div class="auth-wrapper">
    <el-card class="auth-card">
      <div class="auth-header">
        <h2>{{ activeTab === 'login' ? '欢迎回来' : '创建新账户' }}</h2>
        <p>{{ activeTab === 'login' ? '登录后继续' : '注册后开始使用分析功能' }}</p>
      </div>
      <el-tabs v-model="activeTab" class="auth-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-position="top">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" @keyup.enter="submitLogin" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                show-password
                placeholder="请输入密码"
                @keyup.enter="submitLogin"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loginLoading" @click="submitLogin">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请设置用户名" @keyup.enter="submitRegister" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                show-password
                placeholder="请设置安全的密码"
                @keyup.enter="submitRegister"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="registerLoading" @click="submitRegister">注册并登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

import { useAuthState } from '../services/auth';
import type { LoginPayload, RegisterPayload } from '../types';
import { extractErrorMessage } from '../utils/errors';

const route = useRoute();
const router = useRouter();

const { login, register } = useAuthState();

const activeTab = ref<'login' | 'register'>('login');

const loginFormRef = ref<FormInstance>();
const registerFormRef = ref<FormInstance>();

const loginForm = reactive<LoginPayload>({ username: '', password: '' });
const registerForm = reactive<RegisterPayload>({ username: '', password: '' });

const loginRules = reactive<FormRules<LoginPayload>>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 64, message: '用户名长度需在 3 到 64 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为 6 个字符', trigger: 'blur' }
  ]
});

const registerRules = reactive<FormRules<RegisterPayload>>({
  username: [
    { required: true, message: '请设置用户名', trigger: 'blur' },
    { min: 3, max: 64, message: '用户名长度需在 3 到 64 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 8, message: '密码长度至少为 8 个字符', trigger: 'blur' }
  ]
});

const loginLoading = ref(false);
const registerLoading = ref(false);

async function submitLogin() {
  if (!loginFormRef.value) {
    return;
  }
  try {
    await loginFormRef.value.validate();
  } catch {
    return;
  }
  loginLoading.value = true;
  try {
    const user = await login({ ...loginForm });
    ElMessage.success(`欢迎回来，${user.username}！`);
    redirectAfterAuth();
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    loginLoading.value = false;
  }
}

async function submitRegister() {
  if (!registerFormRef.value) {
    return;
  }
  try {
    await registerFormRef.value.validate();
  } catch {
    return;
  }
  registerLoading.value = true;
  try {
    const user = await register({ ...registerForm });
    ElMessage.success(`账户已创建，欢迎你，${user.username}！`);
    redirectAfterAuth();
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    registerLoading.value = false;
  }
}

function redirectAfterAuth() {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/';
  router.replace(redirect || '/');
}
</script>

<style scoped>
.auth-wrapper {
  min-height: calc(100vh - 120px);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  animation: fadeIn 0.5s ease-out;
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

.auth-card {
  width: 460px;
  max-width: 100%;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: 
    0 20px 60px rgba(0, 0, 0, 0.2),
    0 0 0 1px rgba(255, 255, 255, 0.6) inset;
  border: none;
  padding: 48px 40px;
  position: relative;
  overflow: hidden;
}

.auth-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.auth-header {
  text-align: center;
  margin-bottom: 32px;
}

.auth-header h2 {
  margin: 0;
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.auth-header p {
  margin: 12px 0 0;
  color: #718096;
  font-size: 15px;
  font-weight: 500;
}

.auth-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.auth-tabs :deep(.el-tabs__nav) {
  width: 100%;
  display: flex;
  justify-content: space-around;
}

.auth-tabs :deep(.el-tabs__item) {
  font-weight: 600;
  font-size: 16px;
  letter-spacing: -0.2px;
  color: #718096;
  padding: 0 32px;
  transition: all 0.3s ease;
}

.auth-tabs :deep(.el-tabs__item:hover) {
  color: #667eea;
}

.auth-tabs :deep(.el-tabs__item.is-active) {
  color: #667eea;
  font-weight: 700;
}

.auth-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  height: 3px;
  border-radius: 3px 3px 0 0;
}

.el-form {
  margin-top: 32px;
}

.el-form-item {
  margin-bottom: 24px;
}

.el-form-item :deep(.el-form-item__label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 14px;
  margin-bottom: 8px;
}

.el-form-item :deep(.el-input__wrapper) {
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 2px solid rgba(102, 126, 234, 0.1);
  transition: all 0.3s ease;
}

.el-form-item :deep(.el-input__wrapper:hover) {
  border-color: rgba(102, 126, 234, 0.3);
}

.el-form-item :deep(.el-input__wrapper.is-focus) {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.el-form-item :deep(.el-input__inner) {
  font-size: 15px;
  color: #2d3748;
}

.el-button {
  width: 100%;
  padding: 14px 24px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: -0.2px;
  margin-top: 8px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
  color: white;
}

.el-button--primary:active {
  transform: translateY(0);
}

@media (max-width: 600px) {
  .auth-card {
    padding: 36px 28px;
    border-radius: 20px;
  }
  
  .auth-header h2 {
    font-size: 28px;
  }
  
  .auth-header p {
    font-size: 14px;
  }
  
  .auth-tabs :deep(.el-tabs__item) {
    padding: 0 20px;
    font-size: 15px;
  }
}
</style>
