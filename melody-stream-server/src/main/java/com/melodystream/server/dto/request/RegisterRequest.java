package com.melodystream.server.dto.request;

import lombok.Data;

/**
 * 注册请求参数
 */
@Data
public class RegisterRequest {
    private String username; // 用户名
    private String password; // 密码
    private String email;    // 邮箱 (可选)
}