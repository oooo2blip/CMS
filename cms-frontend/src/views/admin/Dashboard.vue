<template>
  <div class="dashboard-container">
    <div class="stat-cards">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon articles">
            <el-icon size="32"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalArticles || 0 }}</div>
            <div class="stat-label">文章总数</div>
          </div>
        </div>
        <div class="stat-footer">
          <span>已发布: {{ statistics.publishedArticles || 0 }}</span>
          <span>草稿: {{ statistics.draftArticles || 0 }}</span>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon comments">
            <el-icon size="32"><ChatDotRound /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalComments || 0 }}</div>
            <div class="stat-label">评论总数</div>
          </div>
        </div>
        <div class="stat-footer">
          <span>已审核: {{ statistics.approvedComments || 0 }}</span>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon users">
            <el-icon size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalUsers || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon views">
            <el-icon size="32"><View /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalViews || 0 }}</div>
            <div class="stat-label">总阅读量</div>
          </div>
        </div>
        <div class="stat-footer">
          <span>今日: {{ statistics.todayViews || 0 }}</span>
        </div>
      </el-card>
    </div>

    <div class="charts-row">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>阅读量趋势（近7天）</span>
            <el-select v-model="viewTrendDays" @change="fetchViewTrend" size="small" style="width: 100px">
              <el-option :value="7" label="近7天" />
              <el-option :value="14" label="近14天" />
              <el-option :value="30" label="近30天" />
            </el-select>
          </div>
        </template>
        <div class="chart-wrapper">
          <v-chart class="chart" :option="viewTrendOption" autoresize />
        </div>
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <span>分类文章统计</span>
        </template>
        <div class="chart-wrapper">
          <v-chart class="chart" :option="categoryChartOption" autoresize />
        </div>
      </el-card>
    </div>

    <div class="bottom-row">
      <el-card shadow="hover" class="latest-articles">
        <template #header>
          <div class="card-header">
            <span>最新文章</span>
            <el-button type="primary" text @click="goToArticles">查看全部</el-button>
          </div>
        </template>
        <el-table :data="latestArticles" style="width: 100%">
          <el-table-column prop="title" label="标题" min-width="200">
            <template #default="scope">
              <router-link :to="`/article/${scope.row.id}`" class="article-link">
                {{ scope.row.title }}
              </router-link>
            </template>
          </el-table-column>
          <el-table-column prop="category.name" label="分类" width="120">
            <template #default="scope">
              <el-tag v-if="scope.row.category" size="small" effect="plain">
                {{ scope.row.category.name }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="阅读量" width="100" />
          <el-table-column prop="createdAt" label="发布时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOverview, getCategoryStatistics, getViewTrend } from '@/api/statistics'
import { getRecentArticles } from '@/api/article'
import dayjs from 'dayjs'

const router = useRouter()

const statistics = reactive({
  totalArticles: 0,
  publishedArticles: 0,
  draftArticles: 0,
  totalComments: 0,
  approvedComments: 0,
  totalUsers: 0,
  totalViews: 0,
  todayViews: 0
})

const categoryStatistics = ref([])
const latestArticles = ref([])
const viewTrendDays = ref(7)
const viewTrendData = ref([])

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')
const goToArticles = () => router.push('/admin/articles')

const viewTrendOption = computed(() => {
  const dates = viewTrendData.value.map(item => item.date)
  const views = viewTrendData.value.map(item => item.viewCount || 0)

  return {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '阅读量',
        type: 'line',
        smooth: true,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.5)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        lineStyle: {
          color: '#667eea',
          width: 2
        },
        itemStyle: {
          color: '#667eea'
        },
        data: views
      }
    ]
  }
})

const categoryChartOption = computed(() => {
  const data = categoryStatistics.value.map(item => ({
    name: item.categoryName,
    value: item.articleCount
  }))

  const colors = [
    '#667eea', '#42b883', '#e96900', '#409eff', '#f56c6c',
    '#909399', '#67c23a', '#e6a23c', '#909399'
  ]

  return {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        name: '分类文章数',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: data,
        color: colors
      }
    ]
  }
})

const fetchStatistics = async () => {
  try {
    const res = await getOverview()
    Object.assign(statistics, res.data)
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchCategoryStatistics = async () => {
  try {
    const res = await getCategoryStatistics()
    categoryStatistics.value = res.data || []
  } catch (error) {
    console.error('获取分类统计失败:', error)
  }
}

const fetchViewTrend = async () => {
  try {
    const res = await getViewTrend(viewTrendDays.value)
    viewTrendData.value = res.data || []
  } catch (error) {
    console.error('获取阅读趋势失败:', error)
  }
}

const fetchLatestArticles = async () => {
  try {
    const res = await getRecentArticles(5)
    latestArticles.value = res.data || []
  } catch (error) {
    console.error('获取最新文章失败:', error)
  }
}

onMounted(() => {
  fetchStatistics()
  fetchCategoryStatistics()
  fetchViewTrend()
  fetchLatestArticles()
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.stat-card {
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 16px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-icon.articles { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-icon.comments { background: linear-gradient(135deg, #42b883 0%, #35495e 100%); }
.stat-icon.users { background: linear-gradient(135deg, #e96900 0%, #ff8a00 100%); }
.stat-icon.views { background: linear-gradient(135deg, #409eff 0%, #67c23a 100%); }

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-footer {
  display: flex;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.chart-card {
  min-height: 350px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-wrapper {
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

.bottom-row {
  display: flex;
  flex-direction: column;
}

.latest-articles {
  flex: 1;
}

.article-link {
  color: #409eff;
  text-decoration: none;
}

.article-link:hover {
  text-decoration: underline;
}

@media (max-width: 1400px) {
  .stat-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .stat-cards {
    grid-template-columns: 1fr;
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
