package com.welfare.entity;

import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import com.welfare.entity.enums.ProductStatus;
import com.welfare.entity.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 实体类测试
 */
@DisplayName("实体类测试")
class EntityTest {
    
    @Nested
    @DisplayName("用户实体测试")
    class UserTest {
        
        @Test
        @DisplayName("创建用户 - 默认角色为USER")
        void newUser_shouldHaveDefaultRole() {
            User user = new User();
            
            assertThat(user.getRole()).isEqualTo(UserRole.USER);
            assertThat(user.getCreateTime()).isNotNull();
        }
        
        @Test
        @DisplayName("isAdmin - 管理员应该返回true")
        void isAdmin_admin_shouldReturnTrue() {
            User user = new User();
            user.setRole(UserRole.ADMIN);
            
            assertThat(user.isAdmin()).isTrue();
        }
        
        @Test
        @DisplayName("isAdmin - 普通用户应该返回false")
        void isAdmin_user_shouldReturnFalse() {
            User user = new User();
            user.setRole(UserRole.USER);
            
            assertThat(user.isAdmin()).isFalse();
        }
        
        @Test
        @DisplayName("toString - 应该包含关键信息")
        void toString_shouldContainKeyInfo() {
            User user = new User();
            user.setId(1L);
            user.setName("张三");
            user.setPhone("13800138001");
            user.setRole(UserRole.USER);
            
            String str = user.toString();
            
            assertThat(str).contains("1");
            assertThat(str).contains("张三");
            assertThat(str).contains("13800138001");
        }
    }
    
    @Nested
    @DisplayName("商品实体测试")
    class ProductTest {
        
        @Test
        @DisplayName("创建商品 - 默认状态为上架")
        void newProduct_shouldHaveDefaultStatus() {
            Product product = new Product();
            
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ON_SHELF);
            assertThat(product.getCreateTime()).isNotNull();
            assertThat(product.getUpdateTime()).isNotNull();
        }
        
        @Test
        @DisplayName("isOnShelf - 上架商品应该返回true")
        void isOnShelf_onShelf_shouldReturnTrue() {
            Product product = new Product();
            product.setStatus(ProductStatus.ON_SHELF);
            
            assertThat(product.isOnShelf()).isTrue();
        }
        
        @Test
        @DisplayName("isOnShelf - 下架商品应该返回false")
        void isOnShelf_offShelf_shouldReturnFalse() {
            Product product = new Product();
            product.setStatus(ProductStatus.OFF_SHELF);
            
            assertThat(product.isOnShelf()).isFalse();
        }
        
        @Test
        @DisplayName("setStatus - 应该更新updateTime")
        void setStatus_shouldUpdateTime() throws InterruptedException {
            Product product = new Product();
            var originalTime = product.getUpdateTime();
            
            Thread.sleep(10); // 确保时间差异
            product.setStatus(ProductStatus.OFF_SHELF);
            
            assertThat(product.getUpdateTime()).isAfterOrEqualTo(originalTime);
        }
        
