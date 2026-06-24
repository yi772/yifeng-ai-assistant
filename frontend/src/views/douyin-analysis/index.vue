<template>
  <div class="douyin-analysis-page">
    <div class="page-header">
      <h1>抖音博主分析工具</h1>
      <p>查找特定内容领域的优质博主，分析他们的视频内容和表现</p>
    </div>

    <div class="search-section">
      <n-form :model="searchForm" label-width="80px">
        <n-form-item label="内容类别">
          <n-select
            v-model:value="searchForm.category"
            :options="categoryOptions"
            placeholder="请选择内容类别"
            style="width: 200px"
          />
        </n-form-item>
        <n-form-item label="最小粉丝数">
          <n-input-number
            v-model:value="searchForm.minFollowers"
            :min="1000"
            :step="1000"
            style="width: 200px"
          />
        </n-form-item>
        <n-form-item>
          <n-button type="primary" @click="analyze" :loading="loading">
            {{ loading ? '分析中...' : '开始分析' }}
          </n-button>
        </n-form-item>
      </n-form>
    </div>

    <div v-if="analysisResult" class="result-section">
      <div class="result-header">
        <h2>分析结果</h2>
        <p>已找到 {{ analysisResult.creators.length }} 位符合条件的博主</p>
      </div>

      <div class="creators-list">
        <h3>符合条件的博主</h3>
        <div class="creators-grid">
          <div
            v-for="creator in analysisResult.creators"
            :key="creator.id"
            class="creator-card"
          >
            <div class="creator-avatar">
              <img :src="creator.avatar" :alt="creator.name" />
            </div>
            <div class="creator-info">
              <h4>{{ creator.name }}</h4>
              <p class="creator-desc">{{ creator.description }}</p>
              <div class="creator-metrics">
                <span>粉丝: {{ creator.followerCount.toLocaleString() }}</span>
                <span>视频: {{ creator.videoCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <douyin-analysis-chart :analysis-result="analysisResult" />
    </div>

    <div v-else-if="!loading" class="empty-state">
      <div class="empty-content">
        <n-icon size="48" color="#c0c4cc">
          <search />
        </n-icon>
        <p>请选择内容类别并点击开始分析</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { NForm, NFormItem, NSelect, NInputNumber, NButton, NIcon } from 'naive-ui';
import { Search } from '@vicons/ionicons5';
import { douyinAnalyzer } from '@/services/skills/douyin-analyzer';
import type { DouyinAnalysisResult } from '@/services/skills/douyin-analyzer';
import DouyinAnalysisChart from '@/components/custom/douyin-analysis-chart.vue';

const searchForm = ref({
  category: '美食',
  minFollowers: 10000
});

const categoryOptions = [
  { label: '美食', value: '美食' },
  { label: '旅行', value: '旅行' },
  { label: '健身', value: '健身' },
  { label: '美妆', value: '美妆' },
  { label: '科技', value: '科技' }
];

const loading = ref(false);
const analysisResult = ref<DouyinAnalysisResult | null>(null);

const analyze = async () => {
  try {
    loading.value = true;
    const result = await douyinAnalyzer.analyze(searchForm.value.category);
    analysisResult.value = result;
  } catch (error) {
    console.error('分析失败:', error);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.douyin-analysis-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  font-size: 16px;
  color: #606266;
}

.search-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.result-section {
  margin-top: 30px;
}

.result-header {
  margin-bottom: 30px;
}

.result-header h2 {
  font-size: 20px;
  color: #303133;
  margin-bottom: 10px;
}

.result-header p {
  font-size: 14px;
  color: #606266;
}

.creators-list {
  margin-bottom: 40px;
}

.creators-list h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 20px;
}

.creators-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.creator-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  padding: 20px;
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
}

.creator-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.creator-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 15px;
  flex-shrink: 0;
}

.creator-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.creator-info {
  flex: 1;
}

.creator-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
}

.creator-desc {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.creator-metrics {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #909399;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.empty-content {
  text-align: center;
  color: #909399;
}

.empty-content p {
  margin-top: 10px;
  font-size: 14px;
}

@media (max-width: 768px) {
  .creators-grid {
    grid-template-columns: 1fr;
  }

  .search-section {
    padding: 15px;
  }

  .page-header h1 {
    font-size: 24px;
  }
}
</style>
