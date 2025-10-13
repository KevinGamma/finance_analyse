# 🎨 设计系统快速参考

> 财经分析平台前端设计规范速查表

## 🎯 快速开始

### 使用现有样式类
```vue
<template>
  <!-- 表单卡片 -->
  <el-card class="form-card" shadow="hover">
    <template #header>
      <div class="card-title">标题</div>
    </template>
    <!-- 内容 -->
  </el-card>

  <!-- 结果卡片 -->
  <el-card class="result-card" shadow="hover">
    <!-- 内容 -->
  </el-card>

  <!-- 统计卡片 -->
  <el-card class="stat-card">
    <div class="stat-label">标签</div>
    <div class="stat-value">1,234</div>
    <div class="stat-change positive">+12.5%</div>
  </el-card>
</template>
```

---

## 🎨 颜色系统

### CSS 变量使用
```css
/* 主色调 */
var(--el-color-primary)           /* #667eea */
var(--el-color-primary-light-3)   /* 亮色变体 */
var(--el-color-primary-dark-2)    /* 暗色变体 */

/* 语义色彩 */
var(--el-color-success)    /* #10b981 */
var(--el-color-warning)    /* #f59e0b */
var(--el-color-danger)     /* #ef4444 */
var(--el-color-info)       /* #6b7280 */

/* 文字颜色 */
var(--el-text-color-primary)      /* #2d3748 */
var(--el-text-color-regular)      /* #4a5568 */
var(--el-text-color-secondary)    /* #718096 */
var(--el-text-color-placeholder)  /* #a0aec0 */
```

### 渐变快速使用
```css
/* 主渐变 - 紫蓝 */
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

/* 成功渐变 - 绿色 */
background: linear-gradient(135deg, #10b981 0%, #059669 100%);

/* 警告渐变 - 橙色 */
background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);

/* 危险渐变 - 红色 */
background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
```

### 渐变文字
```css
.gradient-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
```

---

## 📏 间距系统

### 边距/内边距
```css
/* 使用标准间距 */
gap: 8px;    /* 紧凑 */
gap: 12px;   /* 小 */
gap: 16px;   /* 默认 */
gap: 24px;   /* 中等 */
gap: 32px;   /* 大 */
gap: 40px;   /* 特大 */

/* 卡片内边距 */
padding: 20px;   /* 小卡片 */
padding: 24px;   /* 中等卡片 */
padding: 28px;   /* 大卡片 */
```

---

## 🔘 圆角规范

```css
border-radius: 8px;   /* 小元素（标签、徽章） */
border-radius: 12px;  /* 按钮、输入框 */
border-radius: 16px;  /* 小卡片、图标背景 */
border-radius: 20px;  /* 大卡片 */
border-radius: 24px;  /* 对话框、主容器 */
```

---

## 💫 阴影系统

```css
/* 层级 1 - 轻微悬浮 */
box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);

/* 层级 2 - 卡片 */
box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);

/* 层级 3 - 悬停强调 */
box-shadow: 0 20px 60px rgba(102, 126, 234, 0.15);

/* 层级 4 - 对话框 */
box-shadow: 0 24px 80px rgba(0, 0, 0, 0.2);

/* 带内阴影的卡片 */
box-shadow: 
  0 10px 40px rgba(0, 0, 0, 0.1),
  0 0 0 1px rgba(255, 255, 255, 0.5) inset;
```

---

## 🪟 玻璃态效果

### 标准玻璃态卡片
```css
.glass-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 20px;
  box-shadow: 
    0 10px 40px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
  border: none;
}
```

### 带顶部装饰条
```css
.decorated-card {
  /* ...玻璃态样式 */
  position: relative;
  overflow: hidden;
}

.decorated-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}
```

---

## 🎬 动画效果

### 页面淡入
```css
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

.page {
  animation: fadeIn 0.6s ease-out;
}
```

### 悬停提升
```css
.hover-lift {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.hover-lift:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 60px rgba(102, 126, 234, 0.25);
}
```

### 按钮悬停
```css
.button {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}
```

---

## 📱 响应式断点

```css
/* 移动端 */
@media (max-width: 600px) {
  .card { padding: 16px; border-radius: 16px; }
  .title { font-size: 20px; }
}

/* 平板 */
@media (max-width: 900px) {
  .card { padding: 20px; border-radius: 18px; }
  .title { font-size: 22px; }
}

/* 桌面 */
@media (min-width: 901px) {
  .card { padding: 28px; border-radius: 20px; }
  .title { font-size: 24px; }
}
```

