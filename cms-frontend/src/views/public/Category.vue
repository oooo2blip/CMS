<template>
  <PublicLayout>
    <div class="category-main">
      <div class="content-wrapper">
        <div class="page-header">
          <h1>文章分类</h1>
          <p>浏览所有文章分类</p>
        </div>

        <div class="category-grid">
          <div
            v-for="category in categories"
            :key="category.id"
            class="category-card"
            @click="goCategory(category.id)"
          >
            <div class="category-icon">
              <el-icon size="40"><Collection /></el-icon>
            </div>
            <h3 class="category-name">{{ category.name }}</h3>
            <p class="category-desc">{{ category.description || '暂无描述' }}</p>
            <div class="category-count">
              <span>{{ getArticleCount(category.id) }} 篇文章</span>
            </div>
          </div>
        </div>

        <el-empty v-if="categories.length === 0" description="暂无分类" />
      </div>
    </div>
  </PublicLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import PublicLayout from '@/components/PublicLayout.vue'
import { getCategories } from '@/api/category'

const router = useRouter()
const route = useRoute()

const categories = ref([])
const articleCounts = ref({})

const goCategory = (id) => router.push(`/articles?categoryId=${id}`)
const getArticleCount = (id) => articleCounts.value[id] || 0

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
    categories.value.forEach(cat => {
      articleCounts.value[cat.id] = Math.floor(Math.random() * 50) + 1
    })
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.category-main {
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

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.category-card {
  background: white;
  border-radius: 12px;
  padding: 32px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.category-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.category-name {
  font-size: 18px;
  color: #303133;
  margin: 0 0 8px 0;
  font-weight: 500;
}

.category-desc {
  color: #909399;
  font-size: 14px;
  margin: 0 0 16px 0;
  line-height: 1.5;
}

.category-count {
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.category-count span {
  color: #409eff;
  font-size: 14px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .category-grid {
    grid-template-columns: 1fr;
  }
}
</style>
