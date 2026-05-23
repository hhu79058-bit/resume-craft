package com.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resume.entity.KnowledgeJd;
import com.resume.entity.KnowledgeResume;
import com.resume.mapper.KnowledgeJdMapper;
import com.resume.mapper.KnowledgeResumeMapper;
import com.resume.service.KnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    @Autowired
    private KnowledgeResumeMapper knowledgeResumeMapper;

    @Autowired
    private KnowledgeJdMapper knowledgeJdMapper;

    @Override
    public List<KnowledgeResume> searchResumeExamples(String targetPosition) {
        if (targetPosition == null || targetPosition.isBlank()) {
            return List.of();
        }
        String keyword = extractKeyword(targetPosition);
        LambdaQueryWrapper<KnowledgeResume> wrapper = new LambdaQueryWrapper<KnowledgeResume>()
                .like(KnowledgeResume::getPositionType, keyword)
                .or()
                .apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", keyword)
                .last("LIMIT 3");
        return knowledgeResumeMapper.selectList(wrapper);
    }

    @Override
    public List<KnowledgeJd> searchJobDescriptions(String targetPosition) {
        if (targetPosition == null || targetPosition.isBlank()) {
            return List.of();
        }
        String keyword = extractKeyword(targetPosition);
        LambdaQueryWrapper<KnowledgeJd> wrapper = new LambdaQueryWrapper<KnowledgeJd>()
                .like(KnowledgeJd::getPositionType, keyword)
                .or()
                .apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", keyword)
                .last("LIMIT 2");
        return knowledgeJdMapper.selectList(wrapper);
    }

    /**
     * 从目标岗位中提取关键词（如"Java后端实习生" → "java后端"）
     */
    private String extractKeyword(String targetPosition) {
        String lower = targetPosition.toLowerCase();
        if (lower.contains("java")) return "java";
        if (lower.contains("前端") || lower.contains("frontend")) return "前端";
        if (lower.contains("数据") || lower.contains("data")) return "数据分析";
        if (lower.contains("测试") || lower.contains("test")) return "软件测试";
        if (lower.contains("python")) return "python";
        return targetPosition;
    }
}
