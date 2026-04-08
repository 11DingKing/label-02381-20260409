package com.welfare.integration;

import com.welfare.BaseTest;
import com.welfare.entity.Coupon;
import com.welfare.entity.Order;
import com.welfare.entity.Product;
import com.welfare.entity.User;
import com.welfare.entity.enums.CouponType;
import com.welfare.service.CouponService;
import com.welfare.service.ProductService;
import com.welfare.service.ShoppingService;
import com.welfare.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 集成测试 - 测试完整业务流程
 */
@DisplayName("集成测试")
class IntegrationTest extends BaseTest {
    
    private UserService userService;
    private ProductService productService;
    private CouponService couponService;
    private ShoppingService shoppingService;
    
    @BeforeEach
    void setUp() {
        userService = new UserService();
        productService = new ProductService();
        couponService = new CouponService();
        shoppingService = new ShoppingService();
    }
    
    @Test
    @DisplayName("完整购物流程 - 用户注册、登录、浏览商品、领券、下单")
    void fullShoppingFlow() {
        // 1. 用户注册
        String registerResult = userService.register("测试用户", "13800138001", "Test@123456");
        assertThat(registerResult).contains("注册成功");
        
        // 2. 用户登录
        User user = userService.login("13800138001", "Test@123456");
        assertThat(user).isNotNull();
        assertThat(user.getName()).isEqualTo("测试用户");
        
        // 3. 管理员添加商品
        String addResult = productService.addProduct("iPhone 15", new BigDecimal("5999.00"), 100, "最新款苹果手机");
        assertThat(addResult).contains("商品添加成功");
        
        // 4. 用户浏览商品
        List<Product> products = productService.findAllOnShelf();
        assertThat(products).hasSize(1);
        Product product = products.get(0);
        assertThat(product.getName()).isEqualTo("iPhone 15");
        
        // 5. 用户领取优惠券
        String couponResult = couponService.receiveCoupon(user.getId());
        assertThat(couponResult).contains("恭喜您领取到一张优惠券");
        
        // 6. 查看优惠券
        List<Coupon> coupons = couponService.findUnusedByUserId(user.getId());
        assertThat(coupons).isNotEmpty();
        
        // 7. 用户下单（不使用优惠券）
        String orderResult = shoppingService.createOrder(user.getId(), product.getId(), 1, null);
        assertThat(orderResult).contains("购买成功");
        assertThat(orderResult).contains("5999.00");
        
        // 8. 验证库存减少
        Product updatedProduct = productService.findById(product.getId());
        assertThat(updatedProduct.getStock()).isEqualTo(99);
        
        // 9. 查看订单
        List<Order> orders = shoppingService.findByUserId(user.getId());
        assertThat(orders).hasSize(1);
        Order order = orders.get(0);
        assertThat(order.getProductName()).isEqualTo("iPhone 15");
        assertThat(order.getFinalPrice()).isEqualByComparingTo(new BigDecimal("5999.00"));
    }
    
    @Test
    @DisplayName("使用立减券购物流程")
    void shoppingWithDirectCoupon() {
        // 准备用户和商品
        userService.register("测试用户", "13800138001", "Test@123456");
        User user = userService.login("13800138001", "Test@123456");
        productService.addProduct("测试商品", new BigDecimal("100.00"), 50, "描述");
        Product product = productService.findAllOnShelf().get(0);
        
        // 领取立减券
        Long couponId = getDirectCoupon(user.getId());
        Coupon coupon = couponService.findById(couponId);
        
        // 使用立减券下单
        String orderResult = shoppingService.createOrder(user.getId(), product.getId(), 1, couponId);
        assertThat(orderResult).contains("购买成功");
        assertThat(orderResult).contains("使用优惠券");
        
        // 验证优惠券已使用
        Coupon usedCoupon = couponService.findById(couponId);
        assertThat(usedCoupon.isUsed()).isTrue();
        
        // 验证订单金额
        Order order = shoppingService.findByUserId(user.getId()).get(0);
        BigDecimal expectedFinal = new BigDecimal("100.00").subtract(coupon.getAmount());
        if (expectedFinal.compareTo(BigDecimal.ZERO) < 0) {
            expectedFinal = BigDecimal.ZERO;
        }
        assertThat(order.getFinalPrice()).isEqualByComparingTo(expectedFinal);
    }
    
