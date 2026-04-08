package com.welfare.repository;

import com.welfare.BaseTest;
import com.welfare.entity.Coupon;
import com.welfare.entity.Order;
import com.welfare.entity.Product;
import com.welfare.entity.User;
import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import com.welfare.entity.enums.ProductStatus;
import com.welfare.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 仓储层测试类
 */
@DisplayName("仓储层测试")
class RepositoryTest extends BaseTest {
    
    @Nested
    @DisplayName("用户仓储测试")
    class UserRepositoryTest {
        
        private UserRepository userRepository;
        
        @BeforeEach
        void setUp() {
            userRepository = UserRepository.getInstance();
        }
        
        @Test
        @DisplayName("单例模式 - 应该返回同一实例")
        void getInstance_shouldReturnSameInstance() {
            UserRepository instance1 = UserRepository.getInstance();
            UserRepository instance2 = UserRepository.getInstance();
            
            assertThat(instance1).isSameAs(instance2);
        }
        
        @Test
        @DisplayName("保存用户 - 应该自动生成ID")
        void save_shouldGenerateId() {
            User user = createUser("张三", "13800138001");
            
            userRepository.save(user);
            
            assertThat(user.getId()).isNotNull();
            assertThat(user.getId()).isEqualTo(1L);
        }
        
        @Test
        @DisplayName("根据ID查找用户")
        void findById_shouldReturnUser() {
            User user = createUser("张三", "13800138001");
            userRepository.save(user);
            
            User found = userRepository.findById(user.getId());
            
            assertThat(found).isNotNull();
            assertThat(found.getName()).isEqualTo("张三");
        }
        
        @Test
        @DisplayName("根据手机号查找用户")
        void findByPhone_shouldReturnUser() {
            User user = createUser("张三", "13800138001");
            userRepository.save(user);
            
            User found = userRepository.findByPhone("13800138001");
            
            assertThat(found).isNotNull();
            assertThat(found.getName()).isEqualTo("张三");
        }
        
        @Test
        @DisplayName("检查手机号是否存在")
        void existsByPhone_shouldReturnCorrectResult() {
            User user = createUser("张三", "13800138001");
            userRepository.save(user);
            
            assertThat(userRepository.existsByPhone("13800138001")).isTrue();
            assertThat(userRepository.existsByPhone("13900139001")).isFalse();
        }
        
        @Test
        @DisplayName("查找所有用户")
        void findAll_shouldReturnAllUsers() {
            userRepository.save(createUser("张三", "13800138001"));
            userRepository.save(createUser("李四", "13800138002"));
            
            List<User> users = userRepository.findAll();
            
            assertThat(users).hasSize(2);
        }
        
        @Test
        @DisplayName("删除用户")
        void delete_shouldRemoveUser() {
            User user = createUser("张三", "13800138001");
            userRepository.save(user);
            
            userRepository.delete(user.getId());
            
            assertThat(userRepository.findById(user.getId())).isNull();
            assertThat(userRepository.findByPhone("13800138001")).isNull();
        }
        
        private User createUser(String name, String phone) {
            User user = new User();
            user.setName(name);
            user.setPhone(phone);
            user.setPassword("Test@123456");
            user.setRole(UserRole.USER);
            return user;
        }
    }
    
    @Nested
    @DisplayName("商品仓储测试")
    class ProductRepositoryTest {
        
        private ProductRepository productRepository;
        
        @BeforeEach
        void setUp() {
            productRepository = ProductRepository.getInstance();
        }
        
        @Test
        @DisplayName("单例模式 - 应该返回同一实例")
        void getInstance_shouldReturnSameInstance() {
            ProductRepository instance1 = ProductRepository.getInstance();
            ProductRepository instance2 = ProductRepository.getInstance();
            
            assertThat(instance1).isSameAs(instance2);
        }
        
        @Test
        @DisplayName("保存商品 - 应该自动生成ID")
        void save_shouldGenerateId() {
            Product product = createProduct("测试商品", new BigDecimal("99.99"));
            
            productRepository.save(product);
            
            assertThat(product.getId()).isNotNull();
        }
        
        @Test
        @DisplayName("查找所有上架商品")
        void findAllOnShelf_shouldReturnOnlyOnShelf() {
            Product p1 = createProduct("商品1", new BigDecimal("10"));
            Product p2 = createProduct("商品2", new BigDecimal("20"));
            p2.setStatus(ProductStatus.OFF_SHELF);
            
            productRepository.save(p1);
            productRepository.save(p2);
            
            List<Product> onShelf = productRepository.findAllOnShelf();
            
            assertThat(onShelf).hasSize(1);
            assertThat(onShelf.get(0).getName()).isEqualTo("商品1");
        }
        
        @Test
        @DisplayName("更新商品")
        void update_shouldUpdateProduct() {
            Product product = createProduct("原名称", new BigDecimal("10"));
            productRepository.save(product);
            
            product.setName("新名称");
            productRepository.update(product);
            
            Product found = productRepository.findById(product.getId());
            assertThat(found.getName()).isEqualTo("新名称");
        }
        
