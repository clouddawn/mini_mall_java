package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.common.CurrentUser;
import com.minimall.dto.CartDtos.AddCartRequest;
import com.minimall.dto.CartDtos.UpdateCartQuantityRequest;
import com.minimall.dto.ViewDtos.CartView;
import com.minimall.security.CurrentUserHolder;
import com.minimall.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartView> cart() {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(cartService.getCart(current.id()));
    }

    @PostMapping
    public ApiResponse<Void> add(@Valid @RequestBody AddCartRequest request) {
        CurrentUser current = CurrentUserHolder.get();
        cartService.add(current.id(), request);
        return ApiResponse.ok();
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<Void> updateQuantity(@PathVariable Integer itemId,
                                            @Valid @RequestBody UpdateCartQuantityRequest request) {
        CurrentUser current = CurrentUserHolder.get();
        cartService.updateQuantity(current.id(), itemId, request.quantity());
        return ApiResponse.ok();
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<Void> remove(@PathVariable Integer itemId) {
        CurrentUser current = CurrentUserHolder.get();
        cartService.remove(current.id(), itemId);
        return ApiResponse.ok();
    }
}
