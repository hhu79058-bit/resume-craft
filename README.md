# AI 简历生成 Agent 系统

面向大学生、应届生和初级求职者的 AI 简历生成工具。用户填写基础信息、教育经历、技能栈、项目经历、实习经历、获奖证书和目标岗位后，系统可以生成岗位导向的中文简历内容，并支持 Markdown 预览、历史记录、版本管理、Agent 对话和 Word 导出。

## 功能

- 结构化简历信息填写
- AI 简历内容生成
- Markdown 简历预览
- 历史简历列表
- 简历版本保存、查询、恢复和删除
- Agent 对话式追问与优化
- Word 文档导出

## 技术栈

- 前端：Vue 3、Vite、Element Plus、Axios、Marked、DOMPurify
- 后端：Java 17、Spring Boot 3.5、MyBatis Plus、MySQL、Maven
- AI：后端统一封装 OpenAI 风格 Chat Completions 接口
- 导出：Apache POI

## 本地运行

### 1. 初始化数据库

创建 MySQL 数据库：

```sql
CREATE DATABASE resume_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行表结构和示例数据：

```bash
mysql -u root -p resume_db < backend/src/main/resources/schema.sql
mysql -u root -p resume_db < backend/src/main/resources/data.sql
```

### 2. 启动后端

配置环境变量：

```bash
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
AI_API_URL=https://token-plan-cn.xiaomimimo.com/v1
AI_API_KEY=your_ai_api_key
```

启动服务：

```bash
cd backend
./mvnw spring-boot:run
```

后端默认运行在 `http://localhost:8080`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，并通过 Vite 代理访问后端 `/api`。

## 安全说明

- 不要把真实 `AI_API_KEY`、数据库密码或服务器凭据提交到 GitHub。
- 前端不直接调用 AI API，所有模型调用统一由后端封装。
- AI 生成 Prompt 中约束不编造学历、公司、项目成果、奖项和具体数据。

