package com.resume.controller;

import com.resume.common.R;
import com.resume.entity.ChatMessage;
import com.resume.service.AgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    /**
     * 获取或创建会话
     */
    @GetMapping("/session/{resumeId}")
    public R<Long> getSession(@PathVariable Long resumeId) {
        Long sessionId = agentService.getOrCreateSession(resumeId);
        return R.ok(sessionId);
    }

    /**
     * 发送消息
     */
    @PostMapping("/chat")
    public R<Map<String, Object>> chat(@RequestBody Map<String, String> body) {
        String resumeIdStr = body.get("resumeId");
        String message = body.get("message");
        if (resumeIdStr == null || message == null || message.isBlank()) {
            return R.fail("参数不完整");
        }
        try {
            Long resumeId = Long.parseLong(resumeIdStr);
            Map<String, Object> result = agentService.chat(resumeId, message);
            return R.ok(result);
        } catch (RuntimeException e) {
            log.error("Agent chat error", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/history/{sessionId}")
    public R<List<ChatMessage>> getHistory(@PathVariable Long sessionId) {
        List<ChatMessage> history = agentService.getHistory(sessionId);
        return R.ok(history);
    }
}
