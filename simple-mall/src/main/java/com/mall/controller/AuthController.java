package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.LoginRequest;
import com.mall.entity.User;
import com.mall.service.CaptchaService;
import com.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private CaptchaService captchaService;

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
