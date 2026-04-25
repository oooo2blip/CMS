<template>
  <div class="article-list-container">
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="goHome">
          <el-icon size="32"><Document /></el-icon>
          <span class="logo-text">CMS博客</span>
        </div>
        <nav class="nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActiveRoute(item.path) }"
          >
            {{ item.name }}
          </router-link>
        </nav>
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <span class="user-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-button type="primary" size="small" @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <router-link to="/login">登录</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main-content">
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

        <div class="article-list">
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
                    <span>阅读: {{ article.viewCount }}</span>
                    <span>评论: {{ article.commentCount }}</span>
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
    </main>

    <footer class="footer">
      <p>© 2024 CMS博客系统</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getArticles } from '@/api/article'
import { getCategories } from '@/api/category'
import { getTags } from '@/api/tag'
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

const navItems = [
  { name: '首页', path: '/home' },
  { name: '文章', path: '/articles' },
  { name: '分类', path: '/category' },
  { name: '标签', path: '/tag' },
  { name: '关于', path: '/about' }
]

const isActiveRoute = (path) => route.path === path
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
  } catch (error) {
    console.error('获取文章列表失败:', error)
  } finally {
    loading.value = false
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

const goHome = () => router.push('/home')
const goArticle = (id) => router.push(`/article/${id}`)

const handleSearch = () => {
  currentPage.value = 1
  fetchArticles()
}

const handleFilter = () => {
  currentPage.value = 1
  fetchArticles()
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
  }).catch(() => {})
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
.article-list-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  color: white;
  cursor: pointer;
  gap: 10px;
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
}

.nav {
  display: flex;
  gap: 32px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
  transition: all 0.3s;
}

.nav-item:hover, .nav-item.active {
  color: white;
  font-weight: 500;
}

.header-right a {
  color: white;
}

.user-name {
  color: white;
  margin-right: 12px;
}

.main-content {
  flex: 1;
  background: #f5f7fa;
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

.article-list {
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

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.footer {
  background: #303133;
  color: rgba(255, 255, 255, 0.8);
  padding: 24px 0;
  text-align: center;
}

.footer p {
  margin: 0;
  font-size: 14px;
}
</style>
