package com.minimall;

import com.minimall.service.MembershipService;
import com.minimall.service.MembershipService.Discount;
import com.minimall.service.MembershipService.Tier;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipServiceTest {

    private final MembershipService membershipService = new MembershipService();

    @Test
    void 根据累计消费计算等级门槛() {
        assertThat(membershipService.levelOf(0)).isEqualTo(0);
        assertThat(membershipService.levelOf(799_999)).isEqualTo(0);
        assertThat(membershipService.levelOf(800_000)).isEqualTo(1);
        assertThat(membershipService.levelOf(8_000_000)).isEqualTo(2);
        assertThat(membershipService.levelOf(80_000_000)).isEqualTo(3);
    }

    @Test
    void 折扣向下取整并计算折扣金额() {
        Discount d1 = membershipService.applyDiscount(100_000, 1);
        assertThat(d1.discountedTotal()).isEqualTo(98_000);
        assertThat(d1.discountAmount()).isEqualTo(2_000);

        Discount d2 = membershipService.applyDiscount(123, 2);
        assertThat(d2.discountedTotal()).isEqualTo((int) Math.floor(123 * 0.95));
        assertThat(d2.discountAmount()).isEqualTo(123 - d2.discountedTotal());

        Discount d3 = membershipService.applyDiscount(50_000, 0);
        assertThat(d3.discountedTotal()).isEqualTo(50_000);
        assertThat(d3.discountAmount()).isZero();
    }

    @Test
    void 折扣文案格式正确() {
        assertThat(membershipService.discountLabel(0.98)).isEqualTo("9.8折");
        assertThat(membershipService.discountLabel(0.95)).isEqualTo("9.5折");
        assertThat(membershipService.discountLabel(0.9)).isEqualTo("9折");
        assertThat(membershipService.discountLabel(1.0)).isEqualTo("无折扣");
    }

    @Test
    void 无效等级回退到普通用户且下一等级正确() {
        Tier tier = membershipService.tierOf(99);
        assertThat(tier.level()).isZero();
        assertThat(membershipService.nextTier(3)).isNull();
        assertThat(membershipService.nextTier(0).name()).isEqualTo("心悦1");
    }
}
