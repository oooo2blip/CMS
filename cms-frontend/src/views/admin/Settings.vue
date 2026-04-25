<template>
  <div class="settings-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本设置" name="basic">
          <el-skeleton :loading="loading" animated>
            <template #default>
              <el-form :model="basicForm" label-width="120px" style="max-width: 600px;">
                <el-form-item label="网站名称">
                  <el-input v-model="basicForm.siteName" placeholder="请输入网站名称" />
                </el-form-item>
                <el-form-item label="网站描述">
                  <el-input
                    v-model="basicForm.siteDescription"
                    type="textarea"
                    :rows="3"
                    placeholder="请输入网站描述"
                  />
                </el-form-item>
                <el-form-item label="网站Logo">
                  <el-upload
                    class="logo-uploader"
                    action="#"
                    :auto-upload="false"
                    :show-file-list="false"
                    accept="image/*"
                    :http-request="handleLogoUpload"
                  >
                    <div v-if="basicForm.siteLogo" class="logo-preview">
                      <img :src="basicForm.siteLogo" alt="Logo" />
                    </div>
                    <div v-else class="upload-placeholder">
                      <el-icon class="upload-icon"><Plus /></el-icon>
                      <div>点击上传Logo</div>
                    </div>
                  </el-upload>
                </el-form-item>
                <el-form-item label="备案号">
                  <el-input v-model="basicForm.icp" placeholder="请输入ICP备案号" />
                </el-form-item>
                <el-form-item label="版权信息">
                  <el-input
                    v-model="basicForm.copyright"
                    type="textarea"
                    :rows="2"
                    placeholder="请输入版权信息"
                  />
                </el-form-item>
                <el-form-item label="每页条数">
                  <el-select v-model="basicForm.pageSize" style="width: 150px;">
                    <el-option :value="5" label="5条/页" />
                    <el-option :value="10" label="10条/页" />
                    <el-option :value="20" label="20条/页" />
                    <el-option :value="50" label="50条/页" />
                  </el-select>
                </el-form-item>
                <el-form-item label="开启评论">
                  <el-switch v-model="basicForm.enableComment" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="saving" @click="saveBasicSettings">
                    保存设置
                  </el-button>
                </el-form-item>
              </el-form>
            </template>
          </el-skeleton>
        </el-tab-pane>

        <el-tab-pane label="邮箱设置" name="email">
          <el-form :model="emailForm" label-width="120px" style="max-width: 600px;">
            <el-form-item label="SMTP服务器">
              <el-input v-model="emailForm.smtpHost" placeholder="如: smtp.example.com" />
            </el-form-item>
            <el-form-item label="端口">
              <el-input-number v-model="emailForm.smtpPort" :min="1" :max="65535" />
            </el-form-item>
            <el-form-item label="发件人邮箱">
              <el-input v-model="emailForm.fromEmail" placeholder="请输入发件人邮箱" />
            </el-form-item>
            <el-form-item label="发件人名称">
              <el-input v-model="emailForm.fromName" placeholder="请输入发件人名称" />
            </el-form-item>
            <el-form-item label="SMTP用户名">
              <el-input v-model="emailForm.username" placeholder="SMTP认证用户名（通常与发件人邮箱一致）" />
            </el-form-item>
            <el-form-item label="授权码/密码">
              <el-input v-model="emailForm.password" type="password" placeholder="请输入授权码或密码" show-password />
            </el-form-item>
            <el-form-item label="开启SMTP认证">
              <el-switch v-model="emailForm.smtpAuth" />
            </el-form-item>
            <el-form-item label="开启STARTTLS">
              <el-switch v-model="emailForm.starttlsEnable" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveEmailSettings">
                保存设置
              </el-button>
              <el-button @click="testEmail">
                测试连接
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="安全设置" name="security">
          <el-form :model="securityForm" label-width="120px" style="max-width: 600px;">
            <el-form-item label="开启注册">
              <el-switch v-model="securityForm.enableRegister" />
            </el-form-item>
            <el-form-item label="开启评论审核">
              <el-switch v-model="securityForm.enableCommentAudit" />
            </el-form-item>
            <el-form-item label="JWT密钥">
              <el-input v-model="securityForm.jwtSecret" type="password" placeholder="JWT签名密钥（留空则使用默认）" show-password />
            </el-form-item>
            <el-form-item label="Token过期时间">
              <el-input-number v-model="securityForm.tokenExpire" :min="1" :max="168">
                <template #suffix>小时</template>
              </el-input-number>
            </el-form-item>
            <el-form-item label="登录失败限制">
              <el-input-number v-model="securityForm.loginFailLimit" :min="1" :max="20">
                <template #suffix>次</template>
              </el-input-number>
            </el-form-item>
            <el-form-item label="IP白名单">
              <el-input 
                v-model="securityForm.ipWhiteList" 
                type="textarea" 
                :rows="2" 
                placeholder="多个IP用逗号分隔，留空则不限制" 
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSecuritySettings">
                保存设置
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="关于系统" name="about">
          <div class="about-system">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="系统名称">CMS博客系统</el-descriptions-item>
              <el-descriptions-item label="系统版本">1.0.0</el-descriptions-item>
              <el-descriptions-item label="前端框架">Vue 3 + Element Plus</el-descriptions-item>
              <el-descriptions-item label="后端框架">Spring Boot 3</el-descriptions-item>
              <el-descriptions-item label="数据库">SQLite</el-descriptions-item>
              <el-descriptions-item label="ORM框架">MyBatis-Plus</el-descriptions-item>
              <el-descriptions-item label="Markdown编辑器">md-editor-v3</el-descriptions-item>
              <el-descriptions-item label="全文搜索">FTS5</el-descriptions-item>
              <el-descriptions-item label="版权所有">© 2024 CMS博客系统</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  getBasicSettings, 
  saveBasicSettings as saveBasicSettingsAPI,
  getEmailSettings,
  saveEmailSettings as saveEmailSettingsAPI,
  getSecuritySettings,
  saveSecuritySettings as saveSecuritySettingsAPI
} from '@/api/siteConfig'
import { uploadImage } from '@/api/upload'

