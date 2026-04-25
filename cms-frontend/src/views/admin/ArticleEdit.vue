<template>
  <div class="article-edit-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑文章' : '新建文章' }}</span>
          <div class="header-actions">
            <el-button @click="goBack">
              <el-icon><ArrowLeft /></el-icon> 返回
            </el-button>
            <el-button type="primary" :loading="submitting" @click="saveDraft">
              保存草稿
            </el-button>
            <el-button type="success" :loading="submitting" @click="publishArticle">
              发布文章
            </el-button>
          </div>
        </div>
      </template>

      <el-form :model="articleForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="文章标题" prop="title">
          <el-input
            v-model="articleForm.title"
            placeholder="请输入文章标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="文章摘要" prop="summary">
          <el-input
            v-model="articleForm.summary"
            type="textarea"
            :rows="2"
            placeholder="请输入文章摘要（不填则自动从内容提取）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload
            class="cover-uploader"
            action="#"
            :auto-upload="true"
            :show-file-list="false"
            :http-request="handleCoverUpload"
            :before-upload="beforeCoverUpload"
            accept="image/*"
            :limit="1"
          >
            <div v-if="articleForm.coverImage" class="cover-preview">
              <img :src="articleForm.coverImage" alt="封面图片" />
              <div class="cover-mask">
                <el-icon><Edit /></el-icon>
              </div>
            </div>
            <div v-else class="upload-placeholder">
              <el-icon class="upload-icon" v-if="!coverUploading"><Plus /></el-icon>
              <el-icon class="upload-icon is-loading" v-else><Loading /></el-icon>
              <div class="upload-text">{{ coverUploading ? '上传中...' : '点击上传封面图片' }}</div>
            </div>
          </el-upload>
          <div class="cover-tip">
            <el-button type="primary" text @click="useDemoCover">
              使用示例封面
            </el-button>
            <span style="color: #909399; margin-left: 8px;">支持 JPG、PNG、GIF、WEBP 格式，建议尺寸 1200x600，最大 10MB</span>
          </div>
        </el-form-item>

        <el-form-item label="文章分类" prop="categoryId">
          <el-select
            v-model="articleForm.categoryId"
            placeholder="请选择文章分类"
            style="width: 200px"
            clearable
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="文章标签">
          <el-select
            v-model="articleForm.tagIds"
            multiple
            filterable
            allow-create
            placeholder="请选择或创建标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in tags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="文章内容" prop="content">
          <div class="editor-wrapper">
            <MdEditor
              v-model="articleForm.content"
              :preview="previewMode"
              :toolbars="toolbars"
              :editor-id="'md-editor'"
              placeholder="请输入文章内容（支持 Markdown 语法）"
              :onUploadImg="handleUploadImg"
              style="height: 600px"
            />
          </div>
        </el-form-item>

        <el-form-item label="发布设置">
          <el-checkbox v-model="articleForm.isTop">
            置顶文章
          </el-checkbox>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { getAdminArticle, createArticle, updateArticle } from '@/api/article'
import { getAdminCategoryList } from '@/api/category'
import { getAdminTagList } from '@/api/tag'
import { uploadImage } from '@/api/upload'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])
const tags = ref([])
const previewMode = ref(true)
const coverUploading = ref(false)
const screenWidth = ref(window.innerWidth)

const isEdit = computed(() => !!route.params.id)

const articleForm = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: null,
  tagIds: [],
  isTop: false
})

const formRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 1, max: 200, message: '标题长度不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' }
  ]
}

const allToolbars = [
  'bold',
  'underline',
  'italic',
  '-',
  'strikeThrough',
  'sub',
  'sup',
  '-',
  'quote',
  'unorderedList',
  'orderedList',
  'task',
  '-',
  'codeRow',
  'code',
  'link',
  'image',
  'table',
  '-',
  'revoke',
  'next',
  'save',
  '=',
  'pageFullscreen',
  'fullscreen',
  'preview',
  'htmlPreview',
  'catalog',
  'github'
]

