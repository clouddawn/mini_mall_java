package com.minimall.service;

import com.minimall.common.OrderStatuses;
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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class SeedRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedRunner.class);

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartItemMapper cartItemMapper;
    private final boolean enabled;

    public SeedRunner(UserMapper userMapper, CategoryMapper categoryMapper, ProductMapper productMapper,
                      OrderMapper orderMapper, OrderItemMapper orderItemMapper, CartItemMapper cartItemMapper,
                      @Value("${app.seed.enabled:true}") boolean enabled) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartItemMapper = cartItemMapper;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        Long users = userMapper.selectCount(null);
        Long categories = categoryMapper.selectCount(null);
        if (users > 0 || categories > 0) {
            log.info("数据库已有数据，跳过种子写入");
            return;
        }
        log.info("开始写入种子数据");

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        User admin = new User();
        admin.setEmail("admin@minimall.dev");
        admin.setName("管理员");
        admin.setPassword(encoder.encode("admin123"));
        admin.setRole("ADMIN");
        admin.setTotalSpent(0);
        admin.setMembershipLevel(0);
        userMapper.insert(admin);

        User demo = new User();
        demo.setEmail("user@minimall.dev");
        demo.setName("演示用户");
        demo.setPassword(encoder.encode("user123"));
        demo.setRole("USER");
        demo.setTotalSpent(0);
        demo.setMembershipLevel(0);
        userMapper.insert(demo);

        List<SeedCategory> seedCategories = seedCategories();
        for (SeedCategory seedCategory : seedCategories) {
            Category category = new Category();
            category.setName(seedCategory.name());
            category.setSlug(seedCategory.slug());
            category.setDescription(seedCategory.description());
            categoryMapper.insert(category);

            for (int i = 0; i < seedCategory.products().size(); i++) {
                SeedProduct seedProduct = seedCategory.products().get(i);
                String slug = seedCategory.slug() + "-" + (i + 1);
                Product product = new Product();
                product.setName(seedProduct.name());
                product.setSlug(slug);
                product.setDescription(seedProduct.description());
                product.setPrice(seedProduct.price());
                product.setStock(seedProduct.stock());
                product.setCategoryId(category.getId());
                product.setImage("/images/products/" + slug + ".svg");
                productMapper.insert(product);
            }
        }

        List<Product> samples = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .orderByAsc(Product::getId)
                .last("LIMIT 3"));

        CartItem cartItem = new CartItem();
        cartItem.setUserId(demo.getId());
        cartItem.setProductId(samples.get(0).getId());
        cartItem.setQuantity(1);
        cartItemMapper.insert(cartItem);

        int orderATotal = samples.stream().mapToInt(Product::getPrice).sum();
        Order orderA = new Order();
        orderA.setUserId(demo.getId());
        orderA.setStatus(OrderStatuses.DELIVERED);
        orderA.setTotal(orderATotal);
        orderA.setShippingName("演示用户");
        orderA.setShippingAddress("上海市静安区示例路 1 号 101 室");
        orderA.setShippingPhone("13800000000");
        orderMapper.insert(orderA);
        for (Product p : samples) {
            insertOrderItem(orderA.getId(), p, 1);
            productMapper.decrementStock(p.getId(), 1);
        }

        int originalTotal = 800_000;
        int orderBTotal = (int) Math.floor(originalTotal * 0.98);
        Order orderB = new Order();
        orderB.setUserId(demo.getId());
        orderB.setStatus(OrderStatuses.DELIVERED);
        orderB.setTotal(orderBTotal);
        orderB.setOriginalTotal(originalTotal);
        orderB.setDiscountAmount(originalTotal - orderBTotal);
        orderB.setShippingName("演示用户");
        orderB.setShippingAddress("上海市静安区示例路 1 号 101 室");
        orderB.setShippingPhone("13800000000");
        orderMapper.insert(orderB);
        for (Product p : samples) {
            insertOrderItem(orderB.getId(), p, 2);
            productMapper.decrementStock(p.getId(), 2);
        }

        int totalSpent = orderATotal + orderBTotal;
        User update = new User();
        update.setId(demo.getId());
        update.setTotalSpent(totalSpent);
        update.setMembershipLevel(1);
        userMapper.updateById(update);

        log.info("种子数据写入完成：admin@minimall.dev / admin123，user@minimall.dev / user123");
    }

    private void insertOrderItem(Integer orderId, Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setProductId(product.getId());
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());
        orderItemMapper.insert(item);
    }

    private record SeedProduct(String name, int price, int stock, String description) {
    }

    private record SeedCategory(String name, String slug, String description, List<SeedProduct> products) {
    }

    private List<SeedCategory> seedCategories() {
        return List.of(
                new SeedCategory("咖啡器具", "coffee-tools", "手冲、意式、法压，慢煮一杯好咖啡。", List.of(
                        new SeedProduct("原木手冲咖啡架", 15900, 12, "胡桃木实木底座，黄铜连接件，可折叠收纳，适配 90°V60 滤杯。"),
                        new SeedProduct("陶瓷手冲滤杯 V60", 8900, 30, "日本制陶瓷滤杯，螺旋导流槽设计，流速均匀，萃取更稳定。"),
                        new SeedProduct("双层玻璃分享壶 600ml", 12900, 18, "耐热硼硅玻璃，双层隔热防烫，刻度清晰，适合 2-3 人分享。"),
                        new SeedProduct("不锈钢手冲细口壶 900ml", 19900, 8, "细长鹅颈设计，控流精准；304 不锈钢内胆，长效保温。")
                )),
                new SeedCategory("文具", "stationery", "纸与笔之间，认真对待每一个念头。", List.of(
                        new SeedProduct("牛皮纸手账本 A5", 4500, 50, "意大利牛皮纸封面，120g 无酸内页，米白护眼色，可 180° 平摊。"),
                        new SeedProduct("黄铜活动铅笔 0.5mm", 6800, 25, "黄铜笔身，随使用逐渐氧化出独特包浆，握感沉稳。"),
                        new SeedProduct("钢笔墨水 · 松烟 30ml", 3900, 40, "黑中带暖的松烟色调，速干防水，适合日常书写与速写。"),
                        new SeedProduct("玻璃蘸水笔", 7500, 15, "手工吹制玻璃笔尖，沟槽储墨可连写整页，书写顺滑流畅。")
                )),
                new SeedCategory("家居", "home-goods", "把喜欢的器物，一件件请回家。", List.of(
                        new SeedProduct("亚麻桌布 · 燕麦色 160cm", 14900, 10, "法国亚麻混纺，水洗做旧质感，垂坠自然，四季皆宜。"),
                        new SeedProduct("陶土香薰炉", 9800, 22, "手作陶土烧制，配素烧小碟，点一枚香丸，慢慢闻。"),
                        new SeedProduct("手工编织收纳篮 L", 12800, 14, "天然蔺草手工编织，容量大且透气，适合收纳毛毯与杂物。"),
                        new SeedProduct("黄铜烛台 · 矮款", 6900, 9, "实心黄铜车削成型，极简线条，稳立于桌面与窗台。")
                )),
                new SeedCategory("电子配件", "tech-accessories", "小而可靠，桌面上的秩序感。", List.of(
                        new SeedProduct("编织快充数据线 2m", 5900, 60, "尼龙编织外层，双头 60W 快充，铝合金接头耐弯折。"),
                        new SeedProduct("桌面理线魔术贴 12 条", 1500, 100, "可裁剪魔术贴束带，收纳桌面线缆，一拉即贴。"),
                        new SeedProduct("木质手机支架", 4900, 35, "榉木整木打磨，隐藏式走线槽，多角度可调，兼容手机与平板。"),
                        new SeedProduct("便携蓝牙键盘 68 键", 24900, 12, "三模连接，Gasket 结构手感扎实，矮轴静音，续航 60 天。")
                ))
        );
    }
}
