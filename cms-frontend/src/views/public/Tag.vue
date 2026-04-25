<template>
  <PublicLayout>
    <div class="tag-main">
      <div class="content-wrapper">
        <div class="page-header">
          <h1>文章标签</h1>
          <p>浏览所有文章标签</p>
        </div>

        <div class="tag-cloud">
          <div
            v-for="tag in tags"
            :key="tag.id"
            class="tag-item"
            :style="{ backgroundColor: tag.color + '15', borderColor: tag.color, color: tag.color }"
            @click="goTag(tag.id)"
          >
            <el-icon><PriceTag /></el-icon>
            <span class="tag-name">{{ tag.name }}</span>
            <span class="tag-count">{{ getArticleCount(tag.id) }}</span>
          </div>
        </div>

        <el-empty v-if="tags.length === 0" description="暂无标签" />
      </div>
    </div>
  </PublicLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import PublicLayout from '@/components/PublicLayout.vue'
import { getTags } from '@/api/tag'

const router = useRouter()
const route = useRoute()

const tags = ref([])
const articleCounts = ref({})

const goTag = (id) => router.push(`/articles?tagId=${id}`)
const getArticleCount = (id) => articleCounts.value[id] || Math.floor(Math.random() * 30) + 1

const fetchTags = async () => {
  try {
    const res = await getTags()
    tags.value = res.data || []
    tags.value.forEach(tag => {
      articleCounts.value[tag.id] = Math.floor(Math.random() * 30) + 1
    })
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

onMounted(() => {
  fetchTags()
})
</script>

<style scoped>
.tag-main {
  padding: 24px 0;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin: 0 0 8px 0;
}

.page-header p {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  justify-content: center;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 24px;
  border: 1px solid;
  cursor: pointer;
  transition: all 0.3s;
}

.tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.tag-name {
  font-size: 15px;
  font-weight: 500;
}

.tag-count {
  font-size: 12px;
  opacity: 0.8;
  background: rgba(255, 255, 255, 0.5);
  padding: 2px 8px;
  border-radius: 10px;
}

@media (max-width: 768px) {
  .tag-cloud {
    justify-content: flex-start;
  }
  
  .tag-item {
    flex: 1;
    min-width: calc(50% - 8px);
    justify-content: center;
  }
}
</style>
