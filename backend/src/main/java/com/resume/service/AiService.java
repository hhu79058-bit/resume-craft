package com.resume.service;

public interface AiService {

    /**
     * 调用 AI 生成内容
     *
     * @param prompt 完整的 prompt 文本
     * @return AI 生成的内容
     */
    String chat(String prompt);
}
