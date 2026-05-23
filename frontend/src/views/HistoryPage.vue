<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'

const router = useRouter()
const resumes = ref([])
const loading = ref(false)

function formatDate(date) {
  if (!date) return ''
  if (typeof date === 'string') return date.slice(0, 16).replace('T', ' ')
  return ''
}

async function loadHistory() {
  loading.value = true
  try {
    const res = await api.get('/resume/list')
    resumes.value = res.data || []
  } catch (e) {
    // error already handled by api interceptor
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadHistory()
})
</script>

<template>
  <div class="history-page page-container">
    <div class="page-header">
      <h1>历史简历</h1>
      <p>查看和管理你之前创建的简历</p>
    </div>

    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="3" animated />
    </div>

    <div v-else-if="resumes.length === 0" class="empty-state">
      <div class="empty-icon">&#128196;</div>
      <h3>还没有简历</h3>
      <p>创建你的第一份 AI 简历吧</p>
      <el-button type="primary" @click="router.push('/create')">
        创建简历
      </el-button>
    </div>

    <div v-else class="resume-list">
      <div
        v-for="item in resumes"
        :key="item.id"
        class="resume-card"
        @click="router.push(`/preview/${item.id}`)"
      >
        <div class="card-content">
          <h3>{{ item.name || '未命名简历' }}</h3>
          <p class="card-target">目标岗位：{{ item.targetPosition || '未设置' }}</p>
          <p class="card-time">{{ formatDate(item.createdAt) }}</p>
        </div>
        <el-icon class="card-arrow"><ArrowRight /></el-icon>
      </div>
    </div>
  </div>
</template>

<style scoped>
.history-page {
  padding: 48px 32px 80px;
}

.page-header {
  margin-bottom: 40px;
}

.page-header h1 {
  font-size: 28px;
  margin-bottom: 8px;
}

.page-header p {
  color: var(--text-secondary);
  font-size: 15px;
}

.empty-state {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.4;
}

.empty-state h3 {
  font-family: var(--font-sans);
  font-size: 18px;
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--text-secondary);
  margin-bottom: 24px;
}

.resume-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.resume-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 20px 24px;
  cursor: pointer;
  transition: all var(--transition);
}

.resume-card:hover {
  border-color: var(--accent);
  box-shadow: var(--shadow-sm);
}

.card-content h3 {
  font-family: var(--font-sans);
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.card-target {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 2px;
}

.card-time {
  font-size: 12px;
  color: var(--text-tertiary);
}

.card-arrow {
  color: var(--text-tertiary);
}
</style>
