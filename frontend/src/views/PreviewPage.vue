<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import api from '../utils/api'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const generating = ref(false)
const saving = ref(false)
const resumeData = ref(null)
const generatedContent = ref('')
const versions = ref([])
const showVersions = ref(false)

onMounted(async () => {
  const id = route.params.id
  if (id) {
    try {
      const res = await api.get(`/resume/${id}`)
      resumeData.value = res.data
      generatedContent.value = res.data.content || '点击"生成简历"按钮，AI将为你生成专业简历内容'
      await loadVersions()
    } catch (e) {
      ElMessage.error('获取简历数据失败')
    }
  }
  loading.value = false
})

async function loadVersions() {
  if (!resumeData.value?.id) return
  try {
    const res = await api.get(`/resume/${resumeData.value.id}/versions`)
    versions.value = res.data || []
  } catch (e) {
    // ignore
  }
}

async function handleRegenerate() {
  generating.value = true
  try {
    const res = await api.post('/resume/generate', { id: resumeData.value.id })
    generatedContent.value = res.data
    ElMessage.success('生成成功')
  } catch (e) {
    // 错误由 api 拦截器统一处理
  } finally {
    generating.value = false
  }
}

async function handleSaveVersion() {
  if (!resumeData.value?.content) {
    ElMessage.warning('请先生成简历内容')
    return
  }
  try {
    const { value } = await ElMessageBox.prompt('为当前版本命名', '保存版本', {
      confirmButtonText: '保存',
      cancelButtonText: '取消',
      inputValue: resumeData.value.targetPosition
        ? `${resumeData.value.targetPosition} - ${new Date().toLocaleDateString('zh-CN')}`
        : '',
      inputPlaceholder: '如：Java 后端 - 阿里云'
    })
    if (value !== null) {
      saving.value = true
      await api.post(`/resume/${resumeData.value.id}/version`, { versionName: value })
      ElMessage.success('版本已保存')
      await loadVersions()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}

async function handleRestore(versionId) {
  try {
    await ElMessageBox.confirm('确定恢复到此版本？当前内容将被替换。', '确认恢复', {
      confirmButtonText: '恢复',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.post(`/resume/version/${versionId}/restore`)
    const res = await api.get(`/resume/${resumeData.value.id}`)
    resumeData.value = res.data
    generatedContent.value = res.data.content || ''
    ElMessage.success('已恢复')
    showVersions.value = false
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('恢复失败')
    }
  }
}

async function handleDeleteVersion(versionId) {
  try {
    await ElMessageBox.confirm('确定删除此版本？', '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.delete(`/resume/version/${versionId}`)
    ElMessage.success('已删除')
    await loadVersions()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

function handleExport() {
  if (!resumeData.value?.id) return
  window.open(`/api/resume/${resumeData.value.id}/export`, '_blank')
}

function handleCopy() {
  navigator.clipboard.writeText(generatedContent.value).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

function renderMarkdown(text) {
  if (!text) return ''
  const html = marked.parse(text)
  return DOMPurify.sanitize(html)
}
</script>

<template>
  <div class="preview-page page-container">
    <div class="preview-header">
      <div class="header-left">
        <el-button text @click="router.push('/create')">
          <el-icon><ArrowLeft /></el-icon> 返回编辑
        </el-button>
        <h1>简历预览</h1>
      </div>
      <div class="header-actions">
        <el-button @click="router.push(`/agent/${resumeData.id}`)">
          <el-icon><ChatDotRound /></el-icon> Agent 对话
        </el-button>
        <el-button @click="handleRegenerate" :loading="generating">
          <el-icon><Refresh /></el-icon> 重新生成
        </el-button>
        <el-button @click="handleSaveVersion" :loading="saving">
          <el-icon><FolderChecked /></el-icon> 保存版本
        </el-button>
        <el-button @click="showVersions = true" :disabled="versions.length === 0">
          <el-icon><Clock /></el-icon> 版本历史 ({{ versions.length }})
        </el-button>
        <el-button @click="handleCopy">
          <el-icon><CopyDocument /></el-icon> 复制
        </el-button>
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon> 导出 Word
        </el-button>
      </div>
    </div>

    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else class="preview-body">
      <div class="resume-paper">
        <div class="paper-content" v-html="renderMarkdown(generatedContent)"></div>
      </div>

      <div class="preview-tip">
        <el-icon><InfoFilled /></el-icon>
        <span>这是 AI 生成的简历内容。你可以复制后自行排版，或导出为文件。</span>
      </div>
    </div>

    <el-drawer v-model="showVersions" title="版本历史" size="400px">
      <div v-if="versions.length === 0" class="empty-versions">
        <p>暂无保存的版本</p>
      </div>
      <div v-else class="version-list">
        <div v-for="v in versions" :key="v.id" class="version-item">
          <div class="version-info">
            <div class="version-name">{{ v.versionName }}</div>
            <div class="version-meta">
              <span v-if="v.targetPosition">{{ v.targetPosition }}</span>
              <span>{{ new Date(v.createdAt).toLocaleString('zh-CN') }}</span>
            </div>
          </div>
          <div class="version-actions">
            <el-button text size="small" @click="handleRestore(v.id)">恢复</el-button>
            <el-button text size="small" type="danger" @click="handleDeleteVersion(v.id)">删除</el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.preview-page {
  padding: 32px;
  padding-bottom: 80px;
}

.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h1 {
  font-size: 24px;
}

.header-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.loading-state {
  padding: 60px;
}

.preview-body {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.resume-paper {
  width: 100%;
  max-width: 800px;
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  padding: 48px 56px;
}

.paper-content :deep(h2) {
  font-size: 24px;
  margin-bottom: 4px;
  color: var(--text-primary);
}

.paper-content :deep(h3) {
  font-size: 16px;
  color: var(--accent);
  margin-top: 20px;
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid var(--border-light);
}

.paper-content :deep(h4) {
  font-size: 14px;
  margin-top: 12px;
  margin-bottom: 4px;
}

.paper-content :deep(strong) {
  font-weight: 600;
}

.paper-content :deep(ul) {
  padding-left: 20px;
  margin: 4px 0;
}

.paper-content :deep(li) {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-secondary);
}

.paper-content :deep(hr) {
  border: none;
  border-top: 1px solid var(--border-light);
  margin: 16px 0;
}

.paper-content :deep(p) {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-secondary);
}

.preview-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 24px;
  padding: 12px 20px;
  background: var(--accent-light);
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--text-secondary);
}

.empty-versions {
  text-align: center;
  padding: 40px;
  color: var(--text-tertiary);
}

.version-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.version-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
}

.version-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 4px;
}

.version-meta {
  font-size: 12px;
  color: var(--text-tertiary);
  display: flex;
  gap: 12px;
}

.version-actions {
  display: flex;
  gap: 4px;
}
</style>
