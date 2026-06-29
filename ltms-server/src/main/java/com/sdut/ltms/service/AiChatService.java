package com.sdut.ltms.service;

import com.sdut.ltms.entity.ChatHistory;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

public interface AiChatService {

    /**
     * 发送消息并获取AI回复（流式）
     */
    Flux<String> chat(String sessionId, Long userId, String message, String role, String company);

    /**
     * 发送消息并获取AI回复（非流式）
     */
    String chatSync(String sessionId, Long userId, String message, String role, String company);

    /**
     * 获取对话历史
     */
    List<ChatHistory> getHistory(String sessionId, int limit);

    /**
     * 获取用户的所有会话列表
     */
    List<Map<String, Object>> listSessions(Long userId);
}