    @Test
    @DisplayName("使用满减券购物流程")
    void shoppingWithFullCoupon() {
        // 准备用户和商品（价格足够高以满足满减门槛）
        userService.register("测试用户", "13800138001", "Test@123456");
        User user = userService.login("13800138001", "Test@123456");
        productService.addProduct("高价商品", new BigDecimal("600.00"), 50, "描述");
        Product product = productService.findAllOnShelf().get(0);
        
        // 领取满减券
        Long couponId = getFullCoupon(user.getId());
        Coupon coupon = couponService.findById(couponId);
        
        // 使用满减券下单
        String orderResult = shoppingService.createOrder(user.getId(), product.getId(), 1, couponId);
        assertThat(orderResult).contains("购买成功");
        
        // 验证订单金额
        Order order = shoppingService.findByUserId(user.getId()).get(0);
        BigDecimal expectedFinal = new BigDecimal("600.00").subtract(coupon.getAmount());
        assertThat(order.getFinalPrice()).isEqualByComparingTo(expectedFinal);
    }
    
    @Test
    @DisplayName("商品上下架流程")
    void productShelfManagement() {
        // 添加商品
        productService.addProduct("测试商品", new BigDecimal("100.00"), 50, "描述");
        Product product = productService.findAll().get(0);
        
        // 验证初始状态为上架
        assertThat(product.isOnShelf()).isTrue();
        assertThat(productService.findAllOnShelf()).hasSize(1);
        
        // 下架商品
        String offResult = productService.offShelf(product.getId());
        assertThat(offResult).contains("下架成功");
        assertThat(productService.findAllOnShelf()).isEmpty();
        
        // 上架商品
        String onResult = productService.onShelf(product.getId());
        assertThat(onResult).contains("上架成功");
        assertThat(productService.findAllOnShelf()).hasSize(1);
    }
    
    @Test
    @DisplayName("并发安全测试 - 多用户同时购买")
    void concurrentPurchase() throws InterruptedException {
        // 准备商品（库存10）
        productService.addProduct("限量商品", new BigDecimal("100.00"), 10, "描述");
        Product product = productService.findAllOnShelf().get(0);
        
        // 创建多个用户
        for (int i = 1; i <= 5; i++) {
            userService.register("用户" + i, "1380013800" + i, "Test@123456");
        }
        
        // 模拟多用户购买
        Thread[] threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int userId = i + 1;
            threads[i] = new Thread(() -> {
                shoppingService.createOrder((long) userId, product.getId(), 2, null);
            });
        }
        
        // 启动所有线程
        for (Thread thread : threads) {
            thread.start();
        }
        
        // 等待所有线程完成
        for (Thread thread : threads) {
            thread.join();
        }
        
        // 验证库存（应该为0，因为5个用户各买2个）
        Product updatedProduct = productService.findById(product.getId());
        assertThat(updatedProduct.getStock()).isEqualTo(0);
    }
    
    /**
     * 获取一张立减券
     */
    private Long getDirectCoupon(Long userId) {
        for (int i = 0; i < 20; i++) {
            couponService.receiveCoupon(userId);
            List<Coupon> coupons = couponService.findUnusedByUserId(userId);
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
    private Long getFullCoupon(Long userId) {
        for (int i = 0; i < 20; i++) {
            couponService.receiveCoupon(userId);
            List<Coupon> coupons = couponService.findUnusedByUserId(userId);
            for (Coupon c : coupons) {
                if (c.getType() == CouponType.FULL) {
                    return c.getId();
                }
            }
        }
        throw new RuntimeException("无法获取满减券");
    }
}
