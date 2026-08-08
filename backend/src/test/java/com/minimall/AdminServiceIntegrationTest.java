package com.minimall;

import com.minimall.common.BizException;
import com.minimall.dto.AdminDtos.CategoryRequest;
import com.minimall.dto.AdminDtos.ProductRequest;
import com.minimall.dto.AdminDtos.StatusRequest;
import com.minimall.dto.AdminDtos.UpdateUserRequest;
import com.minimall.dto.ViewDtos.AdminStatsView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.entity.Category;
import com.minimall.entity.Order;
import com.minimall.entity.OrderItem;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.mapper.CategoryMapper;
import com.minimall.mapper.OrderItemMapper;
import com.minimall.mapper.OrderMapper;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.UserMapper;
import com.minimall.service.AdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminServiceIntegrationTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Test
    void 商品增删改与重复标识拦截() {
        Category category = createCategory("admin-cat-1");
        ProductView created = adminService.createProduct(new ProductRequest(
                "测试商品", "admin-product-1", "描述", 1000, 5, category.getId(), null));
        assertThat(created.id()).isNotNull();

        assertThatThrownBy(() -> adminService.createProduct(new ProductRequest(
                "测试商品2", "admin-product-1", null, 1000, 5, category.getId(), null)))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("已被占用");

        adminService.updateProduct(created.id(), new ProductRequest(
                "测试商品改", "admin-product-1", "新描述", 2000, 8, category.getId(), null));
        Product updated = productMapper.selectById(created.id());
        assertThat(updated.getName()).isEqualTo("测试商品改");
        assertThat(updated.getPrice()).isEqualTo(2000);

        adminService.deleteProduct(created.id());
        assertThat(productMapper.selectById(created.id())).isNull();
    }

    @Test
    void 已有订单记录的商品无法删除() {
        Category category = createCategory("admin-cat-2");
        Product product = createProduct("admin-product-2", category.getId(), 1000);
        User user = createUser("admin-user-2");
        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus("DELIVERED");
        order.setTotal(1000);
        order.setDiscountAmount(0);
        orderMapper.insert(order);
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setQuantity(1);
        item.setPrice(1000);
        orderItemMapper.insert(item);

        assertThatThrownBy(() -> adminService.deleteProduct(product.getId()))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("订单记录");
    }

    @Test
    void 分类增删改与删除保护() {
        CategoryRequest request = new CategoryRequest("新分类", "new-category", "描述", null);
        var created = adminService.createCategory(request);
        assertThat(created.id()).isNotNull();

        adminService.updateCategory(created.id(), new CategoryRequest("新分类改", "new-category", "描述2", null));
        assertThat(categoryMapper.selectById(created.id()).getName()).isEqualTo("新分类改");

        Category category = createCategory("admin-cat-3");
        createProduct("admin-product-3", category.getId(), 1000);
        assertThatThrownBy(() -> adminService.deleteCategory(category.getId()))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("商品");

        adminService.deleteCategory(created.id());
        assertThat(categoryMapper.selectById(created.id())).isNull();
    }

    @Test
    void 用户角色管理且不能降级自己() {
        User admin = createAdmin("admin-self");
        User user = createUser("admin-user-4");
        adminService.updateUser(admin.getId(), user.getId(), new UpdateUserRequest("改名用户", "ADMIN"));
        assertThat(userMapper.selectById(user.getId()).getRole()).isEqualTo("ADMIN");

        assertThatThrownBy(() -> adminService.updateUser(admin.getId(), admin.getId(),
                new UpdateUserRequest("管理员", "USER")))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("不能修改自己的角色");
        assertThatThrownBy(() -> adminService.deleteUser(admin.getId(), admin.getId()))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("不能删除自己");
    }

    @Test
    void 有订单的用户不能删除() {
        User admin = createAdmin("admin-self-2");
        User user = createUser("admin-user-5");
        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus("PENDING");
        order.setTotal(1000);
        order.setDiscountAmount(0);
        orderMapper.insert(order);

        assertThatThrownBy(() -> adminService.deleteUser(admin.getId(), user.getId()))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("无法删除");
    }

    @Test
    void 订单状态切换同步库存与累计金额() {
        User admin = createAdmin("admin-self-3");
        User user = createUser("admin-user-6");
        Category category = createCategory("admin-cat-4");
        Product product = createProduct("admin-product-4", category.getId(), 10000);
        product.setStock(3);
        productMapper.updateById(product);

        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus("PENDING");
        order.setTotal(10000);
        order.setDiscountAmount(0);
        orderMapper.insert(order);
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setQuantity(1);
        item.setPrice(10000);
        orderItemMapper.insert(item);
        productMapper.decrementStock(product.getId(), 1);

        adminService.updateOrderStatus(order.getId(), new StatusRequest("PAID"));
        assertThat(userMapper.selectById(user.getId()).getTotalSpent()).isEqualTo(10_000);
        assertThat(productMapper.selectById(product.getId()).getStock()).isEqualTo(2);

        adminService.updateOrderStatus(order.getId(), new StatusRequest("CANCELLED"));
        assertThat(userMapper.selectById(user.getId()).getTotalSpent()).isZero();
        assertThat(productMapper.selectById(product.getId()).getStock()).isEqualTo(3);

        adminService.updateOrderStatus(order.getId(), new StatusRequest("PAID"));
        assertThat(userMapper.selectById(user.getId()).getTotalSpent()).isEqualTo(10_000);
        assertThat(productMapper.selectById(product.getId()).getStock()).isEqualTo(2);
    }

    @Test
    void 仪表盘统计正确() {
        User admin = createAdmin("admin-self-4");
        createUser("admin-user-7");
        Category category = createCategory("admin-cat-5");
        createProduct("admin-product-5", category.getId(), 1000);
        AdminStatsView stats = adminService.stats();
        assertThat(stats.productCount()).isGreaterThanOrEqualTo(1);
        assertThat(stats.categoryCount()).isGreaterThanOrEqualTo(1);
        assertThat(stats.userCount()).isGreaterThanOrEqualTo(2);
        assertThat(stats.recentOrders()).isNotNull();
    }

    private User createUser(String name) {
        User user = new User();
        user.setEmail(name + "@minimall.dev");
        user.setName(name);
        user.setPassword(encoder.encode("password123"));
        user.setRole("USER");
        user.setTotalSpent(0);
        user.setMembershipLevel(0);
        userMapper.insert(user);
        return user;
    }

    private User createAdmin(String name) {
        User user = new User();
        user.setEmail(name + "@minimall.dev");
        user.setName(name);
        user.setPassword(encoder.encode("password123"));
        user.setRole("ADMIN");
        user.setTotalSpent(0);
        user.setMembershipLevel(0);
        userMapper.insert(user);
        return user;
    }

    private Category createCategory(String slug) {
        Category category = new Category();
        category.setName(slug + "-name");
        category.setSlug(slug);
        categoryMapper.insert(category);
        return category;
    }

    private Product createProduct(String slug, Integer categoryId, int price) {
        Product product = new Product();
        product.setName(slug);
        product.setSlug(slug);
        product.setPrice(price);
        product.setStock(5);
        product.setCategoryId(categoryId);
        productMapper.insert(product);
        return product;
    }
}
