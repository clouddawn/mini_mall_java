package com.minimall.service;

import com.minimall.dto.ViewDtos.OrderItemView;
import com.minimall.dto.ViewDtos.OrderUserView;
import com.minimall.dto.ViewDtos.OrderView;
import com.minimall.entity.Order;
import com.minimall.entity.OrderItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class OrderViewAssembler {

    public OrderView build(Order order, User user, List<OrderItem> items, Map<Integer, Product> products) {
        List<OrderItemView> itemViews = items.stream()
                .map(i -> {
                    Product p = products.get(i.getProductId());
                    return new OrderItemView(i.getId(), i.getProductId(),
                            p == null ? null : p.getName(),
                            p == null ? null : p.getSlug(),
                            p == null ? null : p.getImage(),
                            i.getQuantity(),
                            i.getPrice());
                })
                .toList();
        OrderUserView userView = user == null
                ? null
                : new OrderUserView(user.getId(), user.getName(), user.getEmail());
        return new OrderView(order.getId(), order.getUserId(), order.getStatus(), order.getTotal(),
                order.getOriginalTotal(), order.getDiscountAmount(), order.getShippingName(),
                order.getShippingAddress(), order.getShippingPhone(), order.getCreatedAt(), order.getUpdatedAt(),
                userView, itemViews);
    }
}
