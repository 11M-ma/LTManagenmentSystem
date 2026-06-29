package com.sdut.ltms.controller;

import com.sdut.ltms.common.R;
import com.sdut.ltms.dto.request.AiQuestionRequest;
import com.sdut.ltms.entity.ChatHistory;
import com.sdut.ltms.entity.User;
import com.sdut.ltms.service.AiChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;
    private final com.sdut.ltms.mapper.UserMapper userMapper;

    /**
     * 智能问答（非流式）
     */
    @PostMapping("/chat")
    public R<Map<String, String>> chat(@RequestBody AiQuestionRequest request) {
        Long userId = getCurrentUserId();
        String role = getCurrentUserRole();
        String company = getCurrentUserCompany();
        String sessionId = request.getSessionId() != null
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        String response = aiChatService.chatSync(sessionId, userId, request.getMessage(), role, company);

        return R.ok(Map.of(
                "sessionId", sessionId,
                "reply", response
        ));
    }

    /**
     * 智能问答（流式SSE）
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody AiQuestionRequest request) {
        Long userId = getCurrentUserId();
        String role = getCurrentUserRole();
        String company = getCurrentUserCompany();
        String sessionId = request.getSessionId() != null
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        return aiChatService.chat(sessionId, userId, request.getMessage(), role, company);
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/history")
    public R<List<ChatHistory>> getHistory(@RequestParam String sessionId,
                                            @RequestParam(defaultValue = "20") int limit) {
        List<ChatHistory> history = aiChatService.getHistory(sessionId, limit);
        // 反转顺序，最早的在前
        java.util.Collections.reverse(history);
        return R.ok(history);
    }

    /**
     * 获取当前用户的所有会话列表
     */
    @GetMapping("/sessions")
    public R<List<Map<String, Object>>> listSessions() {
        Long userId = getCurrentUserId();
        List<Map<String, Object>> sessions = aiChatService.listSessions(userId);
        return R.ok(sessions);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }

    private String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities() != null) {
            return auth.getAuthorities().stream()
                .map(Object::toString)
                .filter(s -> s.startsWith("ROLE_"))
                .map(s -> s.substring(5))
                .findFirst().orElse("");
        }
        return "";
    }

    private String getCurrentUserCompany() {
        try {
            Long userId = getCurrentUserId();
            User user = userMapper.selectById(userId);
            return user != null ? user.getRealName() : "";
        } catch (Exception e) {
            log.warn("获取当前用户公司失败", e);
            return "";
        }
    }
}
