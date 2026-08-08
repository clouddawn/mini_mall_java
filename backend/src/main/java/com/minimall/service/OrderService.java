package com.minimall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.minimall.common.BizException;
import com.minimall.common.OrderStatuses;
import com.minimall.dto.ShippingRequest;
import com.minimall.dto.ViewDtos.OrderView;
import com.minimall.entity.CartItem;
import com.minimall.entity.Order;
import com.minimall.entity.OrderItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.mapper.CartItemMapper;
import com.minimall.mapper.OrderItemMapper;
import com.minimall.mapper.OrderMapper;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.UserMapper;
import com.minimall.service.MembershipService.Discount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final MembershipService membershipService;
    private final OrderViewAssembler orderViewAssembler;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartItemMapper cartItemMapper,
                        ProductMapper productMapper, UserMapper userMapper, MembershipService membershipService,
                        OrderViewAssembler orderViewAssembler) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.membershipService = membershipService;
        this.orderViewAssembler = orderViewAssembler;
    }

    @Transactional
    public Integer place(Integer userId, ShippingRequest shipping) {
        List<CartItem> cartItems = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId));
        if (cartItems.isEmpty()) {
            throw BizException.badRequest("购物车是空的");
        }

        List<Integer> productIds = cartItems.stream().map(CartItem::getProductId).distinct().toList();
        Map<Integer, Product> products = productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        User user = userMapper.selectById(userId);
        int originalTotal = cartItems.stream()
                .mapToInt(i -> products.getOrDefault(i.getProductId(), new Product()).getPrice() * i.getQuantity())
                .sum();
        Discount discount = membershipService.applyDiscount(originalTotal, user == null ? 0 : user.getMembershipLevel());

        for (CartItem item : cartItems) {
            int affected = productMapper.decrementStock(item.getProductId(), item.getQuantity());
            if (affected == 0) {
                Product current = productMapper.selectById(item.getProductId());
                String name = products.getOrDefault(item.getProductId(), new Product()).getName();
                throw BizException.badRequest("《" + name + "》库存不足，仅剩 "
                        + (current == null ? 0 : current.getStock()) + " 件");
            }
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatuses.PENDING);
        order.setTotal(discount.discountedTotal());
        order.setOriginalTotal(discount.discountAmount() > 0 ? originalTotal : null);
        order.setDiscountAmount(discount.discountAmount());
        order.setShippingName(shipping.name().trim());
        order.setShippingAddress(shipping.address().trim());
        order.setShippingPhone(shipping.phone().trim());
        orderMapper.insert(order);

        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.getProductId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(products.getOrDefault(item.getProductId(), new Product()).getPrice());
            orderItemMapper.insert(orderItem);
        }

        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        return order.getId();
    }

    public List<OrderView> list(Integer userId) {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt));
        return buildViews(orders);
    }

    public OrderView detail(Integer userId, Integer orderId) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getUserId, userId));
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        return buildViews(List.of(order)).get(0);
    }

    @Transactional
    public void pay(Integer userId, Integer orderId) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getUserId, userId));
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (!OrderStatuses.PENDING.equals(order.getStatus())) {
            throw BizException.badRequest("当前状态不可支付");
        }

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(OrderStatuses.PAID);
        orderMapper.updateById(update);

        User user = userMapper.selectById(userId);
        int newTotalSpent = user.getTotalSpent() + order.getTotal();
        int newLevel = membershipService.levelOf(newTotalSpent);
        User userUpdate = new User();
        userUpdate.setId(userId);
        userUpdate.setTotalSpent(newTotalSpent);
        userUpdate.setMembershipLevel(newLevel);
        userMapper.updateById(userUpdate);
    }

    @Transactional
    public void cancel(Integer userId, Integer orderId) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId)
                .eq(Order::getUserId, userId));
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        String oldStatus = order.getStatus();
        if (!OrderStatuses.PENDING.equals(oldStatus) && !OrderStatuses.PAID.equals(oldStatus)) {
            throw BizException.badRequest("已发货或已完成的订单不能取消");
        }

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        Order update = new Order();
        update.setId(orderId);
        update.setStatus(OrderStatuses.CANCELLED);
        orderMapper.updateById(update);

        for (OrderItem item : items) {
            productMapper.incrementStock(item.getProductId(), item.getQuantity());
        }

        if (OrderStatuses.PAID.equals(oldStatus)) {
            User user = userMapper.selectById(userId);
            int newTotalSpent = Math.max(0, user.getTotalSpent() - order.getTotal());
            int newLevel = membershipService.levelOf(newTotalSpent);
            User userUpdate = new User();
            userUpdate.setId(userId);
            userUpdate.setTotalSpent(newTotalSpent);
            userUpdate.setMembershipLevel(newLevel);
            userMapper.updateById(userUpdate);
        }
    }

    private List<OrderView> buildViews(List<Order> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        List<Integer> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, orderIds));
        List<Integer> productIds = items.stream().map(OrderItem::getProductId).distinct().toList();
        Map<Integer, Product> products = productIds.isEmpty()
                ? Map.of()
                : productMapper.selectBatchIds(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Integer> userIds = orders.stream().map(Order::getUserId).distinct().toList();
        Map<Integer, User> users = userIds.isEmpty()
                ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Integer, List<OrderItem>> itemsByOrder = items.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));
        List<OrderView> views = new ArrayList<>();
        for (Order order : orders) {
            views.add(orderViewAssembler.build(order, users.get(order.getUserId()),
                    itemsByOrder.getOrDefault(order.getId(), List.of()), products));
        }
        return views;
    }
}