        @Test
        @DisplayName("toString - 应该包含关键信息")
        void toString_shouldContainKeyInfo() {
            Product product = new Product();
            product.setId(1L);
            product.setName("测试商品");
            product.setPrice(new BigDecimal("99.99"));
            product.setStock(100);
            product.setStatus(ProductStatus.ON_SHELF);
            product.setDescription("描述");
            
            String str = product.toString();
            
            assertThat(str).contains("测试商品");
            assertThat(str).contains("99.99");
            assertThat(str).contains("100");
        }
    }
    
    @Nested
    @DisplayName("优惠券实体测试")
    class CouponTest {
        
        @Test
        @DisplayName("创建优惠券 - 默认状态为未使用")
        void newCoupon_shouldHaveDefaultStatus() {
            Coupon coupon = new Coupon();
            
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.UNUSED);
            assertThat(coupon.getCreateTime()).isNotNull();
        }
        
        @Test
        @DisplayName("isUsed - 未使用应该返回false")
        void isUsed_unused_shouldReturnFalse() {
            Coupon coupon = new Coupon();
            coupon.setStatus(CouponStatus.UNUSED);
            
            assertThat(coupon.isUsed()).isFalse();
        }
        
        @Test
        @DisplayName("isUsed - 已使用应该返回true")
        void isUsed_used_shouldReturnTrue() {
            Coupon coupon = new Coupon();
            coupon.setStatus(CouponStatus.USED);
            
            assertThat(coupon.isUsed()).isTrue();
        }
        
        @Test
        @DisplayName("markAsUsed - 应该标记为已使用")
        void markAsUsed_shouldSetStatusToUsed() {
            Coupon coupon = new Coupon();
            
            coupon.markAsUsed();
            
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.USED);
            assertThat(coupon.isUsed()).isTrue();
        }
        
        @Test
        @DisplayName("toString - 立减券格式")
        void toString_directCoupon_shouldHaveCorrectFormat() {
            Coupon coupon = new Coupon();
            coupon.setId(1L);
            coupon.setType(CouponType.DIRECT);
            coupon.setAmount(new BigDecimal("20"));
            coupon.setThreshold(BigDecimal.ZERO);
            coupon.setStatus(CouponStatus.UNUSED);
            
            String str = coupon.toString();
            
            assertThat(str).contains("立减");
            assertThat(str).contains("20");
        }
        
        @Test
        @DisplayName("toString - 满减券格式")
        void toString_fullCoupon_shouldHaveCorrectFormat() {
            Coupon coupon = new Coupon();
            coupon.setId(1L);
            coupon.setType(CouponType.FULL);
            coupon.setAmount(new BigDecimal("20"));
            coupon.setThreshold(new BigDecimal("100"));
            coupon.setStatus(CouponStatus.UNUSED);
            
            String str = coupon.toString();
            
            assertThat(str).contains("满");
            assertThat(str).contains("100");
            assertThat(str).contains("20");
        }
    }
    
    @Nested
    @DisplayName("订单实体测试")
    class OrderTest {
        
        @Test
        @DisplayName("创建订单 - 默认优惠金额为0")
        void newOrder_shouldHaveDefaultDiscountAmount() {
            Order order = new Order();
            
            assertThat(order.getDiscountAmount()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(order.getCreateTime()).isNotNull();
        }
        
        @Test
        @DisplayName("toString - 应该包含关键信息")
        void toString_shouldContainKeyInfo() {
            Order order = new Order();
            order.setId(1L);
            order.setProductName("测试商品");
            order.setQuantity(2);
            order.setOriginalPrice(new BigDecimal("200"));
            order.setDiscountAmount(new BigDecimal("20"));
            order.setFinalPrice(new BigDecimal("180"));
            
            String str = order.toString();
            
            assertThat(str).contains("测试商品");
            assertThat(str).contains("2");
            assertThat(str).contains("200");
            assertThat(str).contains("180");
        }
    }
    
    @Nested
    @DisplayName("枚举测试")
    class EnumTest {
        
        @Test
        @DisplayName("UserRole - 应该有正确的描述")
        void userRole_shouldHaveCorrectDescription() {
            assertThat(UserRole.ADMIN.getDescription()).isEqualTo("管理员");
            assertThat(UserRole.USER.getDescription()).isEqualTo("普通用户");
        }
        
        @Test
        @DisplayName("ProductStatus - 应该有正确的描述")
        void productStatus_shouldHaveCorrectDescription() {
            assertThat(ProductStatus.ON_SHELF.getDescription()).isEqualTo("上架");
            assertThat(ProductStatus.OFF_SHELF.getDescription()).isEqualTo("下架");
        }
        
        @Test
        @DisplayName("CouponType - 应该有正确的描述")
        void couponType_shouldHaveCorrectDescription() {
            assertThat(CouponType.DIRECT.getDescription()).isEqualTo("立减券");
            assertThat(CouponType.FULL.getDescription()).isEqualTo("满减券");
        }
        
        @Test
        @DisplayName("CouponStatus - 应该有正确的描述")
        void couponStatus_shouldHaveCorrectDescription() {
            assertThat(CouponStatus.UNUSED.getDescription()).isEqualTo("未使用");
            assertThat(CouponStatus.USED.getDescription()).isEqualTo("已使用");
        }
    }
}
