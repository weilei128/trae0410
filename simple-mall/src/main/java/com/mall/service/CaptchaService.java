package com.mall.service;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaService {

    @Autowired
    private DefaultKaptcha producer;

    private final Map<String, String> captchaStore = new ConcurrentHashMap<>();

    public String generateCaptchaKey() {
        return UUID.randomUUID().toString();
    }

    public String generateCaptchaImage(String captchaKey) {
        String captchaCode = producer.createText();
        captchaStore.put(captchaKey, captchaCode);

        BufferedImage image = producer.createImage(captchaCode);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", outputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate captcha image", e);
        }

        byte[] imageBytes = outputStream.toByteArray();
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    public boolean validateCaptcha(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaCode == null) {
            return false;
        }
        String storedCode = captchaStore.get(captchaKey);
        if (storedCode == null) {
            return false;
        }
        boolean valid = storedCode.equalsIgnoreCase(captchaCode);
        if (valid) {
            captchaStore.remove(captchaKey);
        }
        return valid;
    }

    public void removeCaptcha(String captchaKey) {
        captchaStore.remove(captchaKey);
    }
}
