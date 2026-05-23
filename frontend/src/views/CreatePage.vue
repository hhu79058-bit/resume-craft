<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../utils/api'

const router = useRouter()
const currentStep = ref(0)
const submitting = ref(false)

const steps = [
  { title: '基本信息', icon: 'User' },
  { title: '教育经历', icon: 'School' },
  { title: '技能栈', icon: 'Cpu' },
  { title: '项目经历', icon: 'FolderOpened' },
  { title: '实习经历', icon: 'OfficeBuilding' },
  { title: '获奖证书', icon: 'Trophy' },
  { title: '目标岗位', icon: 'Aim' }
]

const form = reactive({
  name: '',
  phone: '',
  email: '',
  school: '',
  major: '',
  degree: '',
  graduationYear: '',
  skills: [],
  skillInput: '',
  projects: [
    { name: '', role: '', techStack: '', description: '', result: '' }
  ],
  internships: [
    { company: '', position: '', period: '', description: '' }
  ],
  awards: [],
  awardInput: '',
  targetPosition: '',
  jobDescription: ''
})

const degreeOptions = ['本科', '硕士', '博士', '大专']
const yearOptions = Array.from({ length: 8 }, (_, i) => 2024 + i)

function addSkill() {
  const val = form.skillInput.trim()
  if (val && !form.skills.includes(val)) {
    form.skills.push(val)
  }
  form.skillInput = ''
}

function removeSkill(index) {
  form.skills.splice(index, 1)
}

function addAward() {
  const val = form.awardInput.trim()
  if (val && !form.awards.includes(val)) {
    form.awards.push(val)
  }
  form.awardInput = ''
}

function removeAward(index) {
  form.awards.splice(index, 1)
}

function addProject() {
  form.projects.push({ name: '', role: '', techStack: '', description: '', result: '' })
}

function removeProject(index) {
  if (form.projects.length > 1) {
    form.projects.splice(index, 1)
  }
}

function addInternship() {
  form.internships.push({ company: '', position: '', period: '', description: '' })
}

function removeInternship(index) {
  if (form.internships.length > 1) {
    form.internships.splice(index, 1)
  }
}

function nextStep() {
  if (currentStep.value < steps.length - 1) {
    currentStep.value++
  }
}

function prevStep() {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

async function handleSubmit() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写姓名')
    currentStep.value = 0
    return
  }
  if (!form.targetPosition.trim()) {
    ElMessage.warning('请填写目标岗位')
    currentStep.value = steps.length - 1
    return
  }

  submitting.value = true
  try {
    // Strip UI-only fields
    const { skillInput, awardInput, ...resumeData } = form
    const res = await api.post('/resume/save', resumeData)
    ElMessage.success('保存成功')
    router.push(`/preview/${res.data}`)
  } catch (e) {
    // Error already handled by API interceptor
  } finally {
    submitting.value = false
  }
}

const progress = computed(() => Math.round(((currentStep.value + 1) / steps.length) * 100))
</script>

