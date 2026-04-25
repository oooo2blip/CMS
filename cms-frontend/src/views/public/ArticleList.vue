<template>
  <PublicLayout>
    <div class="article-list-main">
      <div class="content-wrapper">
        <div class="page-header">
          <h1>文章列表</h1>
          <div class="filter-bar">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索文章..."
              style="width: 200px"
              clearable
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select v-model="filterCategoryId" placeholder="选择分类" clearable style="width: 150px" @change="handleFilter">
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
            <el-select v-model="filterTagId" placeholder="选择标签" clearable style="width: 150px" @change="handleFilter">
              <el-option
                v-for="tag in tags"
                :key="tag.id"
                :label="tag.name"
                :value="tag.id"
              />
            </el-select>
          </div>
        </div>

        <div class="article-list-section">
          <el-skeleton :loading="loading" animated>
            <template #default>
              <div v-if="articles.length > 0" class="articles">
                <div
                  v-for="article in articles"
                  :key="article.id"
                  class="article-card"
                  @click="goArticle(article.id)"
                >
                  <h3 class="article-title">{{ article.title }}</h3>
                  <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
                  <div class="article-meta">
                    <span>{{ article.author?.nickname || article.author?.username }}</span>
                    <span>{{ formatDate(article.createdAt) }}</span>
                    <span><el-icon><View /></el-icon> {{ article.viewCount }}</span>
                    <span><el-icon><ChatDotRound /></el-icon> {{ article.commentCount }}</span>
                    <span @click.stop="toggleLike(article)" class="like-btn" :class="{ liked: article.isLiked }">
                      <el-icon><Heart /></el-icon> {{ article.likeCount }}
                    </span>
                    <el-tag v-if="article.category" size="small" effect="plain">
                      {{ article.category.name }}
                    </el-tag>
                    <el-tag
                      v-for="tag in article.tags"
                      :key="tag.id"
                      size="small"
                      effect="plain"
                      :style="{ borderColor: tag.color, color: tag.color }"
                    >
                      {{ tag.name }}
                    </el-tag>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无文章" />
            </template>
          </el-skeleton>
        </div>

        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchArticles"
            @current-change="fetchArticles"
          />
        </div>
      </div>
    </div>
  </PublicLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import PublicLayout from '@/components/PublicLayout.vue'
import { getArticles } from '@/api/article'
import { getCategories } from '@/api/category'
import { getTags } from '@/api/tag'
import { toggleLike as toggleLikeApi, getLikeStatusBatch } from '@/api/like'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const articles = ref([])
const categories = ref([])
const tags = ref([])
const searchKeyword = ref('')
const filterCategoryId = ref(null)
const filterTagId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')

const fetchArticles = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterCategoryId.value) params.categoryId = filterCategoryId.value
    if (filterTagId.value) params.tagId = filterTagId.value
    
    const res = await getArticles(params)
    articles.value = res.data.records || []
    total.value = res.data.total || 0
    
    await prefillLikeStatus()
  } catch (error) {
    console.error('获取文章列表失败:', error)
  } finally {
    loading.value = false
  }
}

const prefillLikeStatus = async () => {
  if (!userStore.isLoggedIn || articles.value.length === 0) {
    articles.value.forEach(article => {
      article.isLiked = false
    })
    return
  }

  const articleIds = articles.value.map(a => a.id)
  try {
    const res = await getLikeStatusBatch(articleIds)
    const likeStatusMap = res.data || {}
    
    articles.value.forEach(article => {
      article.isLiked = !!likeStatusMap[article.id]
    })
  } catch (error) {
    console.error('批量查询点赞状态失败:', error)
    articles.value.forEach(article => {
      article.isLiked = false
    })
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchTags = async () => {
  try {
    const res = await getTags()
    tags.value = res.data || []
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

const goArticle = (id) => router.push(`/article/${id}`)

const handleSearch = () => {
  currentPage.value = 1
  fetchArticles()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchArticles()
}

const toggleLike = async (article) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await toggleLikeApi(article.id)
    article.isLiked = res.data.liked
    article.likeCount = res.data.likeCount
    ElMessage.success(res.data.liked ? '点赞成功' : '取消点赞')
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

onMounted(() => {
  const { categoryId, tagId } = route.query
  if (categoryId) filterCategoryId.value = Number(categoryId)
  if (tagId) filterTagId.value = Number(tagId)
  
  fetchArticles()
  fetchCategories()
  fetchTags()
})
</script>

<style scoped>
.article-list-main {
  padding: 24px 0;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.page-header {
  background: white;
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.page-header h1 {
  margin: 0 0 16px 0;
  font-size: 24px;
  color: #303133;
}

.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.article-list-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
}

.articles {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.article-card {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.article-title {
  font-size: 18px;
  color: #303133;
  margin: 0 0 12px 0;
  font-weight: 500;
}

.article-card:hover .article-title {
  color: #409eff;
}

.article-summary {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 12px 0;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  color: #909399;
  font-size: 13px;
}

.article-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.like-btn {
  cursor: pointer;
  transition: color 0.3s;
}

.like-btn:hover {
  color: #f56c6c;
}

.like-btn.liked {
  color: #f56c6c;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
  }

  .filter-bar .el-input,
  .filter-bar .el-select {
    width: 100% !important;
  }

  .article-meta {
    gap: 10px;
  }
}
</style>
