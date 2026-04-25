<template>
  <div class="article-detail-container">
    <header class="header">
      <div class="header-inner">
        <div class="logo" @click="goHome">
          <el-icon size="32"><Document /></el-icon>
          <span class="logo-text">CMS博客</span>
        </div>
        <nav class="nav">
          <router-link v-for="item in navItems" :key="item.path" :to="item.path" class="nav-item">
            {{ item.name }}
          </router-link>
        </nav>
      </div>
    </header>

    <main class="main-content">
      <div class="content-wrapper">
        <el-skeleton :loading="loading" animated>
          <template #default>
            <div v-if="article" class="article-main">
              <article class="article-content">
                <h1 class="article-title">{{ article.title }}</h1>
                <div class="article-meta">
                  <span><el-icon><User /></el-icon> {{ article.author?.nickname || article.author?.username }}</span>
                  <span><el-icon><Calendar /></el-icon> {{ formatDate(article.createdAt) }}</span>
                  <span><el-icon><View /></el-icon> 阅读 {{ article.viewCount }}</span>
                  <span><el-icon><ChatDotRound /></el-icon> 评论 {{ article.commentCount }}</span>
                </div>
                <div class="article-tags">
                  <el-tag v-if="article.category" size="small" effect="plain" type="primary">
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
                <div class="article-body" v-html="article.contentHtml"></div>
              </article>

              <section class="comment-section">
                <h3 class="section-title">
                  <el-icon><ChatDotRound /></el-icon> 评论 ({{ comments.length }})
                </h3>

                <div class="comment-form" v-if="userStore.isLoggedIn">
                  <el-input
                    v-model="newComment"
                    type="textarea"
                    :rows="3"
                    placeholder="写下你的评论..."
                    maxlength="500"
                    show-word-limit
                  />
                  <div class="form-actions">
                    <el-button type="primary" :loading="submitting" @click="submitComment">
                      发表评论
                    </el-button>
                  </div>
                </div>
                <div v-else class="login-tip">
                  <el-alert title="登录后才能发表评论" type="info" show-icon>
                    <template #default>
                      <router-link to="/login">立即登录</router-link>
                    </template>
                  </el-alert>
                </div>

                <div class="comment-list" v-if="comments.length > 0">
                  <div v-for="comment in comments" :key="comment.id" class="comment-item">
                    <div class="comment-header">
                      <el-avatar :size="36" style="background-color: #409eff">
                        {{ comment.user?.nickname?.charAt(0) || comment.user?.username?.charAt(0) }}
                      </el-avatar>
                      <div class="comment-info">
                        <span class="comment-author">
                          {{ comment.user?.nickname || comment.user?.username }}
                          <span v-if="comment.replyUser" class="reply-to">
                            回复 @{{ comment.replyUser?.nickname || comment.replyUser?.username }}
                          </span>
                        </span>
                        <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                      </div>
                    </div>
                    <div class="comment-content">{{ comment.content }}</div>
                    <div class="comment-actions">
                      <el-button type="text" size="small" @click="replyTo(comment)">
                        <el-icon><Edit /></el-icon> 回复
                      </el-button>
                    </div>

                    <div v-if="comment.children && comment.children.length > 0" class="comment-replies">
                      <div v-for="reply in comment.children" :key="reply.id" class="reply-item">
                        <div class="comment-header">
                          <el-avatar :size="32" style="background-color: #67c23a">
                            {{ reply.user?.nickname?.charAt(0) || reply.user?.username?.charAt(0) }}
                          </el-avatar>
                          <div class="comment-info">
                            <span class="comment-author">
                              {{ reply.user?.nickname || reply.user?.username }}
                              <span v-if="reply.replyUser" class="reply-to">
                                回复 @{{ reply.replyUser?.nickname || reply.replyUser?.username }}
                              </span>
                            </span>
                            <span class="comment-time">{{ formatDate(reply.createdAt) }}</span>
                          </div>
                        </div>
                        <div class="comment-content">{{ reply.content }}</div>
                        <div class="comment-actions">
                          <el-button type="text" size="small" @click="replyTo(reply)">
                            <el-icon><Edit /></el-icon> 回复
                          </el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                <el-empty v-else description="暂无评论，快来抢沙发吧！" />
              </section>
            </div>
            <el-empty v-else description="文章不存在或已被删除" />
          </template>
        </el-skeleton>
      </div>
    </main>

    <footer class="footer">
      <p>© 2024 CMS博客系统</p>
    </footer>

    <el-dialog v-model="replyDialogVisible" title="回复评论" width="500px">
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="3"
        placeholder="回复评论..."
        maxlength="500"
        show-word-limit
      />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReply">
          发表
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getArticle } from '@/api/article'
import { getCommentsByArticle, createComment } from '@/api/comment'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const article = ref(null)
const comments = ref([])
const newComment = ref('')
const replyDialogVisible = ref(false)
const replyContent = ref('')
const submitting = ref(false)
const replyingComment = ref(null)

