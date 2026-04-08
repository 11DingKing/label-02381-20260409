package com.welfare.strategy;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 折扣策略测试类
 */
@DisplayName("折扣策略测试")
class DiscountStrategyTest {
    
    @Nested
    @DisplayName("立减券策略测试")
    class DirectDiscountStrategyTest {
        
        private DirectDiscountStrategy strategy;
        
        @BeforeEach
        void setUp() {
            strategy = new DirectDiscountStrategy();
        }
        
        @Test
        @DisplayName("正常立减 - 应该减去优惠金额")
        void calculate_shouldSubtractAmount() {
            Coupon coupon = createDirectCoupon(new BigDecimal("20"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("80"));
        }
        
        @Test
        @DisplayName("优惠金额大于原价 - 应该返回0")
        void calculate_discountExceedsPrice_shouldReturnZero() {
            Coupon coupon = createDirectCoupon(new BigDecimal("150"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
        }
        
        @Test
        @DisplayName("优惠金额等于原价 - 应该返回0")
        void calculate_discountEqualsPrice_shouldReturnZero() {
            Coupon coupon = createDirectCoupon(new BigDecimal("100"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
        }
        
        @Test
        @DisplayName("立减券始终可用")
        void isApplicable_shouldAlwaysReturnTrue() {
            Coupon coupon = createDirectCoupon(new BigDecimal("20"));
            
            assertThat(strategy.isApplicable(new BigDecimal("10"), coupon)).isTrue();
            assertThat(strategy.isApplicable(new BigDecimal("100"), coupon)).isTrue();
        }
        
        @Test
        @DisplayName("非立减券类型 - 应该不可用")
        void isApplicable_wrongType_shouldReturnFalse() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            
            assertThat(strategy.isApplicable(new BigDecimal("100"), coupon)).isFalse();
        }
        
        @Test
        @DisplayName("优惠券为null - 应该不可用")
        void isApplicable_nullCoupon_shouldReturnFalse() {
            assertThat(strategy.isApplicable(new BigDecimal("100"), null)).isFalse();
        }
        
        @Test
        @DisplayName("获取策略描述")
        void getDescription_shouldReturnDescription() {
            assertThat(strategy.getDescription()).isNotEmpty();
        }
    }
    
    @Nested
    @DisplayName("满减券策略测试")
    class FullDiscountStrategyTest {
        
        private FullDiscountStrategy strategy;
        
        @BeforeEach
        void setUp() {
            strategy = new FullDiscountStrategy();
        }
        
        @Test
        @DisplayName("满足门槛 - 应该减去优惠金额")
        void calculate_meetThreshold_shouldSubtractAmount() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            BigDecimal originalPrice = new BigDecimal("150");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("130"));
        }
        
        @Test
        @DisplayName("刚好满足门槛 - 应该减去优惠金额")
        void calculate_exactThreshold_shouldSubtractAmount() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("80"));
        }
        
