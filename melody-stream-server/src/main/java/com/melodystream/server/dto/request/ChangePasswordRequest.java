package com.melodystream.server.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 修改密码请求参数
 */
@Data
public class ChangePasswordRequest {

    // 使用 @NotBlank 确保字段不为 null 且去除空格后长度大于 0
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}