const activeTab = ref('basic')
const loading = ref(false)
const saving = ref(false)

const basicForm = reactive({
  siteName: 'CMS博客系统',
  siteDescription: '',
  siteLogo: '',
  icp: '',
  copyright: '',
  pageSize: 10,
  enableComment: true
})

const emailForm = reactive({
  smtpHost: '',
  smtpPort: 587,
  fromEmail: '',
  fromName: '',
  username: '',
  password: '',
  smtpAuth: true,
  starttlsEnable: true
})

const securityForm = reactive({
  enableRegister: true,
  enableCommentAudit: false,
  jwtSecret: '',
  tokenExpire: 24,
  loginFailLimit: 5,
  ipWhiteList: ''
})

const fetchBasicSettings = async () => {
  try {
    const res = await getBasicSettings()
    if (res.code === 200 && res.data) {
      Object.assign(basicForm, res.data)
    }
  } catch (error) {
    console.error('获取基本设置失败:', error)
  }
}

const fetchEmailSettings = async () => {
  try {
    const res = await getEmailSettings()
    if (res.code === 200 && res.data) {
      Object.assign(emailForm, res.data)
    }
  } catch (error) {
    console.error('获取邮箱设置失败:', error)
  }
}

const fetchSecuritySettings = async () => {
  try {
    const res = await getSecuritySettings()
    if (res.code === 200 && res.data) {
      Object.assign(securityForm, res.data)
    }
  } catch (error) {
    console.error('获取安全设置失败:', error)
  }
}

const saveBasicSettings = async () => {
  saving.value = true
  try {
    const res = await saveBasicSettingsAPI(basicForm)
    if (res.code === 200) {
      ElMessage.success('基本设置保存成功')
    }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saving.value = false
  }
}

const handleLogoUpload = async (options) => {
  try {
    const res = await uploadImage(options.file)
    if (res.code === 200) {
      basicForm.siteLogo = res.data
      ElMessage.success('Logo上传成功')
    }
  } catch (error) {
    console.error('Logo上传失败:', error)
  }
}

const saveEmailSettings = async () => {
  saving.value = true
  try {
    const res = await saveEmailSettingsAPI(emailForm)
    if (res.code === 200) {
      ElMessage.success('邮箱设置保存成功')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const testEmail = () => {
  ElMessage.info('测试邮件发送功能开发中')
}

const saveSecuritySettings = async () => {
  saving.value = true
  try {
    const res = await saveSecuritySettingsAPI(securityForm)
    if (res.code === 200) {
      ElMessage.success('安全设置保存成功')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

watch(activeTab, (newTab) => {
  if (newTab === 'email') {
    fetchEmailSettings()
  } else if (newTab === 'security') {
    fetchSecuritySettings()
  }
})

onMounted(() => {
  fetchBasicSettings()
})
</script>

<style scoped>
.settings-container {
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-uploader {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.logo-uploader:hover {
  border-color: #409eff;
}

.logo-preview {
  width: 100%;
  height: 100%;
}

.logo-preview img {
  width: 100%;
  height: 100%;
  object-fit: contain;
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
  font-size: 32px;
  margin-bottom: 8px;
}

.about-system {
  padding: 20px 0;
}

@media (max-width: 768px) {
  .settings-container {
    padding: 0;
  }
}
</style>
