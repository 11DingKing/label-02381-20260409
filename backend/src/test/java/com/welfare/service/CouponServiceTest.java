package com.welfare.service;

import com.welfare.BaseTest;
import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 优惠券服务测试类
 */
@DisplayName("优惠券服务测试")
class CouponServiceTest extends BaseTest {
    
    private CouponService couponService;
    private static final Long USER_ID = 1L;
    
    @BeforeEach
    void setUp() {
        couponService = new CouponService();
    }
    
    @Nested
    @DisplayName("领取优惠券测试")
    class ReceiveCouponTest {
        
        @Test
        @DisplayName("领取优惠券 - 应该成功")
        void receiveCoupon_shouldSucceed() {
            String result = couponService.receiveCoupon(USER_ID);
            
            assertThat(result).contains("恭喜您领取到一张优惠券");
        }
        
        @RepeatedTest(10)
        @DisplayName("多次领取优惠券 - 应该生成有效的优惠券")
        void receiveCoupon_multiple_shouldGenerateValidCoupons() {
            couponService.receiveCoupon(USER_ID);
            
            List<Coupon> coupons = couponService.findByUserId(USER_ID);
            assertThat(coupons).isNotEmpty();
            
            Coupon coupon = coupons.get(coupons.size() - 1);
            assertThat(coupon.getUserId()).isEqualTo(USER_ID);
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.UNUSED);
            assertThat(coupon.getAmount()).isPositive();
            
            if (coupon.getType() == CouponType.DIRECT) {
                // 立减券金额在5-50之间
                assertThat(coupon.getAmount().intValue()).isBetween(5, 50);
                assertThat(coupon.getThreshold()).isEqualByComparingTo(BigDecimal.ZERO);
            } else {
                // 满减券门槛和金额配置正确
                assertThat(coupon.getThreshold()).isPositive();
                assertThat(coupon.getAmount()).isLessThan(coupon.getThreshold());
            }
        }
    }
    
    @Nested
    @DisplayName("查询优惠券测试")
    class QueryCouponTest {
        
        @BeforeEach
        void receiveCoupons() {
            // 领取多张优惠券
            for (int i = 0; i < 5; i++) {
                couponService.receiveCoupon(USER_ID);
            }
            // 另一个用户也领取
            couponService.receiveCoupon(2L);
        }
        
        @Test
        @DisplayName("查询用户所有优惠券 - 应该只返回该用户的")
        void findByUserId_shouldReturnUserCoupons() {
            List<Coupon> coupons = couponService.findByUserId(USER_ID);
            
            assertThat(coupons).hasSize(5);
            assertThat(coupons).allMatch(c -> c.getUserId().equals(USER_ID));
        }
        
        @Test
        @DisplayName("查询用户未使用的优惠券 - 应该只返回未使用的")
        void findUnusedByUserId_shouldReturnUnusedOnly() {
            // 使用一张优惠券
            List<Coupon> allCoupons = couponService.findByUserId(USER_ID);
            couponService.useCoupon(allCoupons.get(0).getId());
            
            List<Coupon> unusedCoupons = couponService.findUnusedByUserId(USER_ID);
            
            assertThat(unusedCoupons).hasSize(4);
            assertThat(unusedCoupons).allMatch(c -> !c.isUsed());
        }
        
        @Test
        @DisplayName("根据ID查找优惠券 - 应该成功")
        void findById_shouldReturnCoupon() {
            Coupon coupon = couponService.findById(1L);
            
            assertThat(coupon).isNotNull();
        }
        
        @Test
        @DisplayName("根据不存在的ID查找 - 应该返回null")
        void findById_nonExistent_shouldReturnNull() {
            Coupon coupon = couponService.findById(999L);
            
            assertThat(coupon).isNull();
        }
    }
    
    @Nested
    @DisplayName("使用优惠券测试")
    class UseCouponTest {
        
        @BeforeEach
        void receiveCoupon() {
            couponService.receiveCoupon(USER_ID);
        }
        
        @Test
        @DisplayName("使用优惠券 - 应该标记为已使用")
        void useCoupon_shouldMarkAsUsed() {
            couponService.useCoupon(1L);
            
            Coupon coupon = couponService.findById(1L);
            assertThat(coupon.isUsed()).isTrue();
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.USED);
        }
        
        @Test
        @DisplayName("使用不存在的优惠券 - 应该不报错")
        void useCoupon_nonExistent_shouldNotThrow() {
            // 不应该抛出异常
            couponService.useCoupon(999L);
        }
    }
}
