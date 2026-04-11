package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.DashboardStats;
import com.mall.entity.Order;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.service.OrderService;
import com.mall.service.ProductService;
import com.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @GetMapping("/stats")
    public ApiResponse<DashboardStats> getStats(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }

        List<Order> orders = orderService.findAll();
        List<Product> products = productService.findAll();
        List<User> users = userService.findAll();

        DashboardStats stats = new DashboardStats();

        double totalSales = orders.stream().mapToDouble(Order::getTotalPrice).sum();
        stats.setTotalSales(totalSales);
        stats.setTotalOrders(orders.size());
        stats.setTotalProducts(products.size());
        stats.setTotalUsers(users.size());

        Map<Long, DashboardStats.ProductSales> productSalesMap = new HashMap<>();
        for (Order order : orders) {
            productSalesMap.computeIfAbsent(order.getProductId(), k -> {
                DashboardStats.ProductSales ps = new DashboardStats.ProductSales();
                ps.setProductId(order.getProductId());
                ps.setProductName(order.getProductName());
                ps.setQuantity(0);
                ps.setSales(0.0);
                return ps;
            });
            DashboardStats.ProductSales ps = productSalesMap.get(order.getProductId());
            ps.setQuantity(ps.getQuantity() + order.getQuantity());
            ps.setSales(ps.getSales() + order.getTotalPrice());
        }

        List<DashboardStats.ProductSales> topProducts = productSalesMap.values().stream()
                .sorted((a, b) -> b.getQuantity().compareTo(a.getQuantity()))
                .limit(10)
                .collect(Collectors.toList());
        stats.setTopProducts(topProducts);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, DashboardStats.MonthlySales> monthlyMap = new TreeMap<>();

        for (Order order : orders) {
            String month = order.getOrderTime().format(formatter);
            monthlyMap.computeIfAbsent(month, k -> new DashboardStats.MonthlySales(month, 0.0, 0));
            DashboardStats.MonthlySales ms = monthlyMap.get(month);
            ms.setSales(ms.getSales() + order.getTotalPrice());
            ms.setOrderCount(ms.getOrderCount() + 1);
        }

        stats.setMonthlySales(new ArrayList<>(monthlyMap.values()));

        return ApiResponse.success(stats);
    }
}
