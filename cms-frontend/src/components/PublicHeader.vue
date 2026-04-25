<template>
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
      <el-button type="text" class="hamburger-btn" @click="toggleMobileMenu">
        <el-icon><Menu /></el-icon>
      </el-button>
    </div>
    <el-drawer
      v-model="mobileMenuVisible"
      direction="ltr"
      size="280px"
      :with-header="false"
      class="mobile-drawer"
    >
      <div class="mobile-menu">
        <div class="mobile-menu-header">
          <div class="mobile-logo">
            <el-icon size="28"><Document /></el-icon>
            <span>CMS博客</span>
          </div>
          <el-button type="text" @click="mobileMenuVisible = false">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="mobile-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="mobile-nav-item"
            :class="{ active: isActiveRoute(item.path) }"
            @click="mobileMenuVisible = false"
          >
            {{ item.name }}
          </router-link>
        </div>
        <div class="mobile-menu-footer" v-if="userStore.isLoggedIn">
          <div class="mobile-user-info">
            <el-avatar :size="40" style="background-color: #409eff">
              {{ userStore.userInfo?.nickname?.charAt(0) || userStore.userInfo?.username?.charAt(0) }}
            </el-avatar>
            <span class="mobile-username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
          </div>
          <div class="mobile-user-actions">
            <el-button v-if="userStore.isAdmin" type="text" @click="goAdmin; mobileMenuVisible = false">
              <el-icon><Setting /></el-icon> 管理后台
            </el-button>
            <el-button type="text" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon> 退出登录
            </el-button>
          </div>
        </div>
        <div class="mobile-menu-footer" v-else>
          <div class="mobile-auth-actions">
            <router-link to="/login" class="mobile-login-btn" @click="mobileMenuVisible = false">登录</router-link>
            <router-link to="/register" class="mobile-register-btn" @click="mobileMenuVisible = false">注册</router-link>
          </div>
        </div>
      </div>
    </el-drawer>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const mobileMenuVisible = ref(false)

const navItems = [
  { name: '首页', path: '/home' },
  { name: '文章', path: '/articles' },
  { name: '分类', path: '/category' },
  { name: '标签', path: '/tag' },
  { name: '归档', path: '/archive' },
  { name: '关于', path: '/about' }
]

const isActiveRoute = (path) => {
  if (path === '/home') {
    return route.path === '/home' || route.path === '/'
  }
  return route.path === path
}

const goHome = () => {
  router.push('/home')
}

const goAdmin = () => {
  router.push('/admin/dashboard')
}

const toggleMobileMenu = () => {
  mobileMenuVisible.value = !mobileMenuVisible.value
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    mobileMenuVisible.value = false
    router.push('/home')
  }).catch(() => {})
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
</script>

<style scoped>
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

.hamburger-btn {
  display: none;
  padding: 8px;
  color: white;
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

.mobile-menu {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.mobile-menu-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.mobile-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  font-weight: 600;
}

.mobile-menu-header .el-button {
  color: white;
}

.mobile-nav {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
}

.mobile-nav-item {
  display: block;
  padding: 14px 24px;
  color: #303133;
  font-size: 15px;
  transition: all 0.2s;
}

.mobile-nav-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.mobile-nav-item.active {
  color: #409eff;
  background: #ecf5ff;
  border-right: 3px solid #409eff;
}

.mobile-menu-footer {
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}

.mobile-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.mobile-username {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.mobile-user-actions {
  display: flex;
  gap: 8px;
}

.mobile-user-actions .el-button {
  flex: 1;
  justify-content: center;
}

.mobile-auth-actions {
  display: flex;
  gap: 12px;
}

.mobile-login-btn, .mobile-register-btn {
  flex: 1;
  padding: 12px;
  border-radius: 8px;
  text-align: center;
  font-size: 15px;
  transition: all 0.2s;
}

.mobile-login-btn {
  color: #409eff;
  border: 1px solid #409eff;
}

.mobile-register-btn {
  background: #409eff;
  color: white;
}

@media (max-width: 1024px) {
  .nav {
    display: none;
  }

  .header-right {
    display: none;
  }

  .hamburger-btn {
    display: inline-flex;
  }

  .header-inner {
    padding: 0 16px;
  }
}
</style>
