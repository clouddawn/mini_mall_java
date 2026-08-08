package com.minimall.service;

import com.minimall.dto.ViewDtos.CategoryView;
import com.minimall.dto.ViewDtos.ProductView;
import com.minimall.dto.ViewDtos.TierView;
import com.minimall.dto.ViewDtos.UserAdminView;
import com.minimall.dto.ViewDtos.UserView;
import com.minimall.entity.Category;
import com.minimall.entity.Product;
import com.minimall.entity.User;
import com.minimall.service.MembershipService.Tier;
import org.springframework.stereotype.Component;

@Component
public class ViewFactory {

    private final MembershipService membershipService;

    public ViewFactory(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    public UserView user(User u) {
        Tier tier = membershipService.tierOf(u.getMembershipLevel());
        return new UserView(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getTotalSpent(),
                u.getMembershipLevel(), tier.name(), tier.rate(), u.getCreatedAt());
    }

    public UserAdminView adminUser(User u, Long orderCount) {
        Tier tier = membershipService.tierOf(u.getMembershipLevel());
        return new UserAdminView(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getTotalSpent(),
                u.getMembershipLevel(), tier.name(), tier.rate(), u.getCreatedAt(), orderCount);
    }

    public ProductView product(Product p, Category c) {
        return new ProductView(p.getId(), p.getName(), p.getSlug(), p.getDescription(), p.getPrice(), p.getImage(),
                p.getStock(), p.getCategoryId(),
                c == null ? null : c.getName(),
                c == null ? null : c.getSlug(),
                p.getCreatedAt());
    }

    public CategoryView category(Category c, long productCount) {
        return new CategoryView(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getImage(), productCount);
    }

    public TierView tier(Tier t) {
        return new TierView(t.level(), t.name(), t.threshold(), t.rate());
    }
}