        @Test
        @DisplayName("删除商品")
        void delete_shouldRemoveProduct() {
            Product product = createProduct("测试商品", new BigDecimal("10"));
            productRepository.save(product);
            
            productRepository.delete(product.getId());
            
            assertThat(productRepository.findById(product.getId())).isNull();
        }
        
        private Product createProduct(String name, BigDecimal price) {
            Product product = new Product();
            product.setName(name);
            product.setPrice(price);
            product.setStock(100);
            product.setDescription("描述");
            product.setStatus(ProductStatus.ON_SHELF);
            return product;
        }
    }
    
    @Nested
    @DisplayName("优惠券仓储测试")
    class CouponRepositoryTest {
        
        private CouponRepository couponRepository;
        
        @BeforeEach
        void setUp() {
            couponRepository = CouponRepository.getInstance();
        }
        
        @Test
        @DisplayName("单例模式 - 应该返回同一实例")
        void getInstance_shouldReturnSameInstance() {
            CouponRepository instance1 = CouponRepository.getInstance();
            CouponRepository instance2 = CouponRepository.getInstance();
            
            assertThat(instance1).isSameAs(instance2);
        }
        
        @Test
        @DisplayName("根据用户ID查找优惠券")
        void findByUserId_shouldReturnUserCoupons() {
            couponRepository.save(createCoupon(1L));
            couponRepository.save(createCoupon(1L));
            couponRepository.save(createCoupon(2L));
            
            List<Coupon> coupons = couponRepository.findByUserId(1L);
            
            assertThat(coupons).hasSize(2);
            assertThat(coupons).allMatch(c -> c.getUserId().equals(1L));
        }
        
        @Test
        @DisplayName("查找用户未使用的优惠券")
        void findUnusedByUserId_shouldReturnUnusedOnly() {
            Coupon c1 = createCoupon(1L);
            Coupon c2 = createCoupon(1L);
            c2.setStatus(CouponStatus.USED);
            
            couponRepository.save(c1);
            couponRepository.save(c2);
            
            List<Coupon> unused = couponRepository.findUnusedByUserId(1L);
            
            assertThat(unused).hasSize(1);
            assertThat(unused.get(0).getStatus()).isEqualTo(CouponStatus.UNUSED);
        }
        
        @Test
        @DisplayName("更新优惠券")
        void update_shouldUpdateCoupon() {
            Coupon coupon = createCoupon(1L);
            couponRepository.save(coupon);
            
            coupon.setStatus(CouponStatus.USED);
            couponRepository.update(coupon);
            
            Coupon found = couponRepository.findById(coupon.getId());
            assertThat(found.getStatus()).isEqualTo(CouponStatus.USED);
        }
        
        private Coupon createCoupon(Long userId) {
            Coupon coupon = new Coupon();
            coupon.setUserId(userId);
            coupon.setType(CouponType.DIRECT);
            coupon.setAmount(new BigDecimal("10"));
            coupon.setThreshold(BigDecimal.ZERO);
            coupon.setStatus(CouponStatus.UNUSED);
            return coupon;
        }
    }
    
    @Nested
    @DisplayName("订单仓储测试")
    class OrderRepositoryTest {
        
        private OrderRepository orderRepository;
        
        @BeforeEach
        void setUp() {
            orderRepository = OrderRepository.getInstance();
        }
        
        @Test
        @DisplayName("单例模式 - 应该返回同一实例")
        void getInstance_shouldReturnSameInstance() {
            OrderRepository instance1 = OrderRepository.getInstance();
            OrderRepository instance2 = OrderRepository.getInstance();
            
            assertThat(instance1).isSameAs(instance2);
        }
        
        @Test
        @DisplayName("保存订单 - 应该自动生成ID")
        void save_shouldGenerateId() {
            Order order = createOrder(1L);
            
            orderRepository.save(order);
            
            assertThat(order.getId()).isNotNull();
        }
        
        @Test
        @DisplayName("根据用户ID查找订单")
        void findByUserId_shouldReturnUserOrders() {
            orderRepository.save(createOrder(1L));
            orderRepository.save(createOrder(1L));
            orderRepository.save(createOrder(2L));
            
            List<Order> orders = orderRepository.findByUserId(1L);
            
            assertThat(orders).hasSize(2);
            assertThat(orders).allMatch(o -> o.getUserId().equals(1L));
        }
        
        @Test
        @DisplayName("查找所有订单")
        void findAll_shouldReturnAllOrders() {
            orderRepository.save(createOrder(1L));
            orderRepository.save(createOrder(2L));
            
            List<Order> orders = orderRepository.findAll();
            
            assertThat(orders).hasSize(2);
        }
        
        private Order createOrder(Long userId) {
            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(1L);
            order.setProductName("测试商品");
            order.setQuantity(1);
            order.setOriginalPrice(new BigDecimal("100"));
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setFinalPrice(new BigDecimal("100"));
            return order;
        }
    }
}
