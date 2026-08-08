package com.minimall.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class CartDtos {

    private CartDtos() {
    }

    public record AddCartRequest(
            @NotNull(message = "商品不能为空") Integer productId,
            @NotNull(message = "数量无效") @Min(value = 1, message = "数量无效") Integer quantity) {

        public AddCartRequest {
            if (quantity == null) {
                quantity = 1;
            }
        }
    }

    public record UpdateCartQuantityRequest(
            @NotNull(message = "数量无效") @Min(value = 1, message = "数量无效") Integer quantity) {
    }
}
