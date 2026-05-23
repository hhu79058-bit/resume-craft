package com.resume.service;

import com.resume.entity.Resume;

import java.util.List;

public interface ResumeService {

    /**
     * 保存简历（新增或更新）
     *
     * @param resume 简历实体
     * @return 简历ID
     */
    Long saveResume(Resume resume);

    /**
     * 根据ID查询简历
     *
     * @param id 简历ID
     * @return 简历实体
     */
    Resume getById(Long id);

    /**
     * 查询简历列表
     *
     * @return 简历列表
     */
    List<Resume> list();

    /**
     * 分页查询简历列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 简历列表
     */
    List<Resume> list(Integer page, Integer size);

    /**
     * 删除简历
     *
     * @param id 简历ID
     */
    void deleteById(Long id);

    /**
     * AI 生成简历内容
     *
     * @param id 简历ID
     * @return 生成的简历内容
     */
    String generate(Long id);
}
