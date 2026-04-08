package com.welfare.strategy;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * 满减券策略 - 满足门槛后减去固定金额
 */
public class FullDiscountStrategy implements DiscountStrategy {
    
    private static final Logger logger = LoggerFactory.getLogger(FullDiscountStrategy.class);
    
    @Override
    public BigDecimal calculate(BigDecimal originalPrice, Coupon coupon) {
        if (!isApplicable(originalPrice, coupon)) {
            logger.debug("满减券不适用，返回原价: originalPrice={}, threshold={}", 
                originalPrice, coupon != null ? coupon.getThreshold() : "null");
            return originalPrice;
        }
        // 检查是否满足门槛
        if (originalPrice.compareTo(coupon.getThreshold()) < 0) {
            logger.debug("未满足满减门槛，返回原价: originalPrice={}, threshold={}", 
                originalPrice, coupon.getThreshold());
            return originalPrice;
        }
        BigDecimal result = originalPrice.subtract(coupon.getAmount());
        // 确保价格不为负数
        if (result.compareTo(BigDecimal.ZERO) <= 0) {
            logger.debug("满减后价格为负，返回0: originalPrice={}, couponAmount={}", 
                originalPrice, coupon.getAmount());
            return BigDecimal.ZERO;
        }
        logger.debug("满减券计算完成: originalPrice={}, threshold={}, couponAmount={}, finalPrice={}", 
            originalPrice, coupon.getThreshold(), coupon.getAmount(), result);
        return result;
    }
    
    @Override
    public boolean isApplicable(BigDecimal originalPrice, Coupon coupon) {
        if (coupon == null || coupon.getType() != CouponType.FULL) {
            return false;
        }
        // 满减券需要满足门槛才能使用
        return originalPrice.compareTo(coupon.getThreshold()) >= 0;
    }
    
    @Override
    public String getDescription() {
        return "满减券策略：满足门槛金额后减去优惠券面额";
    }
}
