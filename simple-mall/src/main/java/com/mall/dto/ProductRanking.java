package com.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRanking {
    private Long productId;
    private String productName;
    private Integer totalQuantity;
    private Double totalSales;
}
