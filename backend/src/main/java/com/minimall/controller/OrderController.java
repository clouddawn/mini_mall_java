package com.minimall.controller;

import com.minimall.common.ApiResponse;
import com.minimall.common.CurrentUser;
import com.minimall.dto.ShippingRequest;
import com.minimall.dto.ViewDtos.CreatedId;
import com.minimall.dto.ViewDtos.OrderView;
import com.minimall.security.CurrentUserHolder;
import com.minimall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<CreatedId> place(@Valid @RequestBody ShippingRequest request) {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(new CreatedId(orderService.place(current.id(), request)));
    }

    @GetMapping
    public ApiResponse<List<OrderView>> orders() {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(orderService.list(current.id()));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderView> detail(@PathVariable Integer orderId) {
        CurrentUser current = CurrentUserHolder.get();
        return ApiResponse.ok(orderService.detail(current.id(), orderId));
    }

    @PostMapping("/{orderId}/pay")
    public ApiResponse<Void> pay(@PathVariable Integer orderId) {
        CurrentUser current = CurrentUserHolder.get();
        orderService.pay(current.id(), orderId);
        return ApiResponse.ok();
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Integer orderId) {
        CurrentUser current = CurrentUserHolder.get();
        orderService.cancel(current.id(), orderId);
        return ApiResponse.ok();
    }
}
