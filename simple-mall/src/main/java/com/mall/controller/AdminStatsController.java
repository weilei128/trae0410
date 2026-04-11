package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.DashboardStats;
import com.mall.dto.ProductSalesStats;
import com.mall.dto.SalesStats;
import com.mall.entity.Order;
import com.mall.entity.User;
import com.mall.service.OrderService;
import com.mall.service.ProductService;
import com.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {
    @Autowired
    private OrderService orderService;
    @Autowired
    private ProductService productService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ApiResponse<DashboardStats> getDashboardStats(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("需要管理员权限");
        }

        List<Order> allOrders = orderService.findAll();
        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue();
        int currentYear = now.getYear();

        List<Order> monthlyOrders = allOrders.stream()
                .filter(o -> {
                    LocalDateTime orderTime = o.getOrderTime();
                    return orderTime.getYear() == currentYear && orderTime.getMonthValue() == currentMonth;
                })
                .collect(Collectors.toList());

        Double monthlySales = monthlyOrders.stream()
                .map(Order::getTotalPrice)
                .reduce(0.0, Double::sum);

        Map<String, Double> dailySalesMap = new TreeMap<>();
        for (int i = 1; i <= now.lengthOfMonth(); i++) {
            String date = String.format("%02d-%02d", currentMonth, i);
            dailySalesMap.put(date, 0.0);
        }

        monthlyOrders.forEach(o -> {
            LocalDateTime orderTime = o.getOrderTime();
            String date = String.format("%02d-%02d", orderTime.getMonthValue(), orderTime.getDayOfMonth());
            dailySalesMap.put(date, dailySalesMap.get(date) + o.getTotalPrice());
        });

        List<SalesStats> dailySales = dailySalesMap.entrySet().stream()
                .map(e -> new SalesStats(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        Map<String, Integer> productSales = new HashMap<>();
        allOrders.forEach(o -> {
            productSales.merge(o.getProductName(), o.getQuantity(), Integer::sum);
        });

        List<ProductSalesStats> topProducts = productSales.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(10)
                .map(e -> new ProductSalesStats(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        DashboardStats stats = new DashboardStats();
        stats.setMonthlySales(monthlySales);
        stats.setTotalOrders((long) allOrders.size());
        stats.setTotalProducts(productService.findAll().size());
        stats.setTotalUsers(userService.findAll().size());
        stats.setDailySales(dailySales);
        stats.setTopProducts(topProducts);

        return ApiResponse.success(stats);
    }
}
