package com.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resume.entity.ChatMessage;
import com.resume.entity.ChatSession;
import com.resume.entity.KnowledgeResume;
import com.resume.entity.Resume;
import com.resume.mapper.ChatMessageMapper;
import com.resume.mapper.ChatSessionMapper;
import com.resume.service.AgentService;
import com.resume.service.AiService;
import com.resume.service.KnowledgeService;
import com.resume.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AgentServiceImpl implements AgentService {

    @Autowired
    private ChatSessionMapper sessionMapper;

    @Autowired
    private ChatMessageMapper messageMapper;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private AiService aiService;

    @Autowired
    private KnowledgeService knowledgeService;

    private static final int MAX_HISTORY = 20;

    @Override
    public Long getOrCreateSession(Long resumeId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getResumeId, resumeId)
               .orderByDesc(ChatSession::getCreatedAt)
               .last("LIMIT 1");
        ChatSession existing = sessionMapper.selectOne(wrapper);
        if (existing != null) {
            return existing.getId();
        }
        ChatSession session = new ChatSession();
        session.setResumeId(resumeId);
        sessionMapper.insert(session);
        return session.getId();
    }

    @Override
    public Map<String, Object> chat(Long resumeId, String userMessage) {
        Long sessionId = getOrCreateSession(resumeId);

        // Save user message
        ChatMessage userMsg = new ChatMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        messageMapper.insert(userMsg);

        // Build context
        String systemPrompt = buildSystemPrompt(resumeId);
        List<ChatMessage> history = getHistory(sessionId);

        StringBuilder fullPrompt = new StringBuilder(systemPrompt);
        fullPrompt.append("\n\n【对话历史】\n");
        for (ChatMessage msg : history) {
            String roleLabel = "user".equals(msg.getRole()) ? "用户" : "Agent";
            fullPrompt.append(roleLabel).append(": ").append(msg.getContent()).append("\n");
        }
        fullPrompt.append("\n请回复用户。如果需要更新简历字段，在回复末尾附加 [UPDATE:{\"字段名\":\"新值\"}] 标记。如果用户要求生成简历，在回复末尾附加 [GENERATE] 标记。");

        // Call AI
        String aiReply = aiService.chat(fullPrompt.toString());

        // Parse structured markers
        boolean updated = false;
        boolean generated = false;

        Pattern updatePattern = Pattern.compile("\\[UPDATE:\\{([^}]+)\\}\\]");
        Matcher updateMatcher = updatePattern.matcher(aiReply);
        while (updateMatcher.find()) {
            String jsonStr = "{" + updateMatcher.group(1) + "}";
            applyUpdate(resumeId, jsonStr);
            updated = true;
        }
        aiReply = aiReply.replaceAll("\\[UPDATE:\\{[^}]+\\}\\]", "").trim();

        if (aiReply.contains("[GENERATE]")) {
            generated = true;
            aiReply = aiReply.replace("[GENERATE]", "").trim();
            resumeService.generate(resumeId);
        }

        // Save agent reply
        ChatMessage agentMsg = new ChatMessage();
        agentMsg.setSessionId(sessionId);
        agentMsg.setRole("assistant");
        agentMsg.setContent(aiReply);
        messageMapper.insert(agentMsg);

        Map<String, Object> result = new HashMap<>();
        result.put("reply", aiReply);
        result.put("sessionId", sessionId);
        result.put("updated", updated);
        result.put("generated", generated);
        return result;
    }

    @Override
    public List<ChatMessage> getHistory(Long sessionId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
               .orderByAsc(ChatMessage::getCreatedAt)
               .last("LIMIT " + MAX_HISTORY);
        return messageMapper.selectList(wrapper);
    }

    private String buildSystemPrompt(Long resumeId) {
        Resume resume = resumeService.getById(resumeId);
        if (resume == null) {
            return "你是一个简历优化助手。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("你是一个专业的简历优化 Agent。你的职责是帮助用户完善简历信息并优化表达。\n\n");

        sb.append("当前简历状态：\n");
        sb.append("- 姓名: ").append(resume.getName() != null ? resume.getName() : "未填写").append("\n");
        sb.append("- 目标岗位: ").append(resume.getTargetPosition() != null ? resume.getTargetPosition() : "未填写").append("\n");
        sb.append("- 学校: ").append(resume.getSchool() != null ? resume.getSchool() : "未填写").append("\n");
        sb.append("- 专业: ").append(resume.getMajor() != null ? resume.getMajor() : "未填写").append("\n");
        sb.append("- 技能: ");
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            sb.append(String.join("、", resume.getSkills()));
        } else {
            sb.append("未填写");
        }
        sb.append("\n");

        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            sb.append("- 项目经历: 共").append(resume.getProjects().size()).append("个\n");
            for (Resume.Project p : resume.getProjects()) {
                sb.append("  * ").append(p.getName() != null ? p.getName() : "未命名");
                if (p.getDescription() != null) sb.append(" - ").append(p.getDescription());
                sb.append("\n");
            }
        } else {
            sb.append("- 项目经历: 未填写\n");
        }

        if (resume.getInternships() != null && !resume.getInternships().isEmpty()) {
            sb.append("- 实习经历: 共").append(resume.getInternships().size()).append("个\n");
        } else {
            sb.append("- 实习经历: 未填写\n");
        }

        // Knowledge base retrieval
        List<KnowledgeResume> examples = knowledgeService.searchResumeExamples(resume.getTargetPosition());
        if (examples != null && !examples.isEmpty()) {
            sb.append("\n【参考范例】\n");
            for (int i = 0; i < examples.size(); i++) {
                sb.append("---范例").append(i + 1).append(": ").append(examples.get(i).getTitle()).append("---\n");
                sb.append(examples.get(i).getContent()).append("\n\n");
            }
        }

        sb.append("\n你的行为规则：\n");
        sb.append("1. 主动识别简历中信息不足的模块，有针对性地追问\n");
        sb.append("2. 追问时一次只问一个问题\n");
        sb.append("3. 根据用户回答优化简历表达，使用正式、简洁的中文简历语言\n");
        sb.append("4. 不要编造用户未提供的信息\n");
        sb.append("5. 当用户要求修改某个模块时，精准定位并给出修改建议\n");
        sb.append("6. 收集到足够信息后，主动提示用户可以生成简历\n");
        sb.append("7. 如果用户粘贴了 JD，分析岗位要求并建议简历应突出的重点\n\n");

        sb.append("你可以执行的操作：\n");
        sb.append("- 更新简历字段：在回复末尾附加 [UPDATE:{\"字段名\":\"新值\"}] 标记\n");
        sb.append("  可更新字段: name, phone, email, school, major, degree, graduationYear, targetPosition, jobDescription\n");
        sb.append("  更新技能: [UPDATE:{\"skills\":[\"Java\",\"Spring Boot\"]}]\n");
        sb.append("  更新项目: [UPDATE:{\"projects\":[{\"name\":\"项目名\",\"role\":\"角色\",\"techStack\":\"技术栈\",\"description\":\"描述\",\"result\":\"成果\"}]}]\n");
        sb.append("  更新实习: [UPDATE:{\"internships\":[{\"company\":\"公司\",\"position\":\"岗位\",\"period\":\"时间\",\"description\":\"描述\"}]}]\n");
        sb.append("  更新获奖: [UPDATE:{\"awards\":[\"奖项1\",\"奖项2\"]}]\n");
        sb.append("- 生成简历：在回复末尾附加 [GENERATE] 标记\n");

        return sb.toString();
    }

    private void applyUpdate(Long resumeId, String jsonStr) {
        Resume resume = resumeService.getById(resumeId);
        if (resume == null) return;

        // Parse simple string fields
        Pattern fieldPattern = Pattern.compile("\"(\\w+)\":\\s*\"([^\"]*)\"");
        Matcher m = fieldPattern.matcher(jsonStr);
        while (m.find()) {
            String field = m.group(1);
            String value = m.group(2);
            switch (field) {
                case "name": resume.setName(value); break;
                case "phone": resume.setPhone(value); break;
                case "email": resume.setEmail(value); break;
                case "school": resume.setSchool(value); break;
                case "major": resume.setMajor(value); break;
                case "degree": resume.setDegree(value); break;
                case "graduationYear": resume.setGraduationYear(value); break;
                case "targetPosition": resume.setTargetPosition(value); break;
                case "jobDescription": resume.setJobDescription(value); break;
            }
        }

        // Parse array fields (skills, awards)
        Pattern arrayPattern = Pattern.compile("\"(skills|awards)\":\\s*\\[([^\\]]*)\\]");
        Matcher am = arrayPattern.matcher(jsonStr);
        while (am.find()) {
            String field = am.group(1);
            String arrayContent = am.group(2);
            String[] items = arrayContent.replace("\"", "").split(",");
            List<String> list = List.of(items);
            if ("skills".equals(field)) resume.setSkills(list);
            if ("awards".equals(field)) resume.setAwards(list);
        }

        // Parse projects
        Pattern projectPattern = Pattern.compile("\"projects\":\\s*\\[(\\{[^}]+\\})\\]");
        Matcher pm = projectPattern.matcher(jsonStr);
        while (pm.find()) {
            String objStr = pm.group(1);
            Resume.Project project = new Resume.Project();
            Pattern pf = Pattern.compile("\"(\\w+)\":\\s*\"([^\"]*)\"");
            Matcher pfm = pf.matcher(objStr);
            while (pfm.find()) {
                String f = pfm.group(1);
                String v = pfm.group(2);
                switch (f) {
                    case "name": project.setName(v); break;
                    case "role": project.setRole(v); break;
                    case "techStack": project.setTechStack(v); break;
                    case "description": project.setDescription(v); break;
                    case "result": project.setResult(v); break;
                }
            }
            resume.setProjects(List.of(project));
        }

        // Parse internships
        Pattern internshipPattern = Pattern.compile("\"internships\":\\s*\\[(\\{[^}]+\\})\\]");
        Matcher im = internshipPattern.matcher(jsonStr);
        while (im.find()) {
            String objStr = im.group(1);
            Resume.Internship internship = new Resume.Internship();
            Pattern pf = Pattern.compile("\"(\\w+)\":\\s*\"([^\"]*)\"");
            Matcher pfm = pf.matcher(objStr);
            while (pfm.find()) {
                String f = pfm.group(1);
                String v = pfm.group(2);
                switch (f) {
                    case "company": internship.setCompany(v); break;
                    case "position": internship.setPosition(v); break;
                    case "period": internship.setPeriod(v); break;
                    case "description": internship.setDescription(v); break;
                }
            }
            resume.setInternships(List.of(internship));
        }

        resumeService.saveResume(resume);
    }
}
