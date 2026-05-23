<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import api from '../utils/api'

const route = useRoute()
const router = useRouter()
const resumeId = route.params.resumeId ? Number(route.params.resumeId) : null

const messages = ref([])
const inputMessage = ref('')
const sending = ref(false)
const loadingHistory = ref(true)
const resumeData = ref(null)
const sessionId = ref(null)

onMounted(async () => {
  if (!resumeId) {
    ElMessage.warning('请先选择一份简历')
    router.push('/history')
    return
  }
  try {
    const res = await api.get(`/resume/${resumeId}`)
    resumeData.value = res.data
  } catch (e) {
    ElMessage.error('获取简历失败')
    return
  }

  try {
    const res = await api.get(`/agent/session/${resumeId}`)
    sessionId.value = res.data

    const historyRes = await api.get(`/agent/history/${sessionId.value}`)
    if (historyRes.data && historyRes.data.length > 0) {
      messages.value = historyRes.data.map(m => ({
        role: m.role,
        content: m.content
      }))
    } else {
      messages.value = [{
        role: 'assistant',
        content: `你好！我是你的简历优化 Agent。\n\n我看到你正在准备 **${resumeData.value.targetPosition || '简历'}** 方向的简历。\n\n你可以告诉我：\n- 你的项目经历细节\n- 你的实习经历\n- 你想投递的岗位 JD\n- 或者任何关于简历的问题\n\n我会帮你优化表达，让简历更专业！`
      }]
    }
  } catch (e) {
    ElMessage.error('初始化会话失败')
  }
  loadingHistory.value = false
  scrollToBottom()
})

async function sendMessage() {
  const text = inputMessage.value.trim()
  if (!text || sending.value) return

  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''
  sending.value = true
  scrollToBottom()

  try {
    const res = await api.post('/agent/chat', {
      resumeId: String(resumeId),
      message: text
    })
    const data = res.data

    messages.value.push({ role: 'assistant', content: data.reply })

    if (data.updated) {
      const freshRes = await api.get(`/resume/${resumeId}`)
      resumeData.value = freshRes.data
      ElMessage.success('简历已更新')
    }

    if (data.generated) {
      ElMessage.success('简历已生成')
      setTimeout(() => {
        router.push(`/preview/${resumeId}`)
      }, 1500)
    }
  } catch (e) {
    messages.value.push({
      role: 'assistant',
      content: '抱歉，处理消息时出错了，请重试。'
    })
  } finally {
    sending.value = false
    scrollToBottom()
  }
}

function scrollToBottom() {
  nextTick(() => {
    const container = document.querySelector('.chat-messages')
    if (container) {
      container.scrollTop = container.scrollHeight
    }
  })
}

function renderMarkdown(text) {
  if (!text) return ''
  return DOMPurify.sanitize(marked.parse(text))
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}
</script>

<template>
  <div class="agent-page">
    <div class="chat-panel">
      <div class="chat-header">
        <el-button text @click="router.push(`/preview/${resumeId}`)">
          <el-icon><ArrowLeft /></el-icon> 返回预览
        </el-button>
        <h2>简历 Agent</h2>
      </div>

      <div class="chat-messages">
        <div v-if="loadingHistory" class="loading-state">
          <el-skeleton :rows="3" animated />
        </div>
        <template v-else>
          <div
            v-for="(msg, i) in messages"
            :key="i"
            class="message"
            :class="msg.role"
          >
            <div class="message-avatar">
              <span v-if="msg.role === 'user'">你</span>
              <span v-else>AI</span>
            </div>
            <div class="message-content" v-html="renderMarkdown(msg.content)"></div>
          </div>
        </template>
        <div v-if="sending" class="message assistant">
          <div class="message-avatar"><span>AI</span></div>
          <div class="message-content thinking">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
          </div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="输入消息... (Enter 发送, Shift+Enter 换行)"
          :disabled="sending"
          @keydown="handleKeydown"
        />
        <el-button
          type="primary"
          :loading="sending"
          :disabled="!inputMessage.trim()"
          @click="sendMessage"
        >
          发送
        </el-button>
      </div>
    </div>

    <div class="preview-panel">
      <div class="preview-header">
        <h3>简历预览</h3>
        <el-button size="small" @click="router.push(`/preview/${resumeId}`)">
          全屏预览
        </el-button>
      </div>
      <div class="preview-content" v-if="resumeData">
        <div class="resume-section" v-if="resumeData.content">
          <div v-html="renderMarkdown(resumeData.content)"></div>
        </div>
        <div v-else class="empty-preview">
          <el-icon size="48"><Document /></el-icon>
          <p>暂无生成内容</p>
          <p class="hint">与 Agent 对话完善信息后，可生成简历</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.agent-page {
  display: flex;
  height: calc(100vh - 64px);
}

.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--border-light);
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-light);
}

.chat-header h2 {
  font-size: 18px;
  font-weight: 600;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 85%;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  flex-shrink: 0;
}

.message.assistant .message-avatar {
  background: var(--accent);
  color: white;
}

.message.user .message-avatar {
  background: var(--bg-tertiary);
  color: var(--text-secondary);
}

.message-content {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.7;
}

.message.user .message-content {
  background: var(--accent);
  color: white;
  border-color: var(--accent);
}

.message-content :deep(p) {
  margin: 4px 0;
}

.message-content :deep(ul) {
  padding-left: 16px;
  margin: 4px 0;
}

.message-content :deep(strong) {
  font-weight: 600;
}

.thinking {
  display: flex;
  gap: 4px;
  padding: 16px 20px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--text-tertiary);
  animation: bounce 1.4s ease-in-out infinite;
}

.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-6px); }
}

.chat-input {
  padding: 16px 24px;
  border-top: 1px solid var(--border-light);
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input .el-textarea {
  flex: 1;
}

.preview-panel {
  width: 420px;
  display: flex;
  flex-direction: column;
  background: var(--bg-secondary);
}

.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
}

.preview-header h3 {
  font-size: 16px;
  font-weight: 600;
}

.preview-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.resume-section {
  background: white;
  border-radius: var(--radius-md);
  padding: 24px;
  box-shadow: var(--shadow-sm);
  font-size: 13px;
  line-height: 1.7;
}

.resume-section :deep(h2) {
  font-size: 18px;
  margin-bottom: 4px;
}

.resume-section :deep(h3) {
  font-size: 14px;
  color: var(--accent);
  margin-top: 16px;
  margin-bottom: 6px;
  padding-bottom: 4px;
  border-bottom: 1px solid var(--border-light);
}

.resume-section :deep(li) {
  font-size: 13px;
  line-height: 1.7;
}

.empty-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: var(--text-tertiary);
  text-align: center;
}

.empty-preview p {
  margin-top: 12px;
}

.empty-preview .hint {
  font-size: 13px;
  margin-top: 4px;
}
</style>