const navItems = [
  { name: '首页', path: '/home' },
  { name: '文章', path: '/articles' },
  { name: '分类', path: '/category' },
  { name: '标签', path: '/tag' },
  { name: '关于', path: '/about' }
]

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')
const goHome = () => router.push('/home')

const fetchArticle = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getArticle(id)
    article.value = res.data
  } catch (error) {
    console.error('获取文章详情失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  const id = route.params.id
  if (!id) return

  try {
    const res = await getCommentsByArticle(id)
    comments.value = res.data || []
  } catch (error) {
    console.error('获取评论失败:', error)
  }
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submitting.value = true
  try {
    await createComment({
      content: newComment.value,
      articleId: Number(route.params.id),
      parentId: 0
    })
    ElMessage.success('评论发表成功')
    newComment.value = ''
    fetchComments()
  } catch (error) {
    console.error('发表评论失败:', error)
  } finally {
    submitting.value = false
  }
}

const replyTo = (comment) => {
  replyingComment.value = comment
  replyContent.value = ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await createComment({
      content: replyContent.value,
      articleId: Number(route.params.id),
      parentId: replyingComment.value.parentId === 0 ? replyingComment.value.id : replyingComment.value.parentId,
      replyUserId: replyingComment.value.user?.id
    })
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    replyContent.value = ''
    fetchComments()
  } catch (error) {
    console.error('回复失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchArticle()
  fetchComments()
})
</script>

<style scoped>
.article-detail-container {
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

.nav-item:hover {
  color: white;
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

.article-main {
  background: white;
  border-radius: 8px;
  padding: 32px;
}

.article-title {
  font-size: 28px;
  color: #303133;
  margin: 0 0 16px 0;
  line-height: 1.4;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 16px;
}

.article-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.article-body {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
}

.article-body :deep(h1),
.article-body :deep(h2),
.article-body :deep(h3),
.article-body :deep(h4),
.article-body :deep(h5),
.article-body :deep(h6) {
  margin: 24px 0 16px 0;
  font-weight: 600;
  color: #303133;
}

.article-body :deep(h1) { font-size: 24px; }
.article-body :deep(h2) { font-size: 22px; }
.article-body :deep(h3) { font-size: 20px; }

.article-body :deep(p) {
  margin: 16px 0;
}

.article-body :deep(ul),
.article-body :deep(ol) {
  margin: 16px 0;
  padding-left: 24px;
}

.article-body :deep(li) {
  margin: 8px 0;
}

.article-body :deep(code) {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 14px;
  color: #e96900;
}

.article-body :deep(pre) {
  background: #282c34;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 16px 0;
}

.article-body :deep(pre code) {
  background: transparent;
  color: #abb2bf;
  padding: 0;
}

.article-body :deep(img) {
  max-width: 100%;
  border-radius: 8px;
}

.article-body :deep(blockquote) {
  border-left: 4px solid #409eff;
  padding-left: 16px;
  margin: 16px 0;
  color: #606266;
}

.article-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
}

.article-body :deep(th),
.article-body :deep(td) {
  border: 1px solid #ebeef5;
  padding: 8px 12px;
}

.article-body :deep(th) {
  background: #f5f7fa;
  font-weight: 500;
}

.comment-section {
  margin-top: 48px;
}

.section-title {
  font-size: 18px;
  color: #303133;
  margin: 0 0 24px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-form {
  margin-bottom: 24px;
}

.form-actions {
  margin-top: 12px;
  text-align: right;
}

.login-tip {
  margin-bottom: 24px;
}

.login-tip a {
  color: #409eff;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.comment-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.comment-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.comment-author {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.reply-to {
  color: #909399;
  font-weight: normal;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  font-size: 15px;
  color: #303133;
  line-height: 1.6;
  margin: 8px 0;
}

.comment-actions {
  margin-top: 8px;
}

.comment-replies {
  margin-top: 16px;
  padding-left: 48px;
  border-left: 2px solid #ebeef5;
}

.reply-item {
  margin-bottom: 16px;
}

.reply-item:last-child {
  margin-bottom: 0;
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
