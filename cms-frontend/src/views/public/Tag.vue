<template>
  <div class="tag-container">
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
    </main>

    <footer class="footer">
      <p>© 2024 CMS博客系统</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getTags } from '@/api/tag'

const router = useRouter()
const route = useRoute()

const tags = ref([])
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
.tag-container {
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
