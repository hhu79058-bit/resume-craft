package com.resume.service.impl;

import com.resume.entity.Resume;
import com.resume.mapper.ResumeMapper;
import com.resume.service.ExportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.OutputStream;

@Slf4j
@Service
public class ExportServiceImpl implements ExportService {

    @Autowired
    private ResumeMapper resumeMapper;

    @Override
    public void exportDocx(Long resumeId, OutputStream out) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }

        XWPFDocument doc = new XWPFDocument();

        // Title: name
        addTitle(doc, resume.getName());

        // Contact line
        StringBuilder contact = new StringBuilder();
        if (resume.getPhone() != null && !resume.getPhone().isBlank()) contact.append(resume.getPhone());
        if (resume.getEmail() != null && !resume.getEmail().isBlank()) {
            if (!contact.isEmpty()) contact.append(" | ");
            contact.append(resume.getEmail());
        }
        if (resume.getSchool() != null && !resume.getSchool().isBlank()) {
            if (!contact.isEmpty()) contact.append(" | ");
            contact.append(resume.getSchool());
        }
        if (contact.length() > 0) addParagraph(doc, contact.toString(), false, false);

        // Education
        if (resume.getSchool() != null && !resume.getSchool().isBlank()) {
            addSectionTitle(doc, "教育经历");
            StringBuilder edu = new StringBuilder(resume.getSchool());
            if (resume.getMajor() != null && !resume.getMajor().isBlank()) edu.append(" | ").append(resume.getMajor());
            if (resume.getDegree() != null && !resume.getDegree().isBlank()) edu.append(" | ").append(resume.getDegree());
            if (resume.getGraduationYear() != null && !resume.getGraduationYear().isBlank()) edu.append(" | ").append(resume.getGraduationYear()).append("年毕业");
            addParagraph(doc, edu.toString(), false, false);
        }

        // Projects
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            addSectionTitle(doc, "项目经历");
            for (Resume.Project p : resume.getProjects()) {
                StringBuilder line = new StringBuilder();
                if (p.getName() != null && !p.getName().isBlank()) line.append(p.getName());
                if (p.getRole() != null && !p.getRole().isBlank()) line.append(" | ").append(p.getRole());
                if (p.getTechStack() != null && !p.getTechStack().isBlank()) line.append(" | ").append(p.getTechStack());
                if (line.length() > 0) addParagraph(doc, line.toString(), true, false);
                if (p.getDescription() != null && !p.getDescription().isBlank()) addParagraph(doc, p.getDescription(), false, false);
                if (p.getResult() != null && !p.getResult().isBlank()) addParagraph(doc, "成果：" + p.getResult(), false, false);
            }
        }

        // Internships
        if (resume.getInternships() != null && !resume.getInternships().isEmpty()) {
            addSectionTitle(doc, "实习经历");
            for (Resume.Internship exp : resume.getInternships()) {
                StringBuilder line = new StringBuilder();
                if (exp.getCompany() != null && !exp.getCompany().isBlank()) line.append(exp.getCompany());
                if (exp.getPosition() != null && !exp.getPosition().isBlank()) line.append(" | ").append(exp.getPosition());
                if (exp.getPeriod() != null && !exp.getPeriod().isBlank()) line.append(" | ").append(exp.getPeriod());
                if (line.length() > 0) addParagraph(doc, line.toString(), true, false);
                if (exp.getDescription() != null && !exp.getDescription().isBlank()) addParagraph(doc, exp.getDescription(), false, false);
            }
        }

        // Skills
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            addSectionTitle(doc, "技能标签");
            addParagraph(doc, String.join("、", resume.getSkills()), false, false);
        }

        // Awards
        if (resume.getAwards() != null && !resume.getAwards().isEmpty()) {
            addSectionTitle(doc, "获奖证书");
            for (String award : resume.getAwards()) {
                addParagraph(doc, "• " + award, false, false);
            }
        }

        try {
            doc.write(out);
            doc.close();
        } catch (Exception e) {
            log.error("Failed to write docx", e);
            throw new RuntimeException("导出失败");
        }
    }

    private void addTitle(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        p.setSpacingAfter(100);
        XWPFRun run = p.createRun();
        run.setBold(true);
        run.setFontSize(22);
        run.setFontFamily("微软雅黑");
        run.setText(text != null ? text : "");
    }

    private void addSectionTitle(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(200);
        p.setSpacingAfter(80);
        XWPFRun run = p.createRun();
        run.setBold(true);
        run.setFontSize(14);
        run.setFontFamily("微软雅黑");
        run.setText(text);
    }

    private void addParagraph(XWPFDocument doc, String text, boolean bold, boolean italic) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(40);
        XWPFRun run = p.createRun();
        run.setBold(bold);
        run.setItalic(italic);
        run.setFontSize(11);
        run.setFontFamily("微软雅黑");
        run.setText(text != null ? text : "");
    }
}
