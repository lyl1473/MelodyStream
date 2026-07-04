package com.melodystream.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.melodystream.server.dto.request.ChangePasswordRequest;
import com.melodystream.server.dto.request.UserInfoUpdateRequest;
import com.melodystream.server.dto.response.UserInfoResponse;
import com.melodystream.server.exception.BusinessException; // 你的自定义异常类
import com.melodystream.server.dto.request.LoginRequest;
import com.melodystream.server.dto.request.RegisterRequest;
import com.melodystream.server.dto.response.LoginResponse;
import com.melodystream.server.entity.User; // 你的实体类
import com.melodystream.server.mapper.UserMapper;
import com.melodystream.server.service.CaptchaService;
import com.melodystream.server.service.UserService;
import com.melodystream.server.utils.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private CaptchaService captchaService;

    @Override
    public LoginResponse register(RegisterRequest req) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, req.getUsername());
        User existUser = userMapper.selectOne(wrapper);

        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 创建 User 对象并设置属性
        User newUser = new User();
        newUser.setUsername(req.getUsername());
        // 3. 密码加密存储
        newUser.setPassword(passwordEncoder.encode(req.getPassword()));
        // 默认昵称等于用户名
        newUser.setNickname(req.getUsername());
        // 如果有邮箱也可以设置
        if (req.getEmail() != null) {
            newUser.setEmail(req.getEmail());
        }

        // 4. 保存到数据库
        userMapper.insert(newUser);

        // 5. 生成 JWT Token
        // 注意：insert后 newUser.getId() 应该已经有值了（如果是自增主键）
        String token = jwtTokenProvider.generateToken(newUser.getId(), newUser.getUsername());

        // 6. 封装返回结果
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(newUser.getId());
        response.setUsername(newUser.getUsername());
        response.setNickname(newUser.getNickname());
        // avatar 默认为空或默认图，视需求而定

        return response;
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest req) {
        // 1. 根据 userId 查用户
        User user = userMapper.selectById(userId);

        // 2. 用户不存在 -> 抛异常
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 验证旧密码
        // matches(明文旧密码, 数据库中的加密密码)
        boolean isMatch = passwordEncoder.matches(req.getOldPassword(), user.getPassword());

        // 4. 不匹配 -> 抛异常
        if (!isMatch) {
            throw new BusinessException("原密码错误");
        }

        // 5. 匹配 -> 加密新密码并设置到对象
        String encodedNewPassword = passwordEncoder.encode(req.getNewPassword());
        user.setPassword(encodedNewPassword);

        // 6. 更新到数据库
        userMapper.updateById(user);
    }

    @Override
    public LoginResponse login(LoginRequest req) {
        // 1. 根据用户名查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, req.getUsername());
        User user = userMapper.selectOne(wrapper);

        // 2. 检查用户是否存在
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 4. 生成 token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        // 5. 封装返回
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());

        return response;
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserInfoResponse resp = new UserInfoResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setAvatar(user.getAvatar());
        resp.setEmail(user.getEmail());
        resp.setGender(user.getGender());
        resp.setSignature(user.getSignature());
        resp.setCreateTime(user.getCreateTime());
        return resp;
    }

    @Override
    public UserInfoResponse updateUserInfo(Long userId, UserInfoUpdateRequest req) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setNickname(req.getNickname());
        user.setEmail(req.getEmail());
        user.setGender(req.getGender());
        user.setSignature(req.getSignature());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());

        userMapper.updateById(user);

        return getUserInfo(userId);
    }

    @Override
    public LoginResponse guestLogin() {
        // 生成随机游客名
        String guestName = "游客" + System.currentTimeMillis() % 10000;
        String guestPwd = "guest_" + UUID.randomUUID().toString().substring(0, 8);

        // 创建游客用户
        User user = new User();
        user.setUsername(guestName);
        user.setPassword(passwordEncoder.encode(guestPwd));
        user.setNickname(guestName);
        userMapper.insert(user);

        // 生成 token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        return response;
    }

    @Override
    public LoginResponse loginByPhone(String phone, String captcha) {
        if (!captchaService.verifyCaptcha(phone, captcha)) {
            throw new BusinessException("验证码错误或已过期");
        }
        captchaService.clearCaptcha(phone);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("该手机号未注册");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setToken(token); response.setUserId(user.getId());
        response.setUsername(user.getUsername()); response.setNickname(user.getNickname());
        return response;
    }

    @Override
    public LoginResponse loginByEmail(String email, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("该邮箱未注册");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setToken(token); response.setUserId(user.getId());
        response.setUsername(user.getUsername()); response.setNickname(user.getNickname());
        return response;
    }

    @Override
    public LoginResponse registerByPhone(String phone, String captcha, String nickname) {
        if (!captchaService.verifyCaptcha(phone, captcha)) {
            throw new BusinessException("验证码错误或已过期");
        }
        captchaService.clearCaptcha(phone);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该手机号已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setUsername(phone);
        user.setNickname(nickname != null ? nickname : "用户" + phone.substring(phone.length() - 4));
        user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        userMapper.insert(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setToken(token); response.setUserId(user.getId());
        response.setUsername(user.getUsername()); response.setNickname(user.getNickname());
        return response;
    }

}