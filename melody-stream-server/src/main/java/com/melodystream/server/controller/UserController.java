package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.common.CurrentUserId;
import com.melodystream.server.dto.request.ChangePasswordRequest;
import com.melodystream.server.dto.request.UserInfoUpdateRequest;
import com.melodystream.server.dto.response.UserInfoResponse;
import com.melodystream.server.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ApiResponse<UserInfoResponse> getProfile(@CurrentUserId Long userId) {
        return ApiResponse.success(userService.getUserInfo(userId));
    }


    @PutMapping("/profile")
    public ApiResponse<UserInfoResponse> updateProfile(
            @CurrentUserId Long userId,
            @RequestBody @Valid UserInfoUpdateRequest req) {
        return ApiResponse.success(userService.updateUserInfo(userId, req));
    }

    /**
     * 修改密码接口
     * PUT /api/v1/user/password
     */
    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@CurrentUserId Long userId,
                                            @RequestBody @Valid ChangePasswordRequest req) {
        // 调用 Service 层执行修改
        userService.changePassword(userId, req);
        // 返回成功响应，不需要返回具体数据
        return ApiResponse.success();
    }
}