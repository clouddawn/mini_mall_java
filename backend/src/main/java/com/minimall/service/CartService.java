package com.minimall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.minimall.common.BizException;
import com.minimall.dto.CartDtos.AddCartRequest;
import com.minimall.dto.ViewDtos.CartItemView;
import com.minimall.dto.ViewDtos.CartView;
import com.minimall.entity.CartItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.mapper.CartItemMapper;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.UserMapper;
import com.minimall.service.MembershipService.Discount;
import com.minimall.service.MembershipService.Tier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final MembershipService membershipService;
    private final ViewFactory viewFactory;

    public CartService(CartItemMapper cartItemMapper, ProductMapper productMapper, UserMapper userMapper,
                       MembershipService membershipService, ViewFactory viewFactory) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.membershipService = membershipService;
        this.viewFactory = viewFactory;
    }

    public CartView getCart(Integer userId) {
        List<CartItem> items = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreatedAt));
        Map<Integer, Product> products = fetchProducts(items);
        List<CartItemView> views = items.stream()
                .map(i -> {
                    Product p = products.get(i.getProductId());
                    return new CartItemView(i.getId(), i.getProductId(),
                            p == null ? null : p.getName(),
                            p == null ? null : p.getSlug(),
                            p == null ? 0 : p.getPrice(),
                            p == null ? null : p.getImage(),
                            p == null ? 0 : p.getStock(),
                            i.getQuantity());
                })
                .toList();

        int originalTotal = items.stream()
                .mapToInt(i -> products.getOrDefault(i.getProductId(), new Product()).getPrice() * i.getQuantity())
                .sum();
        int itemCount = items.stream().mapToInt(CartItem::getQuantity).sum();

        User user = userMapper.selectById(userId);
        int level = user == null ? 0 : user.getMembershipLevel();
        Discount discount = membershipService.applyDiscount(originalTotal, level);
        Tier tier = membershipService.tierOf(level);
        return new CartView(views, itemCount, originalTotal, discount.discountedTotal(), discount.discountAmount(),
                viewFactory.tier(tier));
    }

    public void add(Integer userId, AddCartRequest request) {
        Product product = productMapper.selectById(request.productId());
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, request.productId()));
        int currentQty = existing == null ? 0 : existing.getQuantity();
        if (product.getStock() <= 0) {
            throw BizException.badRequest("商品已售罄");
        }
        if (currentQty + request.quantity() > product.getStock()) {
            throw BizException.badRequest("库存不足，最多还可购买 " + (product.getStock() - currentQty) + " 件");
        }
        if (existing == null) {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(request.productId());
            item.setQuantity(request.quantity());
            cartItemMapper.insert(item);
        } else {
            existing.setQuantity(currentQty + request.quantity());
            cartItemMapper.updateById(existing);
        }
    }

    public void updateQuantity(Integer userId, Integer itemId, Integer quantity) {
        CartItem item = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getId, itemId)
                .eq(CartItem::getUserId, userId));
        if (item == null) {
            throw BizException.notFound("条目不存在");
        }
        Product product = productMapper.selectById(item.getProductId());
        if (product != null && quantity > product.getStock()) {
            throw BizException.badRequest("库存不足，仅剩 " + product.getStock() + " 件");
        }
        item.setQuantity(quantity);
        cartItemMapper.updateById(item);
    }

    public void remove(Integer userId, Integer itemId) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getId, itemId)
                .eq(CartItem::getUserId, userId));
    }

    private Map<Integer, Product> fetchProducts(List<CartItem> items) {
        if (items.isEmpty()) {
            return Map.of();
        }
        List<Integer> ids = items.stream().map(CartItem::getProductId).distinct().toList();
        return productMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
    }
}
