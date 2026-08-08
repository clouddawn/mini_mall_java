package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.common.PageResult;
import com.minimall.dto.ViewDtos.CategoryView;
import com.minimall.dto.ViewDtos.HomeView;
import com.minimall.dto.ViewDtos.ProductDetailView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final ProductService productService;

    public ShopController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/home")
    public ApiResponse<HomeView> home() {
        return ApiResponse.ok(productService.home());
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<ProductView>> products(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(productService.list(q, category, page, size));
    }

    @GetMapping("/products/{slug}")
    public ApiResponse<ProductDetailView> productDetail(@PathVariable String slug) {
        return ApiResponse.ok(productService.detail(slug));
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryView>> categories() {
        return ApiResponse.ok(productService.categories());
    }
}
