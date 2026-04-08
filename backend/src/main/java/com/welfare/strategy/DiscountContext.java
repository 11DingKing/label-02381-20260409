package com.welfare.strategy;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 折扣策略上下文 - 策略模式
 */
public class DiscountContext {
    
    private static final Logger logger = LoggerFactory.getLogger(DiscountContext.class);
    private final Map<CouponType, DiscountStrategy> strategyMap = new HashMap<>();
    
    public DiscountContext() {
        // 注册策略
        strategyMap.put(CouponType.DIRECT, new DirectDiscountStrategy());
        strategyMap.put(CouponType.FULL, new FullDiscountStrategy());
        logger.debug("折扣策略上下文初始化完成，已注册策略: {}", strategyMap.keySet());
    }
    
    /**
     * 根据优惠券类型获取对应策略并计算折扣
     * @param originalPrice 原价
     * @param coupon 优惠券
     * @return 折扣后价格
     */
    public BigDecimal executeDiscount(BigDecimal originalPrice, Coupon coupon) {
        if (coupon == null) {
            logger.debug("优惠券为空，返回原价: {}", originalPrice);
            return originalPrice;
        }
        DiscountStrategy strategy = strategyMap.get(coupon.getType());
        if (strategy == null) {
            logger.warn("未找到对应的折扣策略: couponType={}", coupon.getType());
            return originalPrice;
        }
        BigDecimal result = strategy.calculate(originalPrice, coupon);
        logger.debug("执行折扣策略: strategy={}, originalPrice={}, finalPrice={}", 
            strategy.getDescription(), originalPrice, result);
        return result;
    }
    
    /**
     * 检查优惠券是否可用于当前订单
     * @param originalPrice 原价
     * @param coupon 优惠券
     * @return 是否可用
     */
    public boolean isApplicable(BigDecimal originalPrice, Coupon coupon) {
        if (coupon == null) {
            return false;
        }
        DiscountStrategy strategy = strategyMap.get(coupon.getType());
        if (strategy == null) {
            logger.warn("未找到对应的折扣策略: couponType={}", coupon.getType());
            return false;
        }
        boolean applicable = strategy.isApplicable(originalPrice, coupon);
        logger.debug("检查优惠券可用性: couponType={}, originalPrice={}, applicable={}", 
            coupon.getType(), originalPrice, applicable);
        return applicable;
    }
    
    /**
     * 计算优惠金额
     * @param originalPrice 原价
     * @param coupon 优惠券
     * @return 优惠金额
     */
    public BigDecimal calculateDiscount(BigDecimal originalPrice, Coupon coupon) {
        BigDecimal finalPrice = executeDiscount(originalPrice, coupon);
        BigDecimal discount = originalPrice.subtract(finalPrice);
        logger.debug("计算优惠金额: originalPrice={}, finalPrice={}, discount={}", 
            originalPrice, finalPrice, discount);
        return discount;
    }
}
