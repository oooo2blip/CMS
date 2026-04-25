<template>
  <PublicLayout>
    <div class="article-detail-main">
      <div class="content-wrapper">
        <div class="toc-sidebar" v-if="tocItems.length > 0">
          <div class="toc-container">
            <div class="toc-title">
              <el-icon><Document /></el-icon> 目录
            </div>
            <div class="toc-list" ref="tocListRef">
              <div
                v-for="(item, index) in tocItems"
                :key="index"
                class="toc-item"
                :class="{ active: activeTocIndex === index }"
                :style="{ paddingLeft: (item.level - 1) * 16 + 'px' }"
                @click="scrollToHeading(index)"
              >
                {{ item.text }}
              </div>
            </div>
          </div>
        </div>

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
                  <span @click="toggleLike" class="like-btn" :class="{ liked: isLiked }">
                    <el-icon><Heart /></el-icon> 点赞 {{ article.likeCount }}
                  </span>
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
                <div class="article-body" v-html="article.contentHtml" ref="articleBodyRef"></div>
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
    </div>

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
  </PublicLayout>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import PublicLayout from '@/components/PublicLayout.vue'
import { getArticle } from '@/api/article'
import { getCommentsByArticle, createComment } from '@/api/comment'
import { toggleLike as toggleLikeApi, getLikeStatus } from '@/api/like'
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
const isLiked = ref(false)

const articleBodyRef = ref(null)
const tocListRef = ref(null)
const tocItems = ref([])
const activeTocIndex = ref(0)
let scrollHandler = null

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')

const initToc = () => {
  if (!article.value?.toc) {
    tocItems.value = []
    return
  }
  try {
    tocItems.value = JSON.parse(article.value.toc)
  } catch (e) {
    tocItems.value = []
  }
}

const addHeadingIds = () => {
  if (!articleBodyRef.value || tocItems.value.length === 0) return
  
  const headings = articleBodyRef.value.querySelectorAll('h1, h2, h3, h4, h5, h6')
  headings.forEach((heading, index) => {
    if (tocItems.value[index]) {
      heading.id = tocItems.value[index].id
    }
  })
}

const scrollToHeading = (index) => {
  if (!articleBodyRef.value || !tocItems.value[index]) return
  
  const heading = document.getElementById(tocItems.value[index].id)
  if (heading) {
    heading.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const onScroll = () => {
  if (!articleBodyRef.value || tocItems.value.length === 0) return
  
  const scrollTop = window.scrollY
  const headings = articleBodyRef.value.querySelectorAll('h1, h2, h3, h4, h5, h6')
  
  let activeIndex = 0
  for (let i = 0; i < headings.length; i++) {
    const rect = headings[i].getBoundingClientRect()
    if (rect.top <= 100) {
      activeIndex = i
    }
  }
  activeTocIndex.value = activeIndex
  
  if (tocListRef.value) {
    const activeItem = tocListRef.value.querySelector('.toc-item.active')
    if (activeItem) {
      activeItem.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
    }
  }
}

const fetchArticle = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await getArticle(id)
    article.value = res.data
    initToc()
    await nextTick()
    addHeadingIds()
    if (userStore.isLoggedIn) {
      await checkLikeStatus(id)
    }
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

const checkLikeStatus = async (articleId) => {
  try {
    const res = await getLikeStatus(articleId)
    isLiked.value = res.data
  } catch (error) {
    console.error('获取点赞状态失败:', error)
  }
}

const toggleLike = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const res = await toggleLikeApi(article.value.id)
    isLiked.value = res.data.liked
    article.value.likeCount = res.data.likeCount
    ElMessage.success(res.data.liked ? '点赞成功' : '取消点赞')
  } catch (error) {
    console.error('点赞失败:', error)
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
  window.addEventListener('scroll', onScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
})
</script>

<style scoped>
.article-detail-main {
  padding: 24px 0;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr 260px;
  gap: 24px;
}

.toc-sidebar {
  flex-shrink: 0;
}

.toc-container {
  position: sticky;
  top: 24px;
  background: white;
  border-radius: 8px;
  padding: 16px;
  max-height: calc(100vh - 100px);
  overflow-y: auto;
}

.toc-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  gap: 6px;
}

.toc-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.toc-item {
  padding: 8px 12px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
  line-height: 1.5;
}

.toc-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.toc-item.active {
  color: #409eff;
  background: #ecf5ff;
  font-weight: 500;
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
  flex-wrap: wrap;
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

@media (max-width: 768px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }

  .toc-sidebar {
    display: none;
  }

  .article-main {
    padding: 20px;
  }

  .article-title {
    font-size: 22px;
  }

  .article-meta {
    gap: 12px;
    font-size: 13px;
  }

  .comment-replies {
    padding-left: 20px;
  }
}
</style>
