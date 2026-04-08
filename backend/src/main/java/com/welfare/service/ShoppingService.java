package com.welfare.service;

import com.welfare.entity.Coupon;
import com.welfare.entity.Order;
import com.welfare.entity.Product;
import com.welfare.repository.OrderRepository;
import com.welfare.strategy.DiscountContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物服务
 */
public class ShoppingService {
    
    private static final Logger logger = LoggerFactory.getLogger(ShoppingService.class);
    private final OrderRepository orderRepository = OrderRepository.getInstance();
    private final ProductService productService = new ProductService();
    private final CouponService couponService = new CouponService();
    private final DiscountContext discountContext = new DiscountContext();
    
    /**
     * 创建订单
     * @param userId 用户ID
     * @param productId 商品ID
     * @param quantity 数量
     * @param couponId 优惠券ID（可为null）
     * @return 订单结果
     */
    public String createOrder(Long userId, Long productId, int quantity, Long couponId) {
        logger.debug("开始创建订单: userId={}, productId={}, quantity={}, couponId={}", 
            userId, productId, quantity, couponId);
        
        // 校验商品
        Product product = productService.findById(productId);
        if (product == null) {
            logger.warn("创建订单失败：商品不存在, productId={}", productId);
            return "购买失败：商品不存在";
        }
        if (!product.isOnShelf()) {
            logger.warn("创建订单失败：商品已下架, productId={}, productName={}", productId, product.getName());
            return "购买失败：商品已下架";
        }
        if (product.getStock() < quantity) {
            logger.warn("创建订单失败：库存不足, productId={}, stock={}, requestedQuantity={}", 
                productId, product.getStock(), quantity);
            return "购买失败：库存不足，当前库存：" + product.getStock();
        }
        if (quantity <= 0) {
            logger.warn("创建订单失败：购买数量无效, quantity={}", quantity);
            return "购买失败：购买数量必须大于0";
        }
        
        // 计算原价
        BigDecimal originalPrice = product.getPrice().multiply(new BigDecimal(quantity));
        logger.debug("计算订单原价: unitPrice={}, quantity={}, originalPrice={}", 
            product.getPrice(), quantity, originalPrice);
        
        // 处理优惠券
        Coupon coupon = null;
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal finalPrice = originalPrice;
        
        if (couponId != null) {
            logger.debug("处理优惠券: couponId={}", couponId);
            coupon = couponService.findById(couponId);
            if (coupon == null) {
                logger.warn("创建订单失败：优惠券不存在, couponId={}", couponId);
                return "购买失败：优惠券不存在";
            }
            if (!coupon.getUserId().equals(userId)) {
                logger.warn("创建订单失败：优惠券不属于当前用户, couponId={}, couponUserId={}, currentUserId={}", 
                    couponId, coupon.getUserId(), userId);
                return "购买失败：该优惠券不属于您";
            }
            if (coupon.isUsed()) {
                logger.warn("创建订单失败：优惠券已使用, couponId={}", couponId);
                return "购买失败：该优惠券已被使用";
            }
            
            // 使用策略模式计算折扣
            if (!discountContext.isApplicable(originalPrice, coupon)) {
                logger.warn("创建订单失败：优惠券不满足使用条件, couponId={}, couponType={}, threshold={}, originalPrice={}", 
                    couponId, coupon.getType(), coupon.getThreshold(), originalPrice);
                return "购买失败：优惠券不满足使用条件（满减券需满足门槛金额）";
            }
            
            finalPrice = discountContext.executeDiscount(originalPrice, coupon);
            discountAmount = discountContext.calculateDiscount(originalPrice, coupon);
            logger.debug("优惠券计算完成: originalPrice={}, discountAmount={}, finalPrice={}", 
                originalPrice, discountAmount, finalPrice);
        }
        
        // 扣减库存
        if (!productService.reduceStock(productId, quantity)) {
            logger.error("创建订单失败：库存扣减失败, productId={}, quantity={}", productId, quantity);
            return "购买失败：库存扣减失败";
        }
        
        // 使用优惠券
        if (coupon != null) {
            couponService.useCoupon(couponId);
        }
        
        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setQuantity(quantity);
        order.setOriginalPrice(originalPrice);
        order.setCouponId(couponId);
        order.setDiscountAmount(discountAmount);
        order.setFinalPrice(finalPrice);
        
        orderRepository.save(order);
        logger.info("订单创建成功: orderId={}, userId={}, productId={}, productName={}, quantity={}, originalPrice={}, discountAmount={}, finalPrice={}, couponId={}", 
            order.getId(), userId, productId, product.getName(), quantity, originalPrice, discountAmount, finalPrice, couponId);
        
        StringBuilder result = new StringBuilder();
        result.append("========== 购买成功 ==========\n");
        result.append("订单编号：").append(order.getId()).append("\n");
        result.append("商品名称：").append(product.getName()).append("\n");
        result.append("购买数量：").append(quantity).append("\n");
        result.append("商品单价：").append(product.getPrice()).append("元\n");
        result.append("订单原价：").append(originalPrice).append("元\n");
        if (coupon != null) {
            result.append("使用优惠券：").append(coupon.toString()).append("\n");
            result.append("优惠金额：").append(discountAmount).append("元\n");
        }
        result.append("实付金额：").append(finalPrice).append("元\n");
        result.append("==============================");
        
        return result.toString();
    }
    
    /**
     * 查询用户订单
     */
    public List<Order> findByUserId(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        logger.debug("查询用户订单: userId={}, count={}", userId, orders.size());
        return orders;
    }
}
