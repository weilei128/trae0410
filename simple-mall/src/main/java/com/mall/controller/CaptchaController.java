package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.CaptchaResponse;
import com.mall.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    @GetMapping
    public ApiResponse<CaptchaResponse> getCaptcha() {
        String captchaKey = captchaService.generateCaptchaKey();
        String captchaImage = captchaService.generateCaptchaImage(captchaKey);
        CaptchaResponse response = new CaptchaResponse(captchaKey, "data:image/jpeg;base64," + captchaImage);
        return ApiResponse.success(response);
    }
}
