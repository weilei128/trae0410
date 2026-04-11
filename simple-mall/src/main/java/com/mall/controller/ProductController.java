package com.mall.controller;

import com.mall.dto.ApiResponse;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    @Autowired
    private ProductService productService;

    @GetMapping
    public ApiResponse<List<Product>> getAllProducts() {
        return ApiResponse.success(productService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> getProduct(@PathVariable Long id) {
        return productService.findById(id)
            .map(ApiResponse::success)
            .orElse(ApiResponse.error("Product not found"));
    }

    @PostMapping
    public ApiResponse<Product> addProduct(@RequestBody Product product, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        return ApiResponse.success("Product added", productService.save(product));
    }

    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @RequestBody Product product, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        product.setId(id);
        return ApiResponse.success("Product updated", productService.save(product));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return ApiResponse.error("Admin access required");
        }
        productService.deleteById(id);
        return ApiResponse.success("Product deleted", null);
    }
}
