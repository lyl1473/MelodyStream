package com.melodystream.server.service;

import com.melodystream.server.dto.request.ChangePasswordRequest;
import com.melodystream.server.dto.request.LoginRequest;
import com.melodystream.server.dto.request.RegisterRequest;
import com.melodystream.server.dto.request.UserInfoUpdateRequest;
import com.melodystream.server.dto.response.LoginResponse;
import com.melodystream.server.dto.response.UserInfoResponse;
import jakarta.validation.Valid;

public interface UserService {

    /**
     * 用户注册
     * @param req 注册请求参数
     * @return 包含Token的响应对象
     */
    LoginResponse register(RegisterRequest req);

    /**
     * 用户登录 (第19步使用)
     * @param req 登录请求参数
     * @return 包含Token的响应对象
     */
    LoginResponse login(LoginRequest req);

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param req 更新请求参数
     * @return 更新后的用户信息
     */
    UserInfoResponse updateUserInfo(Long userId, UserInfoUpdateRequest req);

    /**
     * 新增：修改密码方法
     * @param userId 当前登录用户的ID（从Token解析获取）
     * @param req 包含旧密码和新密码的请求对象
     */
    void changePassword(Long userId, ChangePasswordRequest req);

    /** 游客登录 */
    LoginResponse guestLogin();

    /** 手机号+验证码登录 */
    LoginResponse loginByPhone(String phone, String captcha);

    /** 邮箱+密码登录 */
    LoginResponse loginByEmail(String email, String password);

    /** 手机号+验证码注册 */
    LoginResponse registerByPhone(String phone, String captcha, String nickname);
}