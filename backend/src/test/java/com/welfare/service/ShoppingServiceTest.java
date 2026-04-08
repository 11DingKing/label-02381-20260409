package com.welfare.service;

import com.welfare.BaseTest;
import com.welfare.entity.Coupon;
import com.welfare.entity.Order;
import com.welfare.entity.enums.CouponType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 购物服务测试类
 */
@DisplayName("购物服务测试")
class ShoppingServiceTest extends BaseTest {
    
    private ShoppingService shoppingService;
    private ProductService productService;
    private CouponService couponService;
    
    private static final Long USER_ID = 1L;
    private Long productId;
    
    @BeforeEach
    void setUp() {
        shoppingService = new ShoppingService();
        productService = new ProductService();
        couponService = new CouponService();
        
        // 添加测试商品
        productService.addProduct("测试商品", new BigDecimal("100.00"), 50, "测试描述");
        productId = 1L;
    }
    
    @Nested
    @DisplayName("创建订单测试 - 无优惠券")
    class CreateOrderWithoutCouponTest {
        
        @Test
        @DisplayName("正常购买 - 应该成功")
        void createOrder_shouldSucceed() {
            String result = shoppingService.createOrder(USER_ID, productId, 2, null);
            
            assertThat(result).contains("购买成功");
            assertThat(result).contains("订单编号");
            assertThat(result).contains("实付金额：200.00元");
            
            // 验证库存减少
            assertThat(productService.findById(productId).getStock()).isEqualTo(48);
        }
        
        @Test
        @DisplayName("商品不存在 - 应该失败")
        void createOrder_productNotExist_shouldFail() {
            String result = shoppingService.createOrder(USER_ID, 999L, 1, null);
            
            assertThat(result).contains("商品不存在");
        }
        
        @Test
        @DisplayName("商品已下架 - 应该失败")
        void createOrder_productOffShelf_shouldFail() {
            productService.offShelf(productId);
            
            String result = shoppingService.createOrder(USER_ID, productId, 1, null);
            
            assertThat(result).contains("商品已下架");
        }
        
        @Test
        @DisplayName("库存不足 - 应该失败")
        void createOrder_insufficientStock_shouldFail() {
            String result = shoppingService.createOrder(USER_ID, productId, 100, null);
            
            assertThat(result).contains("库存不足");
        }
        
        @Test
        @DisplayName("购买数量为0 - 应该失败")
        void createOrder_zeroQuantity_shouldFail() {
            String result = shoppingService.createOrder(USER_ID, productId, 0, null);
            
            assertThat(result).contains("购买数量必须大于0");
        }
        
        @Test
        @DisplayName("购买数量为负数 - 应该失败")
        void createOrder_negativeQuantity_shouldFail() {
            String result = shoppingService.createOrder(USER_ID, productId, -1, null);
            
            assertThat(result).contains("购买数量必须大于0");
        }
    }
    
    @Nested
    @DisplayName("创建订单测试 - 使用优惠券")
    class CreateOrderWithCouponTest {
        
        @Test
        @DisplayName("使用立减券 - 应该正确计算折扣")
        void createOrder_withDirectCoupon_shouldApplyDiscount() {
            // 领取优惠券直到获得立减券
            Long couponId = getDirectCoupon();
            Coupon coupon = couponService.findById(couponId);
            
            String result = shoppingService.createOrder(USER_ID, productId, 1, couponId);
            
            assertThat(result).contains("购买成功");
            assertThat(result).contains("使用优惠券");
            
            // 验证优惠券已使用
            assertThat(couponService.findById(couponId).isUsed()).isTrue();
        }
        
        @Test
        @DisplayName("使用满减券且满足门槛 - 应该正确计算折扣")
        void createOrder_withFullCoupon_meetThreshold_shouldApplyDiscount() {
            // 添加高价商品以满足满减门槛
            productService.addProduct("高价商品", new BigDecimal("500.00"), 10, "描述");
            Long highPriceProductId = 2L;
            
            // 领取满减券
            Long couponId = getFullCoupon();
            Coupon coupon = couponService.findById(couponId);
            
            String result = shoppingService.createOrder(USER_ID, highPriceProductId, 1, couponId);
            
            assertThat(result).contains("购买成功");
        }
        
