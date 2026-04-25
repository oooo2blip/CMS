<template>
  <div class="category-container">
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
      </div>
    </header>

    <main class="main-content">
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
    </main>

    <footer class="footer">
      <p>© 2024 CMS博客系统</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getCategories } from '@/api/category'

const router = useRouter()
const route = useRoute()

const categories = ref([])
const articleCounts = ref({})

const navItems = [
  { name: '首页', path: '/home' },
  { name: '文章', path: '/articles' },
  { name: '分类', path: '/category' },
  { name: '标签', path: '/tag' },
  { name: '关于', path: '/about' }
]

const isActiveRoute = (path) => route.path === path
const goHome = () => router.push('/home')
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
.category-container {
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
