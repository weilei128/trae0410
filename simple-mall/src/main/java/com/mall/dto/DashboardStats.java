package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private Double monthlySales;
    private Long totalOrders;
    private Integer totalProducts;
    private Integer totalUsers;
    private List<SalesStats> dailySales;
    private List<ProductSalesStats> topProducts;
}