<template>
  <div class="create-page">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-inner">
        <h2 class="sidebar-title">创建简历</h2>
        <div class="progress-info">
          <span>完成进度</span>
          <span class="progress-pct">{{ progress }}%</span>
        </div>
        <el-progress :percentage="progress" :show-text="false" color="var(--accent)" />

        <nav class="step-nav">
          <div
            v-for="(step, i) in steps"
            :key="i"
            class="step-item"
            :class="{
              active: currentStep === i,
              done: currentStep > i
            }"
            @click="currentStep = i"
          >
            <span class="step-dot">
              <el-icon v-if="currentStep > i"><Check /></el-icon>
              <span v-else>{{ i + 1 }}</span>
            </span>
            <span class="step-label">{{ step.title }}</span>
          </div>
        </nav>
      </div>
    </aside>

    <!-- Form Content -->
    <div class="form-area">
      <div class="form-content">
        <!-- Step 0: Basic Info -->
        <div v-show="currentStep === 0" class="form-section">
          <h2>基本信息</h2>
          <p class="section-desc">填写你的联系方式，方便 HR 联系你</p>
          <el-form label-position="top">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="姓名" required>
                  <el-input v-model="form.name" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号">
                  <el-input v-model="form.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-form>
        </div>

        <!-- Step 1: Education -->
        <div v-show="currentStep === 1" class="form-section">
          <h2>教育经历</h2>
          <p class="section-desc">填写你的学历信息</p>
          <el-form label-position="top">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="学校名称" required>
                  <el-input v-model="form.school" placeholder="请输入学校名称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="专业" required>
                  <el-input v-model="form.major" placeholder="请输入专业" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="学历">
                  <el-select v-model="form.degree" placeholder="选择学历" style="width:100%">
                    <el-option v-for="d in degreeOptions" :key="d" :label="d" :value="d" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="毕业年份">
                  <el-select v-model="form.graduationYear" placeholder="选择年份" style="width:100%">
                    <el-option v-for="y in yearOptions" :key="y" :label="y" :value="y" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>

        <!-- Step 2: Skills -->
        <div v-show="currentStep === 2" class="form-section">
          <h2>技能栈</h2>
          <p class="section-desc">添加你掌握的技术技能</p>
          <div class="skill-input-row">
            <el-input
              v-model="form.skillInput"
              placeholder="输入技能名称，按回车添加"
              @keyup.enter="addSkill"
              style="flex:1"
            />
            <el-button @click="addSkill">添加</el-button>
          </div>
          <div class="skill-tags" v-if="form.skills.length">
            <el-tag
              v-for="(skill, i) in form.skills"
              :key="i"
              closable
              size="large"
              @close="removeSkill(i)"
            >
              {{ skill }}
            </el-tag>
          </div>
          <div v-else class="skill-hint">
            <p>常用技能参考：</p>
            <div class="hint-tags">
              <el-tag
                v-for="s in ['Java', 'Python', 'JavaScript', 'Vue', 'React', 'MySQL', 'Git', 'Docker', 'Spring Boot', 'Linux']"
                :key="s"
                type="info"
                effect="plain"
                style="cursor:pointer"
                @click="form.skillInput = s; addSkill()"
              >
                {{ s }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- Step 3: Projects -->
        <div v-show="currentStep === 3" class="form-section">
          <h2>项目经历</h2>
          <p class="section-desc">描述你参与过的项目，AI 会帮你优化表达</p>
          <div v-for="(proj, i) in form.projects" :key="i" class="repeater-block">
            <div class="repeater-header">
              <span>项目 {{ i + 1 }}</span>
              <el-button
                v-if="form.projects.length > 1"
                text
                type="danger"
                size="small"
                @click="removeProject(i)"
              >
                删除
              </el-button>
            </div>
            <el-form label-position="top">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="项目名称">
                    <el-input v-model="proj.name" placeholder="如：在线商城系统" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="你的角色">
                    <el-input v-model="proj.role" placeholder="如：后端开发" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="技术栈">
                <el-input v-model="proj.techStack" placeholder="如：Spring Boot, MySQL, Redis" />
              </el-form-item>
              <el-form-item label="项目描述">
                <el-input
                  v-model="proj.description"
                  type="textarea"
                  :rows="3"
                  placeholder="简单描述你做了什么，越具体越好"
                />
              </el-form-item>
              <el-form-item label="成果（选填）">
                <el-input v-model="proj.result" placeholder="如：性能提升 30%，用户量达到 1000+" />
              </el-form-item>
            </el-form>
          </div>
          <el-button text @click="addProject">
            <el-icon><Plus /></el-icon> 添加项目
          </el-button>
        </div>

        <!-- Step 4: Internships -->
        <div v-show="currentStep === 4" class="form-section">
          <h2>实习经历</h2>
          <p class="section-desc">有实习经历会加分，没有可以跳过</p>
          <div v-for="(intern, i) in form.internships" :key="i" class="repeater-block">
            <div class="repeater-header">
              <span>实习 {{ i + 1 }}</span>
              <el-button
                v-if="form.internships.length > 1"
                text
                type="danger"
                size="small"
                @click="removeInternship(i)"
              >
                删除
              </el-button>
            </div>
            <el-form label-position="top">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="公司名称">
                    <el-input v-model="intern.company" placeholder="如：字节跳动" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="岗位">
                    <el-input v-model="intern.position" placeholder="如：Java 后端实习生" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-form-item label="实习时间">
                <el-input v-model="intern.period" placeholder="如：2025.07 - 2025.09" />
              </el-form-item>
              <el-form-item label="工作内容">
                <el-input
                  v-model="intern.description"
                  type="textarea"
                  :rows="3"
                  placeholder="描述你的主要工作内容"
                />
              </el-form-item>
            </el-form>
          </div>
          <el-button text @click="addInternship">
            <el-icon><Plus /></el-icon> 添加实习
          </el-button>
        </div>

        <!-- Step 5: Awards -->
        <div v-show="currentStep === 5" class="form-section">
          <h2>获奖证书</h2>
          <p class="section-desc">竞赛获奖、证书、奖学金等，没有可以跳过</p>
          <div class="skill-input-row">
            <el-input
              v-model="form.awardInput"
              placeholder="输入奖项名称，按回车添加"
              @keyup.enter="addAward"
              style="flex:1"
            />
            <el-button @click="addAward">添加</el-button>
          </div>
          <div class="skill-tags" v-if="form.awards.length">
            <el-tag
              v-for="(award, i) in form.awards"
              :key="i"
              closable
              size="large"
              type="warning"
              @close="removeAward(i)"
            >
              {{ award }}
            </el-tag>
          </div>
          <div v-else class="skill-hint">
            <p>常见参考：</p>
            <div class="hint-tags">
              <el-tag
                v-for="a in ['ACM 区域赛银牌', '蓝桥杯省一等奖', '国家奖学金', 'CET-6', '计算机二级']"
                :key="a"
                type="info"
                effect="plain"
                style="cursor:pointer"
                @click="form.awardInput = a; addAward()"
              >
                {{ a }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- Step 6: Target -->
        <div v-show="currentStep === 6" class="form-section">
          <h2>目标岗位</h2>
          <p class="section-desc">告诉 AI 你想投什么岗位，它会针对性优化简历</p>
          <el-form label-position="top">
            <el-form-item label="目标岗位" required>
              <el-input
                v-model="form.targetPosition"
                placeholder="如：Java 后端实习生、前端开发实习生"
              />
            </el-form-item>
            <el-form-item label="岗位 JD（选填）">
              <el-input
                v-model="form.jobDescription"
                type="textarea"
                :rows="5"
                placeholder="粘贴岗位描述，AI 会根据 JD 优化简历重点"
              />
            </el-form-item>
          </el-form>
        </div>

        <!-- Navigation -->
        <div class="form-nav">
          <el-button v-if="currentStep > 0" @click="prevStep">
            <el-icon><ArrowLeft /></el-icon> 上一步
          </el-button>
          <div style="flex:1"></div>
          <el-button v-if="currentStep < steps.length - 1" type="primary" @click="nextStep">
            下一步 <el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button
            v-if="currentStep === steps.length - 1"
            type="primary"
            :loading="submitting"
            @click="handleSubmit"
          >
            生成简历
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.create-page {
  display: flex;
  min-height: calc(100vh - 64px);
}

/* Sidebar */
.sidebar {
  width: 260px;
  flex-shrink: 0;
  background: var(--bg-secondary);
  border-right: 1px solid var(--border-light);
  position: sticky;
  top: 64px;
  height: calc(100vh - 64px);
  overflow-y: auto;
}

.sidebar-inner {
  padding: 32px 24px;
}

.sidebar-title {
  font-size: 18px;
  margin-bottom: 24px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.progress-pct {
  font-weight: 600;
  color: var(--accent);
}

.step-nav {
  margin-top: 28px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.step-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition);
}

.step-item:hover {
  background: var(--bg-tertiary);
}

.step-item.active {
  background: var(--accent-light);
}

.step-item.active .step-dot {
  background: var(--accent);
  color: white;
}

.step-item.done .step-dot {
  background: var(--success);
  color: white;
}

.step-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  flex-shrink: 0;
  transition: all var(--transition);
}

.step-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.step-item.active .step-label {
  color: var(--text-primary);
  font-weight: 600;
}

/* Form Area */
.form-area {
  flex: 1;
  padding: 40px;
  overflow-y: auto;
}

.form-content {
  max-width: 720px;
}

.form-section h2 {
  font-size: 24px;
  margin-bottom: 8px;
}

.section-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 32px;
}

.form-nav {
  display: flex;
  align-items: center;
  padding-top: 32px;
  margin-top: 32px;
  border-top: 1px solid var(--border-light);
}

/* Skill tags */
.skill-input-row {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.skill-hint {
  margin-top: 8px;
}

.skill-hint p {
  font-size: 13px;
  color: var(--text-tertiary);
  margin-bottom: 8px;
}

.hint-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

/* Repeater blocks */
.repeater-block {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  padding: 20px;
  margin-bottom: 16px;
}

.repeater-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: 600;
  font-size: 14px;
  color: var(--text-secondary);
}
</style>
