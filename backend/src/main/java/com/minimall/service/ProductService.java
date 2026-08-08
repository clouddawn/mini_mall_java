package com.minimall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minimall.common.BizException;
import com.minimall.common.PageResult;
import com.minimall.dto.ViewDtos.CategoryView;
import com.minimall.dto.ViewDtos.HomeView;
import com.minimall.dto.ViewDtos.ProductDetailView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.mapper.CategoryMapper;
import com.minimall.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final ViewFactory viewFactory;

    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper, ViewFactory viewFactory) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
        this.viewFactory = viewFactory;
    }

    public HomeView home() {
        List<Product> featured = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .orderByDesc(Product::getCreatedAt)
                .last("LIMIT 8"));
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getName)
                .last("LIMIT 4"));
        Map<Integer, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        List<ProductView> featuredViews = featured.stream()
                .map(p -> viewFactory.product(p, categoryMap.get(p.getCategoryId())))
                .toList();
        List<CategoryView> categoryViews = categories.stream()
                .map(c -> viewFactory.category(c, productMapper.selectCount(
                        new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, c.getId()))))
                .toList();
        return new HomeView(featuredViews, categoryViews);
    }

    public PageResult<ProductView> list(String q, String categorySlug, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.min(100, Math.max(1, size));
        String search = q == null ? "" : q.trim();

        Integer categoryId = null;
        if (categorySlug != null && !categorySlug.isBlank()) {
            Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                    .eq(Category::getSlug, categorySlug.trim()));
            if (category == null) {
                return new PageResult<>(List.of(), 0, safePage, safeSize, 1);
            }
            categoryId = category.getId();
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (!search.isEmpty()) {
            wrapper.and(w -> w.like(Product::getName, search).or().like(Product::getDescription, search));
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Product::getCreatedAt);

        long total = productMapper.selectCount(wrapper);
        long totalPages = Math.max(1, (total + safeSize - 1) / safeSize);
        Page<Product> pageResult = productMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        List<ProductView> views = toViews(pageResult.getRecords());
        return new PageResult<>(views, total, safePage, safeSize, totalPages);
    }

    public ProductDetailView detail(String slug) {
        Product product = productMapper.selectOne(new LambdaQueryWrapper<Product>().eq(Product::getSlug, slug));
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        Category category = categoryMapper.selectById(product.getCategoryId());
        List<Product> related = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, product.getCategoryId())
                .ne(Product::getId, product.getId())
                .orderByDesc(Product::getCreatedAt)
                .last("LIMIT 4"));
        Map<Integer, Category> categoryMap = category == null
                ? Map.of()
                : Map.of(category.getId(), category);
        return new ProductDetailView(
                viewFactory.product(product, category),
                related.stream().map(p -> viewFactory.product(p, categoryMap.get(p.getCategoryId()))).toList());
    }

    public List<CategoryView> categories() {
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getName));
        return categories.stream()
                .map(c -> viewFactory.category(c, productMapper.selectCount(
                        new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, c.getId()))))
                .toList();
    }

    private List<ProductView> toViews(List<Product> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        List<Integer> categoryIds = products.stream().map(Product::getCategoryId).distinct().toList();
        Map<Integer, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        return products.stream().map(p -> viewFactory.product(p, categoryMap.get(p.getCategoryId()))).toList();
    }
}
