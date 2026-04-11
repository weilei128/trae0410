package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.dto.OrderRequest;
import com.mall.entity.Order;
import com.mall.entity.User;
import com.mall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping
    public ApiResponse<List<Order>> getAllOrders(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ApiResponse.error("Please login first");
        }
        if (user.isAdmin()) {
            return ApiResponse.success(orderService.findAll());
        }
        return ApiResponse.success(orderService.findByUserId(user.getId()));
    }

    @GetMapping("/my")
    public ApiResponse<List<Order>> getMyOrders(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ApiResponse.error("Please login first");
        }
        return ApiResponse.success(orderService.findByUserId(user.getId()));
    }

    @PostMapping
    public ApiResponse<Order> createOrder(@RequestBody OrderRequest request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ApiResponse.error("Please login first");
        }
        try {
            Order order = orderService.createOrder(user.getId(), request.getProductId(), request.getQuantity());
            return ApiResponse.success("Order created", order);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
