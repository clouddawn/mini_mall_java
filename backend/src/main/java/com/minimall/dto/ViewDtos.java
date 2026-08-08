package com.minimall.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class ViewDtos {

    private ViewDtos() {
    }

    public record UserView(Integer id, String name, String email, String role, Integer totalSpent,
                           Integer membershipLevel, String tierName, Double tierRate, LocalDateTime createdAt) {
    }

    public record TierView(Integer level, String name, Integer threshold, Double rate) {
    }

    public record ProductView(Integer id, String name, String slug, String description, Integer price, String image,
                              Integer stock, Integer categoryId, String categoryName, String categorySlug,
                              LocalDateTime createdAt) {
    }

    public record ProductDetailView(ProductView product, List<ProductView> related) {
    }

    public record CategoryView(Integer id, String name, String slug, String description, String image,
                               Long productCount) {
    }

    public record HomeView(List<ProductView> featured, List<CategoryView> categories) {
    }

    public record CartItemView(Integer id, Integer productId, String name, String slug, Integer price, String image,
                               Integer stock, Integer quantity) {
    }

    public record CartView(List<CartItemView> items, Integer itemCount, Integer originalTotal,
                           Integer discountedTotal, Integer discountAmount, TierView tier) {
    }

    public record OrderItemView(Integer id, Integer productId, String name, String slug, String image,
                                Integer quantity, Integer price) {
    }

    public record OrderUserView(Integer id, String name, String email) {
    }

    public record OrderView(Integer id, Integer userId, String status, Integer total, Integer originalTotal,
                            Integer discountAmount, String shippingName, String shippingAddress, String shippingPhone,
                            LocalDateTime createdAt, LocalDateTime updatedAt, OrderUserView user,
                            List<OrderItemView> items) {
    }

    public record AdminStatsView(Long productCount, Long categoryCount, Long userCount, Long orderCount,
                                 Long pendingOrders, Integer revenue, List<OrderView> recentOrders) {
    }

    public record UserAdminView(Integer id, String name, String email, String role, Integer totalSpent,
                                Integer membershipLevel, String tierName, Double tierRate, LocalDateTime createdAt,
                                Long orderCount) {
    }

    public record UserDetailView(UserAdminView user, List<OrderView> orders) {
    }

    public record CreatedId(Integer id) {
    }

    public record UploadedImageView(String url) {
    }
}
