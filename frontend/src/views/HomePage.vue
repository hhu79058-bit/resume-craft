<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const features = [
  {
    icon: '&#9998;',
    title: '结构化填写',
    desc: '分模块录入信息，不再面对空白页发呆'
  },
  {
    icon: '&#9733;',
    title: 'AI 智能优化',
    desc: '把你的经历翻译成专业的简历语言'
  },
  {
    icon: '&#9745;',
    title: '岗位匹配',
    desc: '根据目标岗位调整简历侧重点'
  },
  {
    icon: '&#128172;',
    title: '对话式 Agent',
    desc: '和 AI 对话，它会主动追问并帮你优化简历'
  }
]

const steps = [
  { num: '01', title: '填写信息', desc: '录入教育、技能、项目和实习经历' },
  { num: '02', title: 'AI Agent 引导', desc: '和 AI 对话，它会帮你追问细节、优化表达' },
  { num: '03', title: '预览导出', desc: '检查效果，一键下载简历文件' }
]
</script>

<template>
  <div class="home-page">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg"></div>
      <div class="hero-content page-container">
        <div class="hero-text">
          <p class="hero-tag">AI Resume Generator</p>
          <h1 class="hero-title">
            把你的经历<br>
            <span class="highlight">写成专业简历</span>
          </h1>
          <p class="hero-desc">
            你知道自己做过什么，但不知道怎么写成简历语言。<br>
            输入你的经历，AI 帮你整理成一份可以投递的简历。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="router.push('/create')">
              开始创建简历
              <el-icon class="el-icon--right"><ArrowRight /></el-icon>
            </el-button>
            <el-button size="large" @click="router.push('/history')">
              查看历史简历
            </el-button>
          </div>
        </div>
        <div class="hero-visual">
          <div class="resume-mock">
            <div class="mock-header">
              <div class="mock-avatar"></div>
              <div class="mock-lines">
                <div class="mock-line w80"></div>
                <div class="mock-line w60"></div>
              </div>
            </div>
            <div class="mock-section" v-for="i in 3" :key="i">
              <div class="mock-line w40 section-title"></div>
              <div class="mock-line w90"></div>
              <div class="mock-line w75"></div>
              <div class="mock-line w85"></div>
            </div>
            <div class="mock-badge">
              <span>AI 生成中...</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Features -->
    <section class="features-section page-container">
      <div class="section-header">
        <h2>核心能力</h2>
        <p>专注于做好一件事：帮你写出专业简历</p>
      </div>
      <div class="features-grid">
        <div
          v-for="(f, i) in features"
          :key="i"
          class="feature-card"
          :style="{ animationDelay: `${i * 0.1}s` }"
        >
          <div class="feature-icon" v-html="f.icon"></div>
          <h3>{{ f.title }}</h3>
          <p>{{ f.desc }}</p>
        </div>
      </div>
    </section>

    <!-- Steps -->
    <section class="steps-section">
      <div class="page-container">
        <div class="section-header">
          <h2>三步完成简历</h2>
          <p>从输入到导出，全程不超过 5 分钟</p>
        </div>
        <div class="steps-grid">
          <div v-for="(s, i) in steps" :key="i" class="step-card">
            <span class="step-num">{{ s.num }}</span>
            <h3>{{ s.title }}</h3>
            <p>{{ s.desc }}</p>
            <div v-if="i < steps.length - 1" class="step-connector">&#8594;</div>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA -->
    <section class="cta-section page-container">
      <div class="cta-card">
        <h2>准备好了吗？</h2>
        <p>现在就开始创建你的第一份 AI 简历</p>
        <el-button type="primary" size="large" @click="router.push('/create')">
          立即开始
        </el-button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-page {
  overflow: hidden;
}

/* Hero */
.hero {
  position: relative;
  padding: 80px 0 100px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 20% 50%, var(--accent-light) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 20%, rgba(196, 154, 108, 0.08) 0%, transparent 40%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  display: flex;
  align-items: center;
  gap: 80px;
}

.hero-text {
  flex: 1;
}

.hero-tag {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: var(--accent);
  margin-bottom: 20px;
}

.hero-title {
  font-size: 48px;
  line-height: 1.2;
  margin-bottom: 24px;
  font-weight: 700;
}

.hero-title .highlight {
  color: var(--accent);
}

.hero-desc {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-secondary);
  margin-bottom: 40px;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-visual {
  flex-shrink: 0;
  width: 360px;
}

/* Resume Mock */
.resume-mock {
  position: relative;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 32px;
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--border);
}

.mock-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-light);
}

.mock-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--accent-light);
  flex-shrink: 0;
}

.mock-lines {
  flex: 1;
}

.mock-line {
  height: 10px;
  background: var(--bg-tertiary);
  border-radius: 4px;
  margin-bottom: 8px;
}

.mock-line:last-child {
  margin-bottom: 0;
}

.w80 { width: 80%; }
.w75 { width: 75%; }
.w60 { width: 60%; }
.w85 { width: 85%; }
.w90 { width: 90%; }
.w40 { width: 40%; }

.mock-section {
  margin-bottom: 20px;
}

.mock-section .section-title {
  height: 12px;
  background: var(--accent-light);
  margin-bottom: 12px;
}

.mock-badge {
  position: absolute;
  bottom: -12px;
  right: 24px;
  background: var(--accent);
  color: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

/* Features */
.features-section {
  padding: 80px 0;
}

.section-header {
  text-align: center;
  margin-bottom: 48px;
}

.section-header h2 {
  font-size: 32px;
  margin-bottom: 12px;
}

.section-header p {
  font-size: 15px;
  color: var(--text-secondary);
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 32px 24px;
  text-align: center;
  transition: all var(--transition);
  animation: fadeSlideUp 0.5s ease both;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--accent);
}

@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.feature-icon {
  font-size: 28px;
  margin-bottom: 16px;
  color: var(--accent);
}

.feature-card h3 {
  font-family: var(--font-sans);
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.feature-card p {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
}

/* Steps */
.steps-section {
  padding: 80px 0;
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
  border-bottom: 1px solid var(--border-light);
}

.steps-grid {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  gap: 40px;
}

.step-card {
  position: relative;
  text-align: center;
  flex: 1;
  max-width: 280px;
}

.step-num {
  display: inline-block;
  font-family: var(--font-sans);
  font-size: 48px;
  font-weight: 700;
  color: var(--accent-light);
  line-height: 1;
  margin-bottom: 16px;
}

.step-card h3 {
  font-family: var(--font-sans);
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.step-card p {
  font-size: 14px;
  color: var(--text-secondary);
}

.step-connector {
  position: absolute;
  right: -32px;
  top: 24px;
  font-size: 24px;
  color: var(--text-tertiary);
}

/* CTA */
.cta-section {
  padding: 80px 0;
}

.cta-card {
  text-align: center;
  padding: 64px 40px;
  background:
    radial-gradient(ellipse at center, var(--accent-light) 0%, transparent 70%);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
}

.cta-card h2 {
  font-size: 28px;
  margin-bottom: 12px;
}

.cta-card p {
  font-size: 15px;
  color: var(--text-secondary);
  margin-bottom: 32px;
}
</style>
