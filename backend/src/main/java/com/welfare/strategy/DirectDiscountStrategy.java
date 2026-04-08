package com.welfare.strategy;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * 立减券策略 - 直接减去固定金额
 */
public class DirectDiscountStrategy implements DiscountStrategy {
    
    private static final Logger logger = LoggerFactory.getLogger(DirectDiscountStrategy.class);
    
    @Override
    public BigDecimal calculate(BigDecimal originalPrice, Coupon coupon) {
        if (!isApplicable(originalPrice, coupon)) {
            logger.debug("立减券不适用，返回原价: originalPrice={}", originalPrice);
            return originalPrice;
        }
        BigDecimal result = originalPrice.subtract(coupon.getAmount());
        // 确保价格不为负数
        if (result.compareTo(BigDecimal.ZERO) <= 0) {
            logger.debug("立减后价格为负，返回0: originalPrice={}, couponAmount={}", originalPrice, coupon.getAmount());
            return BigDecimal.ZERO;
        }
        logger.debug("立减券计算完成: originalPrice={}, couponAmount={}, finalPrice={}", 
            originalPrice, coupon.getAmount(), result);
        return result;
    }
    
    @Override
    public boolean isApplicable(BigDecimal originalPrice, Coupon coupon) {
        return coupon != null && coupon.getType() == CouponType.DIRECT;
    }
    
    @Override
    public String getDescription() {
        return "立减券策略：直接减去优惠券面额";
    }
}
