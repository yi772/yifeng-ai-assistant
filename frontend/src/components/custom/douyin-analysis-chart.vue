<template>
  <div class="douyin-analysis-chart">
    <div class="chart-container">
      <h3>内容类别分布</h3>
      <div ref="categoryChart" class="chart"></div>
    </div>
    <div class="chart-container">
      <h3>热门标签分布</h3>
      <div ref="tagChart" class="chart"></div>
    </div>
    <div class="chart-container">
      <h3>视频指标对比</h3>
      <div ref="metricsChart" class="chart"></div>
    </div>
    <div class="chart-container">
      <h3>点赞数最高的视频</h3>
      <div class="top-videos">
        <div 
          v-for="(video, index) in topVideos" 
          :key="video.id"
          class="video-item"
        >
          <div class="video-rank">{{ index + 1 }}</div>
          <div class="video-info">
            <h4>{{ video.title }}</h4>
            <div class="video-metrics">
              <span>点赞: {{ video.likeCount.toLocaleString() }}</span>
              <span>播放: {{ video.playCount.toLocaleString() }}</span>
              <span>评论: {{ video.commentCount.toLocaleString() }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div class="suggestions">
      <h3>内容创作建议</h3>
      <ul>
        <li v-for="(suggestion, index) in suggestions" :key="index">
          {{ suggestion }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted } from 'vue';
import * as echarts from 'echarts';
import type { DouyinAnalysisResult } from '@/services/skills/douyin-analyzer';

const props = defineProps<{
  analysisResult: DouyinAnalysisResult;
}>();

const categoryChart = ref<HTMLElement | null>(null);
const tagChart = ref<HTMLElement | null>(null);
const metricsChart = ref<HTMLElement | null>(null);

const categoryChartInstance = ref<echarts.ECharts | null>(null);
const tagChartInstance = ref<echarts.ECharts | null>(null);
const metricsChartInstance = ref<echarts.ECharts | null>(null);

const topVideos = ref(props.analysisResult.topVideos);
const suggestions = ref(props.analysisResult.suggestions);

// 初始化图表
const initCharts = () => {
  // 内容类别分布图表
  if (categoryChart.value) {
    categoryChartInstance.value = echarts.init(categoryChart.value);
    updateCategoryChart();
  }
  
  // 热门标签分布图表
  if (tagChart.value) {
    tagChartInstance.value = echarts.init(tagChart.value);
    updateTagChart();
  }
  
  // 视频指标对比图表
  if (metricsChart.value) {
    metricsChartInstance.value = echarts.init(metricsChart.value);
    updateMetricsChart();
  }
};

// 更新内容类别分布图表
const updateCategoryChart = () => {
  if (!categoryChartInstance.value) return;
  
  const categories = props.analysisResult.contentAnalysis.categories;
  const data = Object.entries(categories).map(([name, value]) => ({
    name,
    value
  }));
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: Object.keys(categories)
    },
    series: [
      {
        name: '内容类别',
        type: 'pie',
        radius: '50%',
        data: data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  };
  
  categoryChartInstance.value.setOption(option);
};

// 更新热门标签分布图表
const updateTagChart = () => {
  if (!tagChartInstance.value) return;
  
  const tags = props.analysisResult.contentAnalysis.tags;
  const sortedTags = Object.entries(tags)
    .sort((a, b) => b[1] - a[1])
    .slice(0, 10);
  
  const data = sortedTags.map(([name, value]) => ({
    name,
    value
  }));
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: sortedTags.map(([name]) => name),
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '出现次数',
        type: 'bar',
        data: sortedTags.map(([, value]) => value),
        itemStyle: {
          color: '#5470c6'
        }
      }
    ]
  };
  
  tagChartInstance.value.setOption(option);
};

// 更新视频指标对比图表
const updateMetricsChart = () => {
  if (!metricsChartInstance.value) return;
  
  const metrics = props.analysisResult.contentAnalysis.averageMetrics;
  const data = [
    {
      name: '播放量',
      value: metrics.playCount
    },
    {
      name: '点赞数',
      value: metrics.likeCount
    },
    {
      name: '评论数',
      value: metrics.commentCount
    },
    {
      name: '分享数',
      value: metrics.shareCount
    }
  ];
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.map(item => item.name)
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '平均数值',
        type: 'bar',
        data: data.map(item => item.value),
        itemStyle: {
          color: function(params: any) {
            const colors = ['#91cc75', '#fac858', '#ee6666', '#73c0de'];
            return colors[params.dataIndex];
          }
        }
      }
    ]
  };
  
  metricsChartInstance.value.setOption(option);
};

// 响应窗口大小变化
const handleResize = () => {
  categoryChartInstance.value?.resize();
  tagChartInstance.value?.resize();
  metricsChartInstance.value?.resize();
};

// 监听分析结果变化
watch(() => props.analysisResult, () => {
  topVideos.value = props.analysisResult.topVideos;
  suggestions.value = props.analysisResult.suggestions;
  updateCategoryChart();
  updateTagChart();
  updateMetricsChart();
}, { deep: true });

onMounted(() => {
  initCharts();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
  categoryChartInstance.value?.dispose();
  tagChartInstance.value?.dispose();
  metricsChartInstance.value?.dispose();
});
</script>

<style scoped>
.douyin-analysis-chart {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.chart-container {
  margin-bottom: 30px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.chart-container h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 16px;
  color: #303133;
  font-weight: 600;
}

.chart {
  width: 100%;
  height: 400px;
}

.top-videos {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.video-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.video-item:hover {
  background: #f0f0f0;
  transform: translateY(-2px);
}

.video-rank {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: white;
  border-radius: 50%;
  font-weight: bold;
  margin-right: 15px;
}

.video-info {
  flex: 1;
}

.video-info h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #303133;
}

.video-metrics {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #606266;
}

.suggestions {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.suggestions h3 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
  font-weight: 600;
}

.suggestions ul {
  margin: 0;
  padding-left: 20px;
}

.suggestions li {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .chart {
    height: 300px;
  }
  
  .video-metrics {
    flex-direction: column;
    gap: 5px;
  }
}
</style>
