package com.resume.service;

import com.resume.entity.ChatMessage;
import java.util.List;
import java.util.Map;

public interface AgentService {
    Long getOrCreateSession(Long resumeId);
    Map<String, Object> chat(Long resumeId, String userMessage);
    List<ChatMessage> getHistory(Long sessionId);
}
