package com.mall.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {
    private final Map<String, String> captchaMap = new ConcurrentHashMap<>();
    
    public String generateCaptchaKey() {
        return UUID.randomUUID().toString();
    }
    
    public void storeCaptcha(String key, String code) {
        captchaMap.put(key, code.toUpperCase());
    }
    
    public boolean validateCaptcha(String key, String code) {
        if (key == null || code == null) {
            return false;
        }
        String storedCode = captchaMap.remove(key);
        return storedCode != null && storedCode.equalsIgnoreCase(code);
    }
    
    public void removeCaptcha(String key) {
        captchaMap.remove(key);
    }
}
