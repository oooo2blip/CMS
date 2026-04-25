<template>
  <div class="comments-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
        </div>
      </template>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 120px"
            >
              <el-option label="待审核" :value="0" />
              <el-option label="已通过" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
            <el-button @click="resetSearch">
              <el-icon><Refresh /></el-icon> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="content" label="评论内容" min-width="250">
          <template #default="scope">
            <div class="content-cell">
              <div class="comment-info">
                <el-avatar :size="28" style="background-color: #409eff">
                  {{ scope.row.user?.nickname?.charAt(0) || scope.row.user?.username?.charAt(0) }}
                </el-avatar>
                <div class="comment-meta">
                  <span class="comment-author">
                    {{ scope.row.user?.nickname || scope.row.user?.username || '未知用户' }}
                    <span v-if="scope.row.replyUser" class="reply-to">
                      回复 @{{ scope.row.replyUser?.nickname || scope.row.replyUser?.username }}
                    </span>
                  </span>
                  <span class="comment-time">{{ formatDate(scope.row.createdAt) }}</span>
                </div>
              </div>
              <div class="comment-text">{{ scope.row.content }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="articleId" label="关联文章" width="150">
          <template #default="scope">
            <el-button type="primary" text size="small" @click="viewArticle(scope.row.articleId)">
              查看文章
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'" size="small">
              {{ scope.row.status === 1 ? '已通过' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status !== 1"
              type="success"
              text
              size="small"
              @click="handleApprove(scope.row)"
            >
              审核通过
            </el-button>
            <el-button
              v-else
              type="warning"
              text
              size="small"
              @click="handleReject(scope.row)"
            >
              隐藏
            </el-button>
            <el-button type="danger" text size="small" @click="handleDelete(scope.row)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchComments"
          @current-change="fetchComments"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminComments, deleteComment, updateCommentStatus } from '@/api/comment'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  status: null
})

const formatDate = (date) => dayjs(date).format('YYYY-MM-DD HH:mm')

const viewArticle = (id) => {
  router.push(`/article/${id}`)
}

const handleApprove = async (row) => {
  try {
    await updateCommentStatus(row.id, 1)
    ElMessage.success('审核通过')
    fetchComments()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleReject = async (row) => {
  try {
    await updateCommentStatus(row.id, 0)
    ElMessage.success('已隐藏')
    fetchComments()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteComment(row.id)
      ElMessage.success('删除成功')
      fetchComments()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

const handleSearch = () => {
  currentPage.value = 1
  fetchComments()
}

const resetSearch = () => {
  searchForm.status = null
  currentPage.value = 1
  fetchComments()
}

const fetchComments = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      status: searchForm.status !== null ? searchForm.status : undefined
    }
    const res = await getAdminComments(params)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取评论列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchComments()
})
</script>

<style scoped>
.comments-container {
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.content-cell {
  padding: 8px 0;
}

.comment-info {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 8px;
}

.comment-meta {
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
  margin-left: 8px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
