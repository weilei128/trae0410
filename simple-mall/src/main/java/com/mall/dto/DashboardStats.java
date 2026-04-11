package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Double totalSales;
    private Integer totalOrders;
    private Integer totalProducts;
    private Integer totalUsers;
    private List<ProductSales> topProducts;
    private List<MonthlySales> monthlySales;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSales {
        private Long productId;
        private String productName;
        private Integer quantity;
        private Double sales;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlySales {
        private String month;
        private Double sales;
        private Integer orderCount;
    }
}
