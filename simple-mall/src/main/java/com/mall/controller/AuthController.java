package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.LoginRequest;
import com.mall.entity.User;
import com.mall.service.CaptchaService;
import com.mall.service.UserService;
import com.mall.util.CaptchaUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private CaptchaService captchaService;

    @GetMapping("/captcha")
    public ApiResponse<Map<String, String>> getCaptcha() {
        String code = CaptchaUtil.generateCode();
        String key = captchaService.generateCaptchaKey();
        captchaService.storeCaptcha(key, code);
        
        BufferedImage image = CaptchaUtil.generateImage(code);
        
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            String base64Image = Base64.getEncoder().encodeToString(baos.toByteArray());
            
            Map<String, String> result = new HashMap<>();
            result.put("captchaKey", key);
            result.put("captchaImage", "data:image/png;base64," + base64Image);
            
            return ApiResponse.success(result);
        } catch (IOException e) {
            return ApiResponse.error("Failed to generate captcha");
        }
    }

    @PostMapping("/login")
    public ApiResponse<User> login(@RequestBody LoginRequest request, HttpSession session) {
        if (!captchaService.validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode())) {
            return ApiResponse.error("验证码错误或已过期");
        }
        
        Optional<User> user = userService.login(request.getUsername(), request.getPassword());
        if (user.isPresent()) {
            session.setAttribute("user", user.get());
            return ApiResponse.success("Login successful", user.get());
        }
        return ApiResponse.error("Invalid username or password");
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.success("Logout successful", null);
    }

    @GetMapping("/current")
    public ApiResponse<User> getCurrentUser(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return ApiResponse.success(user);
        }
        return ApiResponse.error("Not logged in");
    }
}
