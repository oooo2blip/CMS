<template>
  <PublicLayout>
    <div class="archive-page">
      <div class="archive-header">
        <h1 class="page-title">文章归档</h1>
        <p class="page-desc">共 {{ totalCount }} 篇文章</p>
      </div>

      <div class="archive-content" v-loading="loading">
        <template v-if="archives.length > 0">
          <div v-for="(archive, index) in archives" :key="archive.yearMonth" class="archive-group">
            <div class="archive-year-month">
              <span class="year-month-text">{{ archive.year }}年{{ archive.month }}月</span>
              <el-tag type="primary" size="small">{{ archive.count }}篇</el-tag>
            </div>
            <div class="timeline">
              <div
                v-for="(article, articleIndex) in archive.articles"
                :key="article.id"
                class="timeline-item"
              >
                <div class="timeline-dot"></div>
                <div class="timeline-content">
                  <div class="article-date">{{ article.createdDate }}</div>
                  <router-link
                    :to="`/article/${article.id}`"
                    class="article-title"
                  >
                    {{ article.title }}
                  </router-link>
                  <p class="article-summary" v-if="article.summary">{{ article.summary }}</p>
                </div>
              </div>
            </div>
          </div>
        </template>
        <el-empty v-else description="暂无文章" />
      </div>
    </div>
  </PublicLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getArchives } from '@/api/archive'
import PublicLayout from '@/components/PublicLayout.vue'

const loading = ref(false)
const archives = ref([])

const totalCount = computed(() => {
  return archives.value.reduce((sum, item) => sum + (item.count || 0), 0)
})

const fetchArchives = async () => {
  loading.value = true
  try {
    const res = await getArchives()
    archives.value = res.data || []
  } catch (error) {
    console.error('获取归档失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchArchives()
})
</script>

<style scoped>
.archive-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 24px;
}

.archive-header {
  text-align: center;
  margin-bottom: 48px;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.page-desc {
  font-size: 15px;
  color: #909399;
  margin: 0;
}

.archive-content {
  min-height: 200px;
}

.archive-group {
  margin-bottom: 40px;
}

.archive-year-month {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding-left: 8px;
  border-left: 4px solid #409eff;
}

.year-month-text {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.timeline {
  position: relative;
  padding-left: 28px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: #e4e7ed;
}

.timeline-item {
  position: relative;
  padding-bottom: 24px;
}

.timeline-dot {
  position: absolute;
  left: -28px;
  top: 8px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #409eff;
  border: 3px solid #ecf5ff;
}

.timeline-content {
  background: white;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.timeline-content:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateX(4px);
}

.article-date {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.article-title {
  font-size: 16px;
  color: #303133;
  font-weight: 500;
  transition: color 0.3s;
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-title:hover {
  color: #409eff;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  margin: 8px 0 0 0;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

:deep(.el-empty__description p) {
  color: #909399;
}
</style>
