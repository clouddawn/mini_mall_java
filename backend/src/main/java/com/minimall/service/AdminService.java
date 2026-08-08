package com.minimall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minimall.common.BizException;
import com.minimall.common.OrderStatuses;
import com.minimall.common.PageResult;
import com.minimall.dto.AdminDtos.CategoryRequest;
import com.minimall.dto.AdminDtos.ProductRequest;
import com.minimall.dto.AdminDtos.StatusRequest;
import com.minimall.dto.AdminDtos.UpdateUserRequest;
import com.minimall.dto.ViewDtos.AdminStatsView;
import com.minimall.dto.ViewDtos.CategoryView;
import com.minimall.dto.ViewDtos.OrderView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.dto.ViewDtos.UserAdminView;
import com.minimall.dto.ViewDtos.UserDetailView;
import com.minimall.entity.CartItem;
import com.minimall.entity.Category;
import com.minimall.entity.Order;
import com.minimall.entity.OrderItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.mapper.CartItemMapper;
import com.minimall.mapper.CategoryMapper;
import com.minimall.mapper.OrderItemMapper;
import com.minimall.mapper.OrderMapper;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.UserMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final MembershipService membershipService;
    private final ViewFactory viewFactory;
    private final OrderViewAssembler orderViewAssembler;

    public AdminService(ProductMapper productMapper, CategoryMapper categoryMapper, UserMapper userMapper,
                        OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartItemMapper cartItemMapper,
                        MembershipService membershipService, ViewFactory viewFactory,
                        OrderViewAssembler orderViewAssembler) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartItemMapper = cartItemMapper;
        this.membershipService = membershipService;
        this.viewFactory = viewFactory;
        this.orderViewAssembler = orderViewAssembler;
    }

    public AdminStatsView stats() {
        Long productCount = productMapper.selectCount(null);
        Long categoryCount = categoryMapper.selectCount(null);
        Long userCount = userMapper.selectCount(null);
        Long orderCount = orderMapper.selectCount(null);
        Long pendingOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatuses.PENDING));
        Integer revenue = orderMapper.sumTotalNonCancelled();
        List<Order> recent = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreatedAt)
                .last("LIMIT 6"));
        return new AdminStatsView(productCount, categoryCount, userCount, orderCount, pendingOrders,
                revenue == null ? 0 : revenue, buildViews(recent));
    }

    public PageResult<ProductView> products(int page, int size) {
        int safeSize = Math.min(100, Math.max(1, size));
        long total = productMapper.selectCount(null);
        long totalPages = Math.max(1, (total + safeSize - 1) / safeSize);
        int safePage = Math.min(Math.max(1, page), (int) totalPages);
        Page<Product> pageResult = productMapper.selectPage(new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<Product>().orderByDesc(Product::getCreatedAt));
        List<ProductView> views = toProductViews(pageResult.getRecords());
        return new PageResult<>(views, total, safePage, safeSize, totalPages);
    }

    public ProductView productDetail(Integer id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        Category category = categoryMapper.selectById(product.getCategoryId());
        return viewFactory.product(product, category);
    }

    public ProductView createProduct(ProductRequest request) {
        checkProductUniqueness(request.slug().trim(), null);
        Category category = categoryMapper.selectById(request.categoryId());
        if (category == null) {
            throw BizException.badRequest("分类不存在");
        }
        Product product = toProduct(request, new Product());
        productMapper.insert(product);
        return viewFactory.product(product, category);
    }

    public ProductView updateProduct(Integer id, ProductRequest request) {
        Product existing = productMapper.selectById(id);
        if (existing == null) {
            throw BizException.notFound("商品不存在");
        }
        checkProductUniqueness(request.slug().trim(), id);
        Category category = categoryMapper.selectById(request.categoryId());
        if (category == null) {
            throw BizException.badRequest("分类不存在");
        }
        Product product = toProduct(request, existing);
        productMapper.updateById(product);
        return viewFactory.product(product, category);
    }

    public void deleteProduct(Integer id) {
        try {
            productMapper.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw BizException.conflict("该商品已有订单记录，无法删除");
        }
    }

    public List<CategoryView> categories() {
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getName));
        return categories.stream()
                .map(c -> viewFactory.category(c, productMapper.selectCount(
                        new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, c.getId()))))
                .toList();
    }

    public CategoryView categoryDetail(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw BizException.notFound("分类不存在");
        }
        long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, id));
        return viewFactory.category(category, count);
    }

    public CategoryView createCategory(CategoryRequest request) {
        checkCategoryUniqueness(request.name().trim(), request.slug().trim(), null);
        Category category = toCategory(request, new Category());
        categoryMapper.insert(category);
        return viewFactory.category(category, 0);
    }

    public CategoryView updateCategory(Integer id, CategoryRequest request) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw BizException.notFound("分类不存在");
        }
        checkCategoryUniqueness(request.name().trim(), request.slug().trim(), id);
        Category category = toCategory(request, existing);
        categoryMapper.updateById(category);
        long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, id));
        return viewFactory.category(category, count);
    }

    public void deleteCategory(Integer id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw BizException.notFound("分类不存在");
        }
        Long count = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, id));
        if (count > 0) {
            throw BizException.conflict("该分类下还有 " + count + " 件商品，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    public List<OrderView> orders() {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreatedAt));
        return buildViews(orders);
    }

    public OrderView orderDetail(Integer orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        return buildViews(List.of(order)).get(0);
    }

    @Transactional
    public void updateOrderStatus(Integer orderId, StatusRequest request) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        String newStatus = request.status();
        if (!OrderStatuses.isValid(newStatus)) {
            throw BizException.badRequest("无效的状态");
        }
        String oldStatus = order.getStatus();

        Order update = new Order();
        update.setId(orderId);
        update.setStatus(newStatus);
        orderMapper.updateById(update);

        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            if (OrderStatuses.isCancelled(newStatus) && !OrderStatuses.isCancelled(oldStatus)) {
                productMapper.incrementStock(item.getProductId(), item.getQuantity());
            } else if (!OrderStatuses.isCancelled(newStatus) && OrderStatuses.isCancelled(oldStatus)) {
                productMapper.decrementStockUnchecked(item.getProductId(), item.getQuantity());
            }
        }

        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            int newTotalSpent = user.getTotalSpent();
            if (OrderStatuses.PAID.equals(newStatus) && !OrderStatuses.PAID.equals(oldStatus)) {
                newTotalSpent += order.getTotal();
            } else if (OrderStatuses.CANCELLED.equals(newStatus) && OrderStatuses.PAID.equals(oldStatus)) {
                newTotalSpent = Math.max(0, newTotalSpent - order.getTotal());
            }
            if (newTotalSpent != user.getTotalSpent()) {
                int newLevel = membershipService.levelOf(newTotalSpent);
                User userUpdate = new User();
                userUpdate.setId(user.getId());
                userUpdate.setTotalSpent(newTotalSpent);
                userUpdate.setMembershipLevel(newLevel);
                userMapper.updateById(userUpdate);
            }
        }
    }

    public List<UserAdminView> users() {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().orderByDesc(User::getCreatedAt));
        return users.stream()
                .map(u -> viewFactory.adminUser(u, orderMapper.selectCount(
                        new LambdaQueryWrapper<Order>().eq(Order::getUserId, u.getId()))))
                .toList();
    }

    public UserDetailView userDetail(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedAt)
                .last("LIMIT 10"));
        Long orderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
        return new UserDetailView(viewFactory.adminUser(user, orderCount), buildViews(orders));
    }

    public void updateUser(Integer adminId, Integer userId, UpdateUserRequest request) {
        if (userId.equals(adminId) && !"ADMIN".equals(request.role())) {
            throw BizException.badRequest("不能修改自己的角色");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        String name = request.name().trim();
        if (!name.equals(user.getName())) {
            Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getName, name)
                    .ne(User::getId, userId));
            if (exists > 0) {
                throw BizException.conflict("该昵称已被其他用户使用");
            }
        }
        User update = new User();
        update.setId(userId);
        update.setName(name);
        update.setRole(request.role());
        userMapper.updateById(update);
    }

    public void deleteUser(Integer adminId, Integer userId) {
        if (userId.equals(adminId)) {
            throw BizException.badRequest("不能删除自己的账号");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        Long orders = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
        Long cartItems = cartItemMapper.selectCount(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        if (orders > 0 || cartItems > 0) {
            throw BizException.conflict("该用户有 " + orders + " 笔订单、" + cartItems + " 件购物车商品，无法删除");
        }
        try {
            userMapper.deleteById(userId);
        } catch (DataIntegrityViolationException ex) {
            throw BizException.conflict("该用户存在关联数据，无法删除");
        }
    }

    private void checkProductUniqueness(String slug, Integer excludeId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>().eq(Product::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(Product::getId, excludeId);
        }
        if (productMapper.selectCount(wrapper) > 0) {
            throw BizException.conflict("商品标识已被占用");
        }
    }

    private void checkCategoryUniqueness(String name, String slug, Integer excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .or()
                .eq(Category::getSlug, slug);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw BizException.conflict("分类名称或标识已存在");
        }
    }

    private Product toProduct(ProductRequest request, Product target) {
        target.setName(request.name().trim());
        target.setSlug(request.slug().trim());
        target.setDescription(blankToNull(request.description()));
        target.setPrice(request.price());
        target.setStock(request.stock());
        target.setCategoryId(request.categoryId());
        target.setImage(blankToNull(request.image()));
        return target;
    }

    private Category toCategory(CategoryRequest request, Category target) {
        target.setName(request.name().trim());
        target.setSlug(request.slug().trim());
        target.setDescription(blankToNull(request.description()));
        target.setImage(blankToNull(request.image()));
        return target;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private List<ProductView> toProductViews(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        List<Integer> categoryIds = products.stream().map(Product::getCategoryId).distinct().toList();
        Map<Integer, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        return products.stream().map(p -> viewFactory.product(p, categoryMap.get(p.getCategoryId()))).toList();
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
