package com.sdut.ltms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI问答请求
 */
@Data
public class AiQuestionRequest {

    /** 会话ID（可选，不传则自动创建新会话） */
    private String sessionId;

    /** 用户问题 */
    @NotBlank(message = "请输入您的问题")
    private String message;
}
