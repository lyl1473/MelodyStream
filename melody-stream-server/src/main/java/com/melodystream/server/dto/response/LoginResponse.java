package com.melodystream.server.dto.response;

import lombok.Data;

/**
 * 登录/注册 响应结果
 */
@Data
public class LoginResponse {
    private String token;      // JWT Token
    private Long userId;       // 用户ID
    private String username;   // 用户名
    private String nickname;   // 昵称
    private String avatar;     // 头像URL
}
