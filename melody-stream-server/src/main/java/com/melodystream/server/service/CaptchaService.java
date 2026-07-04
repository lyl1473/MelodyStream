package com.melodystream.server.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {

    // 内存存储验证码，key=手机号，value=验证码
    private final ConcurrentHashMap<String, String> captchaStore = new ConcurrentHashMap<>();

    // 发送验证码（实际项目会调用短信接口，这里直接生成）
    public String sendCaptcha(String phone) {
        String code = String.valueOf((int) ((Math.random() * 9000) + 1000)); // 4位随机数
        captchaStore.put(phone, code);
        System.out.println("[验证码] " + phone + " 的验证码是: " + code);
        return code;
    }

    // 验证验证码
    public boolean verifyCaptcha(String phone, String code) {
        String stored = captchaStore.get(phone);
        return stored != null && stored.equals(code);
    }

    // 验证后清除验证码
    public void clearCaptcha(String phone) {
        captchaStore.remove(phone);
    }
}
