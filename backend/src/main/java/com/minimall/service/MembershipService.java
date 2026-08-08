package com.minimall.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MembershipService {

    public record Tier(int level, String name, int threshold, double rate) {
    }

    public record Discount(int discountedTotal, int discountAmount) {
    }

    private static final List<Tier> TIERS = List.of(
            new Tier(0, "普通用户", 0, 1.0),
            new Tier(1, "心悦1", 800_000, 0.98),
            new Tier(2, "心悦2", 8_000_000, 0.95),
            new Tier(3, "心悦3", 80_000_000, 0.90)
    );

    public List<Tier> tiers() {
        return TIERS;
    }

    public int levelOf(int totalSpent) {
        int level = 0;
        for (Tier tier : TIERS) {
            if (totalSpent >= tier.threshold()) {
                level = tier.level();
            }
        }
        return level;
    }

    public Tier tierOf(int level) {
        for (Tier tier : TIERS) {
            if (tier.level() == level) {
                return tier;
            }
        }
        return TIERS.get(0);
    }

    public Tier nextTier(int level) {
        for (Tier tier : TIERS) {
            if (tier.level() == level + 1) {
                return tier;
            }
        }
        return null;
    }

    public Discount applyDiscount(int originalTotal, int level) {
        double rate = tierOf(level).rate();
        if (rate >= 1.0) {
            return new Discount(originalTotal, 0);
        }
        int discountedTotal = (int) Math.floor(originalTotal * rate);
        return new Discount(discountedTotal, originalTotal - discountedTotal);
    }

    public String discountLabel(double rate) {
        if (rate >= 1.0) {
            return "无折扣";
        }
        String value = new BigDecimal(String.valueOf(rate))
                .multiply(BigDecimal.TEN)
                .stripTrailingZeros()
                .toPlainString();
        return value + "折";
    }
}
