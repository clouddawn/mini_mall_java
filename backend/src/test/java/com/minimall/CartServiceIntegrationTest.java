package com.minimall;

import com.minimall.common.BizException;
import com.minimall.dto.CartDtos.AddCartRequest;
import com.minimall.dto.ViewDtos.CartView;
import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.mapper.CategoryMapper;
import com.minimall.mapper.ProductMapper;
import com.minimall.mapper.UserMapper;
import com.minimall.service.CartService;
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
class CartServiceIntegrationTest {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Test
    void 加购成功并累加数量() {
        User user = createUser("cart1", 0);
        Product product = createProduct("cart-product-1", 10000, 10);

        cartService.add(user.getId(), new AddCartRequest(product.getId(), 1));
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 2));

        CartView cart = cartService.getCart(user.getId());
        assertThat(cart.items()).hasSize(1);
        assertThat(cart.items().get(0).quantity()).isEqualTo(3);
        assertThat(cart.originalTotal()).isEqualTo(30_000);
        assertThat(cart.itemCount()).isEqualTo(3);
    }

    @Test
    void 加购超过库存被拒绝() {
        User user = createUser("cart2", 0);
        Product product = createProduct("cart-product-2", 10000, 3);

        cartService.add(user.getId(), new AddCartRequest(product.getId(), 3));
        assertThatThrownBy(() -> cartService.add(user.getId(), new AddCartRequest(product.getId(), 1)))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("库存不足");
        assertThatThrownBy(() -> cartService.add(user.getId(), new AddCartRequest(product.getId(), 99)))
                .isInstanceOf(BizException.class);
    }

    @Test
    void 会员等级折扣在购物车预览中生效() {
        User user = createUser("cart3", 1);
        Product product = createProduct("cart-product-3", 10000, 10);
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 1));

        CartView cart = cartService.getCart(user.getId());
        assertThat(cart.originalTotal()).isEqualTo(10_000);
        assertThat(cart.discountedTotal()).isEqualTo(9_800);
        assertThat(cart.discountAmount()).isEqualTo(200);
        assertThat(cart.tier().level()).isEqualTo(1);
    }

    @Test
    void 更新数量与删除条目() {
        User user = createUser("cart4", 0);
        Product product = createProduct("cart-product-4", 10000, 5);
        cartService.add(user.getId(), new AddCartRequest(product.getId(), 2));
        Integer itemId = cartService.getCart(user.getId()).items().get(0).id();

        cartService.updateQuantity(user.getId(), itemId, 4);
        assertThat(cartService.getCart(user.getId()).items().get(0).quantity()).isEqualTo(4);

        assertThatThrownBy(() -> cartService.updateQuantity(user.getId(), itemId, 6))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("库存不足");

        cartService.remove(user.getId(), itemId);
        assertThat(cartService.getCart(user.getId()).items()).isEmpty();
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
