package com.minimall;

import com.minimall.common.BizException;
import com.minimall.dto.CartDtos.AddCartRequest;
import com.minimall.dto.ShippingRequest;
import com.minimall.dto.ViewDtos.OrderView;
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
import com.minimall.service.CartService;
import com.minimall.service.OrderService;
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
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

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
    void 下单扣库存生成快照并清空购物车() {
        User user = createUser("order1", 1);
        Product p1 = createProduct("order-p1", 10000, 10);
        Product p2 = createProduct("order-p2", 5000, 10);
        cartService.add(user.getId(), new AddCartRequest(p1.getId(), 2));
        cartService.add(user.getId(), new AddCartRequest(p2.getId(), 1));

        Integer orderId = orderService.place(user.getId(),
                new ShippingRequest("张三", "上海市静安区示例路 1 号", "13800000000"));

        assertThat(productMapper.selectById(p1.getId()).getStock()).isEqualTo(8);
        assertThat(productMapper.selectById(p2.getId()).getStock()).isEqualTo(9);
        assertThat(cartService.getCart(user.getId()).items()).isEmpty();

        OrderView view = orderService.detail(user.getId(), orderId);
        assertThat(view.status()).isEqualTo("PENDING");
        // 原价 25000，心悦1 98 折 → 24500
        assertThat(view.originalTotal()).isEqualTo(25_000);
        assertThat(view.discountAmount()).isEqualTo(500);
        assertThat(view.total()).isEqualTo(24_500);
        assertThat(view.items()).hasSize(2);
        assertThat(view.items().get(0).price()).isEqualTo(10_000);
    }

    @Test
    void 库存不足时下单失败且全部回滚() {
        User user = createUser("order2", 0);
        Product p1 = createProduct("order-p3", 10000, 10);
        Product p2 = createProduct("order-p4", 5000, 10);
        cartService.add(user.getId(), new AddCartRequest(p1.getId(), 5));
        cartService.add(user.getId(), new AddCartRequest(p2.getId(), 1));
        // 模拟下单前库存被其他订单消耗，触发超卖保护
        productMapper.decrementStock(p1.getId(), 9);

        assertThatThrownBy(() -> orderService.place(user.getId(),
                new ShippingRequest("张三", "上海市静安区示例路 1 号", "13800000000")))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("库存不足");

        assertThat(productMapper.selectById(p1.getId()).getStock()).isEqualTo(1);
        assertThat(productMapper.selectById(p2.getId()).getStock()).isEqualTo(10);
        assertThat(cartService.getCart(user.getId()).items()).hasSize(2);
    }

    @Test
    void 支付累计消费并升级会员() {
        User user = createUser("order5", 0);
        Product product = createProduct("order-p5", 900000, 5);
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 1));
        Integer orderId = orderService.place(user.getId(),
                new ShippingRequest("张三", "上海市静安区示例路 1 号", "13800000000"));

        orderService.pay(user.getId(), orderId);

        User updated = userMapper.selectById(user.getId());
        assertThat(updated.getTotalSpent()).isEqualTo(900_000);
        assertThat(updated.getMembershipLevel()).isEqualTo(1);
        assertThat(orderService.detail(user.getId(), orderId).status()).isEqualTo("PAID");
    }

    @Test
    void 取消待支付订单归还库存但不影响累计() {
        User user = createUser("order6", 0);
        Product product = createProduct("order-p6", 10000, 5);
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 2));
        Integer orderId = orderService.place(user.getId(),
                new ShippingRequest("张三", "上海市静安区示例路 1 号", "13800000000"));

        orderService.cancel(user.getId(), orderId);

        assertThat(productMapper.selectById(product.getId()).getStock()).isEqualTo(5);
        assertThat(userMapper.selectById(user.getId()).getTotalSpent()).isZero();
        assertThat(orderService.detail(user.getId(), orderId).status()).isEqualTo("CANCELLED");
    }

    @Test
    void 取消已支付订单回退累计并可能降级() {
        User user = createUser("order7", 0);
        user.setTotalSpent(810_000);
        user.setMembershipLevel(1);
        userMapper.updateById(user);
        Product product = createProduct("order-p7", 10000, 5);
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 1));
        Integer orderId = orderService.place(user.getId(),
                new ShippingRequest("张三", "上海市静安区示例路 1 号", "13800000000"));
        orderService.pay(user.getId(), orderId);

        orderService.cancel(user.getId(), orderId);

        User updated = userMapper.selectById(user.getId());
        assertThat(updated.getTotalSpent()).isEqualTo(810_000);
        assertThat(updated.getMembershipLevel()).isEqualTo(1);
        assertThat(productMapper.selectById(product.getId()).getStock()).isEqualTo(5);
    }

    @Test
    void 发货或完成状态不能取消() {
        User user = createUser("order8", 0);
        Order order = createOrder(user.getId(), "SHIPPED", 1000);
        assertThatThrownBy(() -> orderService.cancel(user.getId(), order.getId()))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("不能取消");
    }

    private Order createOrder(Integer userId, String status, int total) {
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(status);
        order.setTotal(total);
        order.setDiscountAmount(0);
        orderMapper.insert(order);
        return order;
    }

    private User createUser(String name, int level) {
        User user = new User();
        user.setEmail(name + "@minimall.dev");
        user.setName(name);
        user.setPassword(encoder.encode("password123"));
        user.setRole("USER");
        user.setTotalSpent(0);
        user.setMembershipLevel(level);
        userMapper.insert(user);
        return user;
    }

    private Product createProduct(String slug, int price, int stock) {
        Category category = new Category();
        category.setName(slug + "-cat");
        category.setSlug(slug + "-cat-slug");
        categoryMapper.insert(category);
        Product product = new Product();
        product.setName(slug);
        product.setSlug(slug);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategoryId(category.getId());
        productMapper.insert(product);
        return product;
    }
}
