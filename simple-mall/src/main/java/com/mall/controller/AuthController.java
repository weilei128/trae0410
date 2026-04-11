package com.mall.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.mall.dto.ApiResponse;
import com.mall.dto.LoginRequest;
import com.mall.entity.User;
import com.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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
    private DefaultKaptcha defaultKaptcha;

    @GetMapping("/captcha")
    public ApiResponse<Map<String, String>> getCaptcha(HttpSession session) throws IOException {
        String capText = defaultKaptcha.createText();
        session.setAttribute("captcha", capText);
        
        BufferedImage bi = defaultKaptcha.createImage(capText);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bi, "jpg", baos);
        String imageBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
        
        Map<String, String> result = new HashMap<>();
        result.put("image", "data:image/jpeg;base64," + imageBase64);
        return ApiResponse.success(result);
    }

    @PostMapping("/login")
    public ApiResponse<User> login(@RequestBody LoginRequest request, HttpSession session) {
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(request.getCaptcha())) {
            return ApiResponse.error("验证码错误");
        }
        
        Optional<User> user = userService.login(request.getUsername(), request.getPassword());
        if (user.isPresent()) {
            session.setAttribute("user", user.get());
            session.removeAttribute("captcha");
            return ApiResponse.success("登录成功", user.get());
        }
        return ApiResponse.error("用户名或密码错误");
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
