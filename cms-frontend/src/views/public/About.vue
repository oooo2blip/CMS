<template>
  <div class="about-container">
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
        <div class="about-card">
          <div class="about-hero">
            <div class="about-avatar">
              <el-icon size="80"><User /></el-icon>
            </div>
            <h1>CMS 博客系统</h1>
            <p>一个简洁、现代的博客系统</p>
          </div>

          <div class="about-section">
            <h2><el-icon><InfoFilled /></el-icon> 关于本站</h2>
            <p>
              这是一个基于现代技术栈构建的博客系统，采用前后端分离架构。
              系统支持Markdown编辑、文章分类标签、评论互动等功能。
            </p>
          </div>

          <div class="about-section">
            <h2><el-icon><Tools /></el-icon> 技术栈</h2>
            <div class="tech-grid">
              <div class="tech-item">
                <div class="tech-icon backend">
                  <el-icon><Document /></el-icon>
                </div>
                <h3>Spring Boot 3</h3>
                <p>后端框架</p>
              </div>
              <div class="tech-item">
                <div class="tech-icon database">
                  <el-icon><Coin /></el-icon>
                </div>
                <h3>SQLite</h3>
                <p>嵌入式数据库</p>
              </div>
              <div class="tech-item">
                <div class="tech-icon orm">
                  <el-icon><Connection /></el-icon>
                </div>
                <h3>MyBatis-Plus</h3>
                <p>ORM框架</p>
              </div>
              <div class="tech-item">
                <div class="tech-icon frontend">
                  <el-icon><View /></el-icon>
                </div>
                <h3>Vue 3</h3>
                <p>前端框架</p>
              </div>
              <div class="tech-item">
                <div class="tech-icon ui">
                  <el-icon><Grid /></el-icon>
                </div>
                <h3>Element Plus</h3>
                <p>UI组件库</p>
              </div>
              <div class="tech-item">
                <div class="tech-icon md">
                  <el-icon><Edit /></el-icon>
                </div>
                <h3>md-editor-v3</h3>
                <p>Markdown编辑器</p>
              </div>
            </div>
          </div>

          <div class="about-section">
            <h2><el-icon><List /></el-icon> 主要功能</h2>
            <ul class="feature-list">
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>用户管理：</strong>注册、登录、用户权限管理</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>文章管理：</strong>文章的增删改查，支持Markdown编辑</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>分类标签：</strong>文章分类和多标签管理</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>评论系统：</strong>支持多级嵌套的树形评论</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>阅读统计：</strong>基于IP的阅读量去重统计</span>
              </li>
              <li>
                <el-icon><Check /></el-icon>
                <span><strong>数据统计：</strong>文章、评论、用户等数据统计</span>
              </li>
            </ul>
          </div>

          <div class="about-section">
            <h2><el-icon><ChatDotRound /></el-icon> 联系我们</h2>
            <p>
              如果您有任何问题或建议，欢迎通过以下方式联系我们：
            </p>
            <div class="contact-info">
              <div class="contact-item">
                <el-icon><Message /></el-icon>
                <span>Email: admin@example.com</span>
              </div>
              <div class="contact-item">
                <el-icon><Location /></el-icon>
                <span>GitHub: github.com/example</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <footer class="footer">
      <p>© 2024 CMS博客系统 - All Rights Reserved</p>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const navItems = [
  { name: '首页', path: '/home' },
  { name: '文章', path: '/articles' },
  { name: '分类', path: '/category' },
  { name: '标签', path: '/tag' },
  { name: '关于', path: '/about' }
]

const isActiveRoute = (path) => route.path === path
const goHome = () => router.push('/home')
</script>

<style scoped>
.about-container {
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
  max-width: 900px;
  margin: 0 auto;
  padding: 0 24px;
}

.about-card {
  background: white;
  border-radius: 12px;
  padding: 48px;
}

.about-hero {
  text-align: center;
  padding-bottom: 48px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 48px;
}

.about-avatar {
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.about-hero h1 {
  font-size: 32px;
  color: #303133;
  margin: 0 0 8px 0;
}

.about-hero p {
  color: #909399;
  font-size: 16px;
  margin: 0;
}

.about-section {
  margin-bottom: 48px;
}

.about-section:last-child {
  margin-bottom: 0;
}

.about-section h2 {
  font-size: 20px;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.about-section p {
  color: #606266;
  font-size: 15px;
  line-height: 1.8;
  margin: 0;
}

.tech-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.tech-item {
  text-align: center;
  padding: 24px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.tech-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.tech-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 16px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.tech-icon.backend { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.tech-icon.database { background: linear-gradient(135deg, #42b883 0%, #35495e 100%); }
.tech-icon.orm { background: linear-gradient(135deg, #e96900 0%, #ff8a00 100%); }
.tech-icon.frontend { background: linear-gradient(135deg, #42b883 0%, #35495e 100%); }
.tech-icon.ui { background: linear-gradient(135deg, #409eff 0%, #67c23a 100%); }
.tech-icon.md { background: linear-gradient(135deg, #303133 0%, #606266 100%); }

.tech-item h3 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 4px 0;
}

.tech-item p {
  color: #909399;
  font-size: 13px;
  margin: 0;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.feature-list li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  color: #606266;
  font-size: 15px;
  line-height: 1.6;
}

.feature-list li .el-icon {
  color: #67c23a;
  font-size: 18px;
  margin-top: 2px;
  flex-shrink: 0;
}

.feature-list li strong {
  color: #303133;
}

.contact-info {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 15px;
}

.contact-item .el-icon {
  color: #409eff;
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