const toolbars = computed(() => {
  const width = screenWidth.value
  if (width < 640) {
    return [
      'bold',
      'italic',
      '-',
      'unorderedList',
      'orderedList',
      '-',
      'link',
      'image',
      '-',
      'revoke',
      'next',
      '=',
      'preview'
    ]
  } else if (width < 1024) {
    return [
      'bold',
      'underline',
      'italic',
      '-',
      'quote',
      'unorderedList',
      'orderedList',
      '-',
      'codeRow',
      'code',
      'link',
      'image',
      '-',
      'revoke',
      'next',
      '=',
      'pageFullscreen',
      'preview',
      'catalog'
    ]
  }
  return allToolbars
})

const handleResize = () => {
  screenWidth.value = window.innerWidth
}

const goBack = () => {
  router.push('/admin/articles')
}

const useDemoCover = () => {
  articleForm.coverImage = 'https://picsum.photos/800/400?random=' + Date.now()
}

const fetchArticle = async () => {
  if (!isEdit.value) return

  try {
    const res = await getAdminArticle(route.params.id)
    const article = res.data
    articleForm.title = article.title || ''
    articleForm.summary = article.summary || ''
    articleForm.content = article.content || ''
    articleForm.coverImage = article.coverImage || ''
    articleForm.categoryId = article.categoryId || null
    articleForm.tagIds = article.tags?.map(t => t.id) || []
    articleForm.isTop = article.isTop === 1
  } catch (error) {
    console.error('获取文章详情失败:', error)
    ElMessage.error('获取文章详情失败')
  }
}

const fetchCategories = async () => {
  try {
    const res = await getAdminCategoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchTags = async () => {
  try {
    const res = await getAdminTagList()
    tags.value = res.data || []
  } catch (error) {
    console.error('获取标签失败:', error)
  }
}

const handleUploadImg = async (file, insertImage) => {
  try {
    const res = await uploadImage(file)
    if (res.code === 200) {
      insertImage(res.data)
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.message || '图片上传失败')
    }
  } catch (error) {
    console.error('图片上传失败:', error)
    ElMessage.error('图片上传失败')
  }
}

const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }
  return true
}

const handleCoverUpload = async (options) => {
  const { file } = options
  coverUploading.value = true
  
  try {
    const res = await uploadImage(file)
    if (res.code === 200) {
      articleForm.coverImage = res.data
      ElMessage.success('封面图上传成功')
    } else {
      ElMessage.error(res.message || '封面图上传失败')
    }
  } catch (error) {
    console.error('封面图上传失败:', error)
    ElMessage.error('封面图上传失败')
  } finally {
    coverUploading.value = false
  }
}

const saveArticle = async (status) => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = {
      title: articleForm.title,
      summary: articleForm.summary,
      content: articleForm.content,
      coverImage: articleForm.coverImage,
      categoryId: articleForm.categoryId,
      tagIds: articleForm.tagIds,
      status: status,
      isTop: articleForm.isTop ? 1 : 0
    }

    if (isEdit.value) {
      await updateArticle(route.params.id, data)
      ElMessage.success('更新成功')
    } else {
      await createArticle(data)
      ElMessage.success('创建成功')
    }

    router.push('/admin/articles')
  } catch (error) {
    console.error('保存文章失败:', error)
  } finally {
    submitting.value = false
  }
}

const saveDraft = () => {
  saveArticle(0)
}

const publishArticle = () => {
  saveArticle(1)
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  fetchArticle()
  fetchCategories()
  fetchTags()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.article-edit-container {
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.cover-uploader {
  width: 320px;
  height: 180px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-preview {
  width: 100%;
  height: 100%;
  position: relative;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  opacity: 0;
  transition: opacity 0.3s;
}

.cover-uploader:hover .cover-mask {
  opacity: 1;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.upload-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.upload-icon.is-loading {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.upload-text {
  font-size: 14px;
}

.cover-tip {
  margin-top: 8px;
  display: flex;
  align-items: center;
}

.editor-wrapper {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}

:deep(.md-editor) {
  border: none;
  border-radius: 0;
}
</style>
