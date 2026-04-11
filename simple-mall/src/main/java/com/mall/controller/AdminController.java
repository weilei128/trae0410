package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.ProductRanking;
import com.mall.dto.SalesStats;
import com.mall.entity.User;
import com.mall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        
        Map<String, Object> dashboard = new HashMap<>();
        
        List<SalesStats> recentSales = orderService.getRecentMonthsSales(6);
        dashboard.put("recentMonthsSales", recentSales);
        
        List<ProductRanking> topProducts = orderService.getProductRanking(10);
        dashboard.put("topProducts", topProducts);
        
        return ApiResponse.success(dashboard);
    }

    @GetMapping("/sales/monthly")
    public ApiResponse<SalesStats> getMonthlySales(
            @RequestParam int year,
            @RequestParam int month,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        
        return ApiResponse.success(orderService.getMonthlySales(year, month));
    }

    @GetMapping("/sales/recent")
    public ApiResponse<List<SalesStats>> getRecentMonthsSales(
            @RequestParam(defaultValue = "6") int months,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        
        return ApiResponse.success(orderService.getRecentMonthsSales(months));
    }

    @GetMapping("/products/ranking")
    public ApiResponse<List<ProductRanking>> getProductRanking(
            @RequestParam(defaultValue = "10") int limit,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        
        return ApiResponse.success(orderService.getProductRanking(limit));
    }
}
