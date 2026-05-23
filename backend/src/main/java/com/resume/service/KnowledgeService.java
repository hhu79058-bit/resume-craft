package com.resume.service;

import com.resume.entity.KnowledgeJd;
import com.resume.entity.KnowledgeResume;

import java.util.List;

public interface KnowledgeService {

    /**
     * 根据目标岗位检索简历范例
     *
     * @param targetPosition 目标岗位
     * @return 匹配的简历范例列表（最多3条）
     */
    List<KnowledgeResume> searchResumeExamples(String targetPosition);

    /**
     * 根据目标岗位检索 JD 描述
     *
     * @param targetPosition 目标岗位
     * @return 匹配的 JD 列表（最多2条）
     */
    List<KnowledgeJd> searchJobDescriptions(String targetPosition);
}
