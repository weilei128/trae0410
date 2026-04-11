package com.mall.service;

import com.mall.dto.ProductRanking;
import com.mall.dto.SalesStats;
import com.mall.entity.Order;
import com.mall.entity.Product;
import com.mall.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order createOrder(Long userId, Long productId, Integer quantity) {
        Product product = productService.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice() * quantity);

        productService.updateStock(productId, quantity);
        return orderRepository.save(order);
    }

    public SalesStats getMonthlySales(int year, int month) {
        List<Order> allOrders = orderRepository.findAll();
        
        Double totalSales = allOrders.stream()
            .filter(o -> {
                LocalDateTime orderTime = o.getOrderTime();
                return orderTime.getYear() == year && orderTime.getMonthValue() == month;
            })
            .mapToDouble(Order::getTotalPrice)
            .sum();
        
        Integer orderCount = (int) allOrders.stream()
            .filter(o -> {
                LocalDateTime orderTime = o.getOrderTime();
                return orderTime.getYear() == year && orderTime.getMonthValue() == month;
            })
            .count();
        
        String monthStr = String.format("%d-%02d", year, month);
        return new SalesStats(monthStr, totalSales, orderCount);
    }

    public List<SalesStats> getRecentMonthsSales(int months) {
        List<SalesStats> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = 0; i < months; i++) {
            LocalDateTime date = now.minusMonths(i);
            SalesStats stats = getMonthlySales(date.getYear(), date.getMonthValue());
            result.add(stats);
        }
        
        Collections.reverse(result);
        return result;
    }

    public List<ProductRanking> getProductRanking(int limit) {
        List<Order> allOrders = orderRepository.findAll();
        
        Map<Long, ProductRanking> rankingMap = new HashMap<>();
        
        for (Order order : allOrders) {
            Long productId = order.getProductId();
            ProductRanking ranking = rankingMap.getOrDefault(productId, 
                new ProductRanking(productId, order.getProductName(), 0, 0.0));
            
            ranking.setTotalQuantity(ranking.getTotalQuantity() + order.getQuantity());
            ranking.setTotalSales(ranking.getTotalSales() + order.getTotalPrice());
            
            rankingMap.put(productId, ranking);
        }
        
        return rankingMap.values().stream()
            .sorted((a, b) -> b.getTotalQuantity().compareTo(a.getTotalQuantity()))
            .limit(limit)
            .collect(Collectors.toList());
    }
}
