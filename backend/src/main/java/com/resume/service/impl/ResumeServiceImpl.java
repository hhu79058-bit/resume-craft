package com.resume.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.resume.entity.Resume;
import com.resume.mapper.ResumeMapper;
import com.resume.entity.KnowledgeJd;
import com.resume.entity.KnowledgeResume;
import com.resume.service.AiService;
import com.resume.service.KnowledgeService;
import com.resume.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    @Override
    public Long saveResume(Resume resume) {
        if (resume.getId() == null) {
            // 新增
            super.save(resume);
        } else {
            // 更新
            updateById(resume);
        }
        return resume.getId();
    }

    @Override
    public Resume getById(Long id) {
        return super.getById(id);
    }

    @Override
    public List<Resume> list() {
        return super.list();
    }

    @Override
    public List<Resume> list(Integer page, Integer size) {
        Page<Resume> pageParam = new Page<>(page, size);
        return page(pageParam).getRecords();
    }

    @Override
    public void deleteById(Long id) {
        removeById(id);
    }

    @Autowired
    private AiService aiService;

    @Autowired
    private KnowledgeService knowledgeService;

    @Override
    public String generate(Long id) {
        // 1. 查询简历数据
        Resume resume = super.getById(id);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }

        // 2. 检索知识库
        List<KnowledgeResume> examples = knowledgeService.searchResumeExamples(resume.getTargetPosition());
        List<KnowledgeJd> jds = knowledgeService.searchJobDescriptions(resume.getTargetPosition());

        // 3. 构造 Prompt
        String prompt = buildPrompt(resume, examples, jds);

        // 4. 调用 AI
        String content = aiService.chat(prompt);

        // 5. 保存到数据库
        resume.setContent(content);
        updateById(resume);

        return content;
    }

    private String buildPrompt(Resume resume, List<KnowledgeResume> examples, List<KnowledgeJd> jds) {
        StringBuilder sb = new StringBuilder();

        // 系统指令
        sb.append("你是一个专业的简历优化助手。根据用户提供的信息生成简历内容。\n\n");
        sb.append("规则：\n");
        sb.append("1. 不编造用户未提供的信息\n");
        sb.append("2. 使用正式、简洁、具体的中文简历语言\n");
        sb.append("3. 输出 Markdown 格式\n");
        sb.append("4. 项目经历突出职责、技术栈和成果\n");
        sb.append("5. 信息不足时使用保守表达，不要强行补充\n");
        sb.append("6. 不要使用\"精通\"\"深入掌握\"等夸张表达\n");
        sb.append("7. 如果用户提供了岗位描述(JD)，请根据 JD 要求调整简历重点\n\n");

        // 参考范例
        if (!examples.isEmpty()) {
            sb.append("【参考范例】\n");
            for (int i = 0; i < examples.size(); i++) {
                sb.append("---范例").append(i + 1).append(": ").append(examples.get(i).getTitle()).append("---\n");
                sb.append(examples.get(i).getContent()).append("\n\n");
            }
        }

        // 参考 JD
        if (!jds.isEmpty()) {
            sb.append("【参考岗位要求】\n");
            for (int i = 0; i < jds.size(); i++) {
                sb.append("---JD").append(i + 1).append(": ").append(jds.get(i).getCompany())
                  .append(" - ").append(jds.get(i).getTitle()).append("---\n");
                sb.append(jds.get(i).getContent()).append("\n\n");
            }
        }

        // 用户信息
        sb.append("【用户信息】\n");
        sb.append("姓名: ").append(resume.getName()).append("\n");
        sb.append("目标岗位: ").append(resume.getTargetPosition()).append("\n");

        if (resume.getSchool() != null) {
            sb.append("教育经历: ").append(resume.getSchool());
            if (resume.getMajor() != null) sb.append(" | ").append(resume.getMajor());
            if (resume.getDegree() != null) sb.append(" | ").append(resume.getDegree());
            if (resume.getGraduationYear() != null) sb.append(" | ").append(resume.getGraduationYear());
            sb.append("\n");
        }

        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            sb.append("技能栈: ").append(String.join("、", resume.getSkills())).append("\n");
        }

        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            sb.append("项目经历:\n");
            for (Resume.Project p : resume.getProjects()) {
                sb.append("- ").append(p.getName());
                if (p.getRole() != null) sb.append("（").append(p.getRole()).append("）");
                sb.append("\n");
                if (p.getTechStack() != null) sb.append("  技术栈: ").append(p.getTechStack()).append("\n");
                if (p.getDescription() != null) sb.append("  描述: ").append(p.getDescription()).append("\n");
                if (p.getResult() != null) sb.append("  成果: ").append(p.getResult()).append("\n");
            }
        }

        if (resume.getInternships() != null && !resume.getInternships().isEmpty()) {
            sb.append("实习经历:\n");
            for (Resume.Internship i : resume.getInternships()) {
                sb.append("- ").append(i.getCompany());
                if (i.getPosition() != null) sb.append(" | ").append(i.getPosition());
                if (i.getPeriod() != null) sb.append(" | ").append(i.getPeriod());
                sb.append("\n");
                if (i.getDescription() != null) sb.append("  描述: ").append(i.getDescription()).append("\n");
            }
        }

        if (resume.getAwards() != null && !resume.getAwards().isEmpty()) {
            sb.append("获奖证书: ").append(String.join("、", resume.getAwards())).append("\n");
        }

        if (resume.getJobDescription() != null && !resume.getJobDescription().isBlank()) {
            sb.append("\n岗位描述(JD):\n").append(resume.getJobDescription()).append("\n");
        }

        sb.append("\n请根据以上信息生成一份专业简历。\n");

        return sb.toString();
    }
}