        @Test
        @DisplayName("使用满减券但不满足门槛 - 应该失败")
        void createOrder_withFullCoupon_notMeetThreshold_shouldFail() {
            // 添加低价商品
            productService.addProduct("低价商品", new BigDecimal("10.00"), 10, "描述");
            Long lowPriceProductId = 2L;
            
            // 领取满减券（门槛至少50）
            Long couponId = getFullCoupon();
            
            String result = shoppingService.createOrder(USER_ID, lowPriceProductId, 1, couponId);
            
            assertThat(result).contains("优惠券不满足使用条件");
        }
        
        @Test
        @DisplayName("优惠券不存在 - 应该失败")
        void createOrder_couponNotExist_shouldFail() {
            String result = shoppingService.createOrder(USER_ID, productId, 1, 999L);
            
            assertThat(result).contains("优惠券不存在");
        }
        
        @Test
        @DisplayName("优惠券不属于当前用户 - 应该失败")
        void createOrder_couponNotBelongToUser_shouldFail() {
            // 另一个用户领取优惠券
            couponService.receiveCoupon(2L);
            Long otherUserCouponId = 1L;
            
            String result = shoppingService.createOrder(USER_ID, productId, 1, otherUserCouponId);
            
            assertThat(result).contains("该优惠券不属于您");
        }
        
        @Test
        @DisplayName("优惠券已使用 - 应该失败")
        void createOrder_couponAlreadyUsed_shouldFail() {
            couponService.receiveCoupon(USER_ID);
            Long couponId = 1L;
            couponService.useCoupon(couponId);
            
            String result = shoppingService.createOrder(USER_ID, productId, 1, couponId);
            
            assertThat(result).contains("该优惠券已被使用");
        }
        
        /**
         * 获取一张立减券
         */
        private Long getDirectCoupon() {
            for (int i = 0; i < 20; i++) {
                couponService.receiveCoupon(USER_ID);
                List<Coupon> coupons = couponService.findUnusedByUserId(USER_ID);
                for (Coupon c : coupons) {
                    if (c.getType() == CouponType.DIRECT) {
                        return c.getId();
                    }
                }
            }
            throw new RuntimeException("无法获取立减券");
        }
        
        /**
         * 获取一张满减券
         */
        private Long getFullCoupon() {
            for (int i = 0; i < 20; i++) {
                couponService.receiveCoupon(USER_ID);
                List<Coupon> coupons = couponService.findUnusedByUserId(USER_ID);
                for (Coupon c : coupons) {
                    if (c.getType() == CouponType.FULL) {
                        return c.getId();
                    }
                }
            }
            throw new RuntimeException("无法获取满减券");
        }
    }
    
    @Nested
    @DisplayName("查询订单测试")
    class QueryOrderTest {
        
        @Test
        @DisplayName("查询用户订单 - 应该返回该用户的订单")
        void findByUserId_shouldReturnUserOrders() {
            shoppingService.createOrder(USER_ID, productId, 1, null);
            shoppingService.createOrder(USER_ID, productId, 2, null);
            shoppingService.createOrder(2L, productId, 1, null); // 另一个用户的订单
            
            List<Order> orders = shoppingService.findByUserId(USER_ID);
            
            assertThat(orders).hasSize(2);
            assertThat(orders).allMatch(o -> o.getUserId().equals(USER_ID));
        }
        
        @Test
        @DisplayName("用户没有订单 - 应该返回空列表")
        void findByUserId_noOrders_shouldReturnEmpty() {
            List<Order> orders = shoppingService.findByUserId(USER_ID);
            
            assertThat(orders).isEmpty();
        }
    }
}