---

## 🎯 常用组件样式

### 渐变按钮
```vue
<el-button type="primary">主要按钮</el-button>
<!-- 自动应用渐变背景 -->
```

### 卡片标题
```vue
<template #header>
  <div class="card-title">我是渐变标题</div>
</template>
```

### 统计数值
```vue
<div class="stat-card">
  <div class="stat-label">总收入</div>
  <div class="stat-value">¥1,234,567</div>
  <div class="stat-change positive">+12.5%</div>
</div>
```

### 分析结果展示
```vue
<div class="analysis-result">
  <div class="analysis-result__meta">
    <strong>关键词</strong>
    <span>2025-10-13</span>
  </div>
  <pre>分析内容...</pre>
</div>
```

---

## 🎨 实用工具类

### 文字样式
```css
.text-gradient {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.text-primary { color: var(--el-text-color-primary); }
.text-secondary { color: var(--el-text-color-secondary); }
.text-muted { color: var(--el-text-color-placeholder); }
```

### 布局工具
```css
.flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

.flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.flex-col {
  display: flex;
  flex-direction: column;
}
```

---

## 🔧 自定义滚动条

```css
::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}

::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 10px;
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #5568d3 0%, #653a8b 100%);
}
```

---

## 💡 最佳实践

### ✅ 推荐做法
```css
/* 使用 transform 实现动画（GPU 加速） */
.element:hover {
  transform: translateY(-4px);
}

/* 使用 CSS 变量保持一致性 */
.custom {
  color: var(--el-color-primary);
}

/* 使用标准间距 */
.container {
  gap: 24px;
  padding: 28px;
}
```

### ❌ 避免做法
```css
/* 不要使用 position 实现动画 */
.element:hover {
  top: -4px; /* 性能差 */
}

/* 不要硬编码颜色 */
.custom {
  color: #409eff; /* 难以维护 */
}

/* 不要使用非标准间距 */
.container {
  gap: 17px; /* 不一致 */
  padding: 23px; /* 不规范 */
}
```

---

## 📋 检查清单

创建新页面时检查：

- [ ] 使用玻璃态卡片效果
- [ ] 标题使用渐变文字
- [ ] 添加页面淡入动画
- [ ] 使用标准间距系统
- [ ] 添加悬停效果
- [ ] 使用正确的圆角大小
- [ ] 测试响应式布局
- [ ] 检查颜色对比度
- [ ] 优化移动端体验
- [ ] 确保过渡流畅

---

## 🎨 快速模板

### 标准页面结构
```vue
<template>
  <div class="page-container">
    <!-- Hero 区域 -->
    <el-card class="hero-card">
      <h2 class="page-title">页面标题</h2>
      <p class="page-subtitle">页面描述</p>
    </el-card>

    <!-- 内容区域 -->
    <el-row :gutter="24">
      <el-col :xs="24" :lg="12">
        <el-card class="form-card" shadow="hover">
          <template #header>
            <div class="card-title">表单标题</div>
          </template>
          <!-- 表单内容 -->
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="12">
        <el-card class="result-card" shadow="hover">
          <template #header>
            <div class="card-title">结果标题</div>
          </template>
          <!-- 结果内容 -->
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 32px;
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.hero-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 40px;
}

.page-title {
  margin: 0;
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  margin: 16px 0 0;
  color: #718096;
  font-size: 16px;
  font-weight: 500;
}
</style>
```

---

## 🔍 调试技巧

### 检查玻璃态效果
```css
/* 临时改变背景色查看模糊效果 */
.card {
  background: rgba(255, 0, 0, 0.3) !important;
}
```

### 检查布局
```css
/* 临时添加边框 */
* {
  outline: 1px solid red !important;
}
```

### 检查动画
```css
/* 放慢动画速度 */
* {
  transition-duration: 3s !important;
  animation-duration: 3s !important;
}
```

---

## 📚 相关文档

- [完整优化说明](./DESIGN_IMPROVEMENTS.md)
- [视觉对比文档](./VISUAL_COMPARISON.md)
- [设计指南](./README_DESIGN.md)

---

**快速上手，保持一致！** 🚀
