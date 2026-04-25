<template>
  <div class="home-container">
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
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" style="background-color: #409eff">
                  {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin">
                    <el-icon><Setting /></el-icon> 管理后台
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="login-btn">登录</router-link>
            <router-link to="/register" class="register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main-content">
      <div class="content-wrapper">
        <section class="article-section">
          <div class="section-title">
            <h2>最新文章</h2>
          </div>
          <el-skeleton :loading="loading" animated>
            <template #default>
              <div class="article-list" v-if="articles.length > 0">
                <div
                  v-for="article in articles"
                  :key="article.id"
                  class="article-card"
                  @click="goArticle(article.id)"
                >
                  <div class="article-content">
                    <h3 class="article-title">{{ article.title }}</h3>
                    <p class="article-summary">{{ article.summary || '暂无摘要' }}</p>
                    <div class="article-meta">
                      <span class="meta-item">
                        <el-icon><User /></el-icon>
                        {{ article.author?.nickname || article.author?.username || '未知' }}
                      </span>
                      <span class="meta-item">
                        <el-icon><Calendar /></el-icon>
                        {{ formatDate(article.createdAt) }}
                      </span>
                      <span class="meta-item">
                        <el-icon><View /></el-icon>
                        {{ article.viewCount }}
                      </span>
                      <span class="meta-item">
                        <el-icon><ChatDotRound /></el-icon>
                        {{ article.commentCount }}
                      </span>
                      <template v-if="article.category">
                        <el-tag :type="article.category.id % 4" effect="plain" size="small">
                          {{ article.category.name }}
                        </el-tag>
                      </template>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无文章" />
            </template>
          </el-skeleton>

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
        </section>

        <aside class="sidebar">
          <div class="sidebar-card">
            <h3 class="card-title">
              <el-icon><TrendCharts /></el-icon> 热门文章
            </h3>
            <div class="hot-list">
              <div
                v-for="(article, index) in hotArticles"
                :key="article.id"
                class="hot-item"
                @click="goArticle(article.id)"
              >
                <span class="hot-rank" :class="{ 'top-three': index < 3 }">{{ index + 1 }}</span>
                <span class="hot-title">{{ article.title }}</span>
              </div>
            </div>
          </div>

          <div class="sidebar-card">
            <h3 class="card-title">
              <el-icon><Collection /></el-icon> 文章分类
            </h3>
            <div class="category-list">
              <router-link
                v-for="category in categories"
                :key="category.id"
                :to="`/articles?categoryId=${category.id}`"
                class="category-item"
              >
                <span>{{ category.name }}</span>
              </router-link>
            </div>
          </div>

          <div class="sidebar-card">
            <h3 class="card-title">
              <el-icon><PriceTag /></el-icon> 热门标签
            </h3>
            <div class="tag-list">
              <router-link
                v-for="tag in tags"
                :key="tag.id"
                :to="`/articles?tagId=${tag.id}`"
                class="tag-item"
                :style="{ backgroundColor: tag.color + '20', color: tag.color }"
              >
                {{ tag.name }}
              </router-link>
            </div>
          </div>
        </aside>
      </div>
    </main>

    <footer class="footer">
      <div class="footer-inner">
        <p>© 2024 CMS博客系统 - Powered by Spring Boot3 & Vue3</p>
        <p>技术栈：Spring Boot3 + SQLite + MyBatis-Plus + Vue3 + Element Plus</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getArticles, getHotArticles } from '@/api/article'
import { getCategories } from '@/api/category'
import { getTags } from '@/api/tag'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const articles = ref([])
const hotArticles = ref([])
const categories = ref([])
const tags = ref([])
const searchKeyword = ref('')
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

const isActiveRoute = (path) => {
  if (path === '/home') {
    return route.path === '/home' || route.path === '/'
  }
  return route.path === path
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    const res = await getArticles(params)
    articles.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取文章列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchHotArticles = async () => {
  try {
    const res = await getHotArticles(8)
    hotArticles.value = res.data || []
  } catch (error) {
    console.error('获取热门文章失败:', error)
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

const goHome = () => {
  router.push('/home')
}

const goArticle = (id) => {
  router.push(`/article/${id}`)
}

const handleSearch = () => {
  currentPage.value = 1
  fetchArticles()
}

const handleCommand = (command) => {
  if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/home')
    }).catch(() => {})
  }
}

onMounted(() => {
  fetchArticles()
  fetchHotArticles()
  fetchCategories()
  fetchTags()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1400px;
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
  position: relative;
}

.nav-item:hover {
  color: white;
}

.nav-item.active {
  color: white;
  font-weight: 500;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  right: 0;
  height: 2px;
  background: white;
  border-radius: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  cursor: pointer;
}

.username {
  font-size: 14px;
}

.login-btn, .register-btn {
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  transition: all 0.3s;
}

.login-btn {
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.login-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.register-btn {
  background: white;
  color: #667eea;
}

.register-btn:hover {
  background: rgba(255, 255, 255, 0.9);
}

.main-content {
  flex: 1;
  background: #f5f7fa;
  padding: 24px 0;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
}

.article-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
}

.section-title {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.section-title h2 {
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  margin: 0;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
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
  border-color: #dcdfe6;
}

.article-title {
  font-size: 18px;
  color: #303133;
  margin: 0 0 12px 0;
  font-weight: 500;
  transition: color 0.3s;
}

.article-card:hover .article-title {
  color: #409eff;
}

.article-summary {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 16px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
}

.card-title {
  font-size: 16px;
  color: #303133;
  font-weight: 600;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.hot-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  padding: 4px 0;
}

.hot-rank {
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #909399;
  color: white;
  font-size: 12px;
  border-radius: 4px;
  flex-shrink: 0;
}

.hot-rank.top-three {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.hot-title {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.3s;
}

.hot-item:hover .hot-title {
  color: #409eff;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.category-item {
  padding: 8px 16px;
  background: #f5f7fa;
  border-radius: 20px;
  font-size: 14px;
  color: #606266;
  transition: all 0.3s;
}

.category-item:hover {
  background: #409eff;
  color: white;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 13px;
  transition: all 0.3s;
}

.tag-item:hover {
  opacity: 0.8;
  transform: translateY(-1px);
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.footer {
  background: #303133;
  color: rgba(255, 255, 255, 0.8);
  padding: 32px 0;
}

.footer-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
}

.footer-inner p {
  margin: 0 0 8px 0;
  font-size: 14px;
}

.footer-inner p:last-child {
  margin-bottom: 0;
  color: rgba(255, 255, 255, 0.6);
}
</style>
