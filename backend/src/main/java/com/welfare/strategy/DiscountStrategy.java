package com.welfare.strategy;

import com.welfare.entity.Coupon;
import java.math.BigDecimal;

/**
 * 优惠券折扣策略接口 - 策略模式
 */
public interface DiscountStrategy {
    
    /**
     * 计算折扣后的价格
     * @param originalPrice 原价
     * @param coupon 优惠券
     * @return 折扣后价格
     */
    BigDecimal calculate(BigDecimal originalPrice, Coupon coupon);
    
    /**
     * 检查优惠券是否可用
     * @param originalPrice 原价
     * @param coupon 优惠券
     * @return 是否可用
     */
    boolean isApplicable(BigDecimal originalPrice, Coupon coupon);
    
    /**
     * 获取策略描述
     * @return 描述
     */
    String getDescription();
}
