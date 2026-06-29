package com.sdut.ltms.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应
 */
@Data
@Builder
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
}
