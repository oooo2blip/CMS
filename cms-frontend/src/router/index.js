import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/public/Home.vue'),
    meta: { title: '首页', layout: 'public' }
  },
  {
    path: '/articles',
    name: 'ArticleList',
    component: () => import('@/views/public/ArticleList.vue'),
    meta: { title: '文章列表', layout: 'public' }
  },
  {
    path: '/article/:id',
    name: 'ArticleDetail',
    component: () => import('@/views/public/ArticleDetail.vue'),
    meta: { title: '文章详情', layout: 'public' }
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('@/views/public/Category.vue'),
    meta: { title: '分类', layout: 'public' }
  },
  {
    path: '/tag',
    name: 'Tag',
    component: () => import('@/views/public/Tag.vue'),
    meta: { title: '标签', layout: 'public' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/public/About.vue'),
    meta: { title: '关于', layout: 'public' }
  },
  {
    path: '/archive',
    name: 'Archive',
    component: () => import('@/views/public/Archive.vue'),
    meta: { title: '归档', layout: 'public' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/public/Login.vue'),
    meta: { title: '登录', layout: 'public' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/public/Register.vue'),
    meta: { title: '注册', layout: 'public' }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/Layout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'DataLine' }
      },
      {
        path: 'articles',
        name: 'AdminArticles',
        component: () => import('@/views/admin/Articles.vue'),
        meta: { title: '文章管理', icon: 'Document' }
      },
      {
        path: 'article/create',
        name: 'ArticleCreate',
        component: () => import('@/views/admin/ArticleEdit.vue'),
        meta: { title: '新建文章', icon: 'EditPen' }
      },
      {
        path: 'article/edit/:id',
        name: 'ArticleEdit',
        component: () => import('@/views/admin/ArticleEdit.vue'),
        meta: { title: '编辑文章', icon: 'EditPen' }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/Categories.vue'),
        meta: { title: '分类管理', icon: 'Collection' }
      },
      {
        path: 'tags',
        name: 'AdminTags',
        component: () => import('@/views/admin/Tags.vue'),
        meta: { title: '标签管理', icon: 'PriceTag' }
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/Comments.vue'),
        meta: { title: '评论管理', icon: 'ChatDotRound' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'settings',
        name: 'AdminSettings',
        component: () => import('@/views/admin/Settings.vue'),
        meta: { title: '系统设置', icon: 'Setting' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/admin/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - CMS博客` : 'CMS博客'
  
  const userStore = useUserStore()
  const token = userStore.token
  const isLoggedIn = userStore.isLoggedIn
  const isAdmin = userStore.isAdmin

  if (to.meta.requiresAuth) {
    if (!isLoggedIn) {
      ElMessage.warning('请先登录')
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }

    if (to.meta.requiresAdmin && !isAdmin) {
      ElMessage.error('没有权限访问管理后台')
      next('/home')
      return
    }

    if (token && !userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        next({ path: '/login', query: { redirect: to.fullPath } })
        return
      }
    }
  }

  next()
})

export default router