        @Test
        @DisplayName("不满足门槛 - 应该返回原价")
        void calculate_notMeetThreshold_shouldReturnOriginal() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            BigDecimal originalPrice = new BigDecimal("50");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("50"));
        }
        
        @Test
        @DisplayName("优惠后价格为负 - 应该返回0")
        void calculate_resultNegative_shouldReturnZero() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("150"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = strategy.calculate(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
        }
        
        @Test
        @DisplayName("满足门槛 - 应该可用")
        void isApplicable_meetThreshold_shouldReturnTrue() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            
            assertThat(strategy.isApplicable(new BigDecimal("100"), coupon)).isTrue();
            assertThat(strategy.isApplicable(new BigDecimal("200"), coupon)).isTrue();
        }
        
        @Test
        @DisplayName("不满足门槛 - 应该不可用")
        void isApplicable_notMeetThreshold_shouldReturnFalse() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            
            assertThat(strategy.isApplicable(new BigDecimal("50"), coupon)).isFalse();
            assertThat(strategy.isApplicable(new BigDecimal("99.99"), coupon)).isFalse();
        }
        
        @Test
        @DisplayName("非满减券类型 - 应该不可用")
        void isApplicable_wrongType_shouldReturnFalse() {
            Coupon coupon = createDirectCoupon(new BigDecimal("20"));
            
            assertThat(strategy.isApplicable(new BigDecimal("100"), coupon)).isFalse();
        }
        
        @Test
        @DisplayName("优惠券为null - 应该不可用")
        void isApplicable_nullCoupon_shouldReturnFalse() {
            assertThat(strategy.isApplicable(new BigDecimal("100"), null)).isFalse();
        }
    }
    
    @Nested
    @DisplayName("折扣上下文测试")
    class DiscountContextTest {
        
        private DiscountContext context;
        
        @BeforeEach
        void setUp() {
            context = new DiscountContext();
        }
        
        @Test
        @DisplayName("使用立减券计算折扣")
        void executeDiscount_directCoupon_shouldWork() {
            Coupon coupon = createDirectCoupon(new BigDecimal("30"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = context.executeDiscount(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("70"));
        }
        
        @Test
        @DisplayName("使用满减券计算折扣")
        void executeDiscount_fullCoupon_shouldWork() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("25"));
            BigDecimal originalPrice = new BigDecimal("150");
            
            BigDecimal result = context.executeDiscount(originalPrice, coupon);
            
            assertThat(result).isEqualByComparingTo(new BigDecimal("125"));
        }
        
        @Test
        @DisplayName("优惠券为null - 应该返回原价")
        void executeDiscount_nullCoupon_shouldReturnOriginal() {
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal result = context.executeDiscount(originalPrice, null);
            
            assertThat(result).isEqualByComparingTo(originalPrice);
        }
        
        @Test
        @DisplayName("计算优惠金额")
        void calculateDiscount_shouldReturnCorrectAmount() {
            Coupon coupon = createDirectCoupon(new BigDecimal("30"));
            BigDecimal originalPrice = new BigDecimal("100");
            
            BigDecimal discount = context.calculateDiscount(originalPrice, coupon);
            
            assertThat(discount).isEqualByComparingTo(new BigDecimal("30"));
        }
        
        @Test
        @DisplayName("检查优惠券可用性 - 立减券")
        void isApplicable_directCoupon_shouldReturnTrue() {
            Coupon coupon = createDirectCoupon(new BigDecimal("30"));
            
            assertThat(context.isApplicable(new BigDecimal("10"), coupon)).isTrue();
        }
        
        @Test
        @DisplayName("检查优惠券可用性 - 满减券满足门槛")
        void isApplicable_fullCouponMeetThreshold_shouldReturnTrue() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            
            assertThat(context.isApplicable(new BigDecimal("100"), coupon)).isTrue();
        }
        
        @Test
        @DisplayName("检查优惠券可用性 - 满减券不满足门槛")
        void isApplicable_fullCouponNotMeetThreshold_shouldReturnFalse() {
            Coupon coupon = createFullCoupon(new BigDecimal("100"), new BigDecimal("20"));
            
            assertThat(context.isApplicable(new BigDecimal("50"), coupon)).isFalse();
        }
        
        @Test
        @DisplayName("检查优惠券可用性 - null优惠券")
        void isApplicable_nullCoupon_shouldReturnFalse() {
            assertThat(context.isApplicable(new BigDecimal("100"), null)).isFalse();
        }
    }
    
    // 辅助方法
    private static Coupon createDirectCoupon(BigDecimal amount) {
        Coupon coupon = new Coupon();
        coupon.setId(1L);
        coupon.setUserId(1L);
        coupon.setType(CouponType.DIRECT);
        coupon.setAmount(amount);
        coupon.setThreshold(BigDecimal.ZERO);
        coupon.setStatus(CouponStatus.UNUSED);
        return coupon;
    }
    
    private static Coupon createFullCoupon(BigDecimal threshold, BigDecimal amount) {
        Coupon coupon = new Coupon();
        coupon.setId(1L);
        coupon.setUserId(1L);
        coupon.setType(CouponType.FULL);
        coupon.setAmount(amount);
        coupon.setThreshold(threshold);
        coupon.setStatus(CouponStatus.UNUSED);
        return coupon;
    }
}
