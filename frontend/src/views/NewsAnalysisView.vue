<template>
  <div class="news-page">
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="form-card" shadow="hover">
          <template #header>
            <div class="card-title">新闻分析</div>
          </template>
          <el-form
            ref="newsFormRef"
            :model="newsForm"
            :rules="newsRules"
            label-position="top"
            class="analysis-form"
          >
            <el-form-item label="关键词" prop="keyword">
              <el-input
                v-model="newsForm.keyword"
                maxlength="60"
                placeholder="示例：人工智能"
                @keyup.enter="submitNewsForm"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="newsLoading" @click="submitNewsForm">生成分析</el-button>
            </el-form-item>
          </el-form>
          <el-divider />
          <section>
            <h3 class="section-title">最新分析结果</h3>
            <el-empty v-if="!newsAnalysisResult" description="提交关键词后将显示分析报告" />
            <div v-else class="analysis-result">
              <p class="analysis-result__meta">
                <strong>{{ newsAnalysisResult.keyword }}</strong>
                <span>{{ formatDate(newsAnalysisResult.requestedAt) }}</span>
              </p>
              <el-scrollbar class="analysis-result__scroll">
                <pre>{{ toReadableText(newsAnalysisResult.analysis) }}</pre>
              </el-scrollbar>
            </div>
          </section>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="history-card" shadow="hover">
          <template #header>
            <div class="card-title">历史新闻分析</div>
          </template>
          <el-table
            v-if="newsHistory.length"
            :data="newsHistory"
            :loading="newsHistoryLoading"
            border
            height="520"
          >
            <el-table-column prop="keyword" label="关键词" width="200" />
            <el-table-column label="请求时间" width="200">
              <template #default="scope">
                {{ formatDate(scope.row.requestedAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="180" align="center">
              <template #default="scope">
                <el-button type="primary" link @click="openNewsDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无历史记录" />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="newsDetailDialogVisible" width="60%" :show-close="false" @close="handleNewsDetailClose">
      <template #header>
        <div class="dialog-header">
          <span>新闻详情：{{ selectedNewsHistory?.keyword }}</span>
          <el-button text type="primary" @click="handleNewsDetailClose">关闭</el-button>
        </div>
      </template>
      <div class="dialog-body" v-if="selectedNewsHistory">
        <p class="dialog-meta">{{ formatDate(selectedNewsHistory.requestedAt) }}</p>
        <pre>{{ toReadableText(selectedNewsHistory.analysis) }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

import { analyzeNews, fetchNewsHistory } from '../api/newsAnalysis';
import type { NewsAnalysisRequest, NewsAnalysisResponse } from '../types';
import { formatDate, toReadableText } from '../utils/display';
import { extractErrorMessage } from '../utils/errors';

const newsFormRef = ref<FormInstance>();
const newsForm = reactive<NewsAnalysisRequest>({ keyword: '' });
const newsLoading = ref(false);
const newsHistoryLoading = ref(false);
const newsAnalysisResult = ref<NewsAnalysisResponse | null>(null);
const newsHistory = ref<NewsAnalysisResponse[]>([]);
const newsDetailDialogVisible = ref(false);
const selectedNewsHistory = ref<NewsAnalysisResponse | null>(null);

const newsRules = reactive<FormRules<NewsAnalysisRequest>>({
  keyword: [{ required: true, message: '请输入关键词', trigger: 'blur' }]
});

async function submitNewsForm() {
  if (!newsFormRef.value) {
    return;
  }
  try {
    await newsFormRef.value.validate();
  } catch {
    return;
  }
  newsLoading.value = true;
  try {
    const payload = { keyword: newsForm.keyword.trim() };
    const response = await analyzeNews(payload);
    newsAnalysisResult.value = response;
    newsForm.keyword = '';
    ElNotification.success({
      title: '分析完成',
      message: '“' + response.keyword + '”的新闻分析已生成',
      duration: 6000
    });
    await refreshNewsHistory();
  } catch (error) {
    ElMessage.error(extractErrorMessage(error));
  } finally {
    newsLoading.value = false;
  }
}

function openNewsDetail(record: NewsAnalysisResponse) {
  selectedNewsHistory.value = record;
  newsDetailDialogVisible.value = true;
}

function handleNewsDetailClose() {
  newsDetailDialogVisible.value = false;
  selectedNewsHistory.value = null;
}

async function refreshNewsHistory() {
  newsHistoryLoading.value = true;
  try {
    newsHistory.value = await fetchNewsHistory();
  } catch (error) {
    ElMessage.warning(extractErrorMessage(error));
  } finally {
    newsHistoryLoading.value = false;
  }
}

onMounted(async () => {
  await refreshNewsHistory();
});
</script>

<style scoped>
.news-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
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

.form-card,
.history-card {
  height: 100%;
  border-radius: 20px;
  box-shadow: 
    0 10px 40px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.form-card:hover,
.history-card:hover {
  box-shadow: 
    0 20px 60px rgba(102, 126, 234, 0.15),
    0 0 0 1px rgba(255, 255, 255, 0.8) inset;
  transform: translateY(-4px);
}

.card-title {
  font-weight: 700;
  font-size: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.3px;
}

.analysis-form {
  margin-bottom: 20px;
}

.section-title {
  margin: 0 0 16px;
  font-size: 18px;
  font-weight: 700;
  color: #2d3748;
  letter-spacing: -0.3px;
  position: relative;
  padding-left: 16px;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.analysis-result {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.03) 100%);
  border-radius: 16px;
  padding: 20px 18px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 12px;
  border: 2px solid rgba(102, 126, 234, 0.1);
  transition: all 0.3s ease;
}

.analysis-result:hover {
  border-color: rgba(102, 126, 234, 0.3);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.12);
}

.analysis-result__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.15);
}

.analysis-result__meta strong {
  color: #667eea;
  font-weight: 700;
  font-size: 16px;
}

.analysis-result__meta span {
  color: #718096;
  font-weight: 500;
  font-size: 13px;
}

.analysis-result__scroll {
  max-height: 280px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid rgba(102, 126, 234, 0.1);
}

.analysis-result pre,
.dialog-body pre {
  margin: 0;
  font-family: 'Inter', 'Fira Code', 'SF Mono', Consolas, monospace;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 14px;
  line-height: 1.8;
  color: #2d3748;
  font-weight: 500;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
  font-size: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.dialog-meta {
  margin-bottom: 20px;
  padding: 12px 16px;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 12px;
  color: #718096;
  font-weight: 500;
  font-size: 14px;
  border-left: 4px solid #667eea;
}

.dialog-body {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.02) 0%, rgba(118, 75, 162, 0.02) 100%);
  border-radius: 16px;
  padding: 24px;
  border: 2px solid rgba(102, 126, 234, 0.1);
  max-height: 500px;
  overflow-y: auto;
}

/* 自定义滚动条 */
.analysis-result__scroll :deep(.el-scrollbar__wrap) {
  overflow-x: hidden;
}

.dialog-body::-webkit-scrollbar {
  width: 8px;
}

.dialog-body::-webkit-scrollbar-track {
  background: rgba(102, 126, 234, 0.05);
  border-radius: 4px;
}

.dialog-body::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
}

.dialog-body::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #5568d3 0%, #653a8b 100%);
}

@media (max-width: 900px) {
  .news-page {
    gap: 16px;
  }
  
  .card-title {
    font-size: 18px;
  }
  
  .section-title {
    font-size: 16px;
  }
  
  .analysis-result {
    padding: 16px 14px;
  }
  
  .analysis-result__meta {
    font-size: 14px;
  }
  
  .analysis-result__meta strong {
    font-size: 15px;
  }
  
  .dialog-body {
    padding: 16px;
  }
}
</style>
