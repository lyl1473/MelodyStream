package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.dto.request.LoginRequest;
import com.melodystream.server.dto.request.RegisterRequest;
import com.melodystream.server.dto.response.LoginResponse;
import com.melodystream.server.service.CaptchaService;
import com.melodystream.server.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private CaptchaService captchaService;

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@RequestBody @Valid RegisterRequest req) {
        return ApiResponse.success(userService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest req) {
        return ApiResponse.success(userService.login(req));
    }

    @PostMapping("/guest")
    public ApiResponse<LoginResponse> guestLogin() {
        return ApiResponse.success(userService.guestLogin());
    }

    @PostMapping("/send-captcha")
    public ApiResponse<Map<String, String>> sendCaptcha(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        if (phone == null || phone.isEmpty()) {
            return ApiResponse.error("手机号不能为空");
        }
        String code = captchaService.sendCaptcha(phone);
        return ApiResponse.success(Map.of("code", code));
    }

    @PostMapping("/login-phone")
    public ApiResponse<LoginResponse> loginByPhone(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String captcha = body.get("captcha");
        if (phone == null || captcha == null) {
            return ApiResponse.error("手机号和验证码不能为空");
        }
        return ApiResponse.success(userService.loginByPhone(phone, captcha));
    }

    @PostMapping("/login-email")
    public ApiResponse<LoginResponse> loginByEmail(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        if (email == null || password == null) {
            return ApiResponse.error("邮箱和密码不能为空");
        }
        return ApiResponse.success(userService.loginByEmail(email, password));
    }

    @PostMapping("/register-phone")
    public ApiResponse<LoginResponse> registerByPhone(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String captcha = body.get("captcha");
        String nickname = body.get("nickname");
        if (phone == null || captcha == null) {
            return ApiResponse.error("手机号和验证码不能为空");
        }
        return ApiResponse.success(userService.registerByPhone(phone, captcha, nickname));
    }
}
