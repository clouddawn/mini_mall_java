package com.minimall.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record ProductRequest(
            @NotBlank(message = "请输入商品名称") @Size(max = 100, message = "商品名称最长 100 字") String name,
            @NotBlank(message = "请输入商品标识") @Pattern(regexp = "^[a-z0-9-]+$", message = "仅支持小写字母、数字和连字符")
            @Size(max = 100, message = "商品标识最长 100 字") String slug,
            @Size(max = 2000, message = "商品描述最长 2000 字") String description,
            @NotNull(message = "价格必须为整数") @Min(value = 1, message = "价格至少 1 分")
            @Max(value = 99999999, message = "价格超出范围") Integer price,
            @NotNull(message = "库存必须为整数") @Min(value = 0, message = "库存不能为负")
            @Max(value = 99999, message = "库存超出范围") Integer stock,
            @NotNull(message = "请选择分类") Integer categoryId,
            @Size(max = 500, message = "图片地址过长") String image) {
    }

    public record CategoryRequest(
            @NotBlank(message = "请输入分类名称") @Size(max = 50, message = "分类名称最长 50 字") String name,
            @NotBlank(message = "请输入分类标识") @Pattern(regexp = "^[a-z0-9-]+$", message = "仅支持小写字母、数字和连字符")
            @Size(max = 100, message = "分类标识最长 100 字") String slug,
            @Size(max = 500, message = "分类描述最长 500 字") String description,
            @Size(max = 500, message = "图片地址过长") String image) {
    }

    public record UpdateUserRequest(
            @NotBlank(message = "请输入昵称") @Size(max = 30, message = "昵称最长 30 字") String name,
            @NotBlank(message = "请选择角色") @Pattern(regexp = "^(USER|ADMIN)$", message = "无效的角色") String role) {
    }

    public record StatusRequest(
            @NotBlank(message = "无效的状态") @Pattern(regexp = "^(PENDING|PAID|SHIPPED|DELIVERED|CANCELLED)$", message = "无效的状态")
            String status) {
    }
}
