package com.welfare.service;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import com.welfare.repository.CouponRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * 优惠券服务
 */
public class CouponService {
    
    private static final Logger logger = LoggerFactory.getLogger(CouponService.class);
    private final CouponRepository couponRepository = CouponRepository.getInstance();
    private final Random random = new Random();
    
    // 立减券金额范围
    private static final int DIRECT_MIN = 5;
    private static final int DIRECT_MAX = 50;
    
    // 满减券配置
    private static final int[][] FULL_DISCOUNT_CONFIG = {
        {50, 5},    // 满50减5
        {100, 10},  // 满100减10
        {200, 30},  // 满200减30
        {300, 50},  // 满300减50
        {500, 80}   // 满500减80
    };
    
    /**
     * 领取随机优惠券
     * @param userId 用户ID
     * @return 领取结果
     */
    public String receiveCoupon(Long userId) {
        logger.debug("开始领取优惠券: userId={}", userId);
        
        // 随机决定优惠券类型
        CouponType type = random.nextBoolean() ? CouponType.DIRECT : CouponType.FULL;
        
        Coupon coupon = new Coupon();
        coupon.setUserId(userId);
        coupon.setType(type);
        coupon.setStatus(CouponStatus.UNUSED);
        
        if (type == CouponType.DIRECT) {
            // 立减券：随机金额
            int amount = DIRECT_MIN + random.nextInt(DIRECT_MAX - DIRECT_MIN + 1);
            coupon.setAmount(new BigDecimal(amount));
            coupon.setThreshold(BigDecimal.ZERO);
            logger.debug("生成立减券: amount={}", amount);
        } else {
            // 满减券：从配置中随机选择
            int[] config = FULL_DISCOUNT_CONFIG[random.nextInt(FULL_DISCOUNT_CONFIG.length)];
            coupon.setThreshold(new BigDecimal(config[0]));
            coupon.setAmount(new BigDecimal(config[1]));
            logger.debug("生成满减券: threshold={}, amount={}", config[0], config[1]);
        }
        
        couponRepository.save(coupon);
        logger.info("用户领取优惠券成功: userId={}, couponId={}, type={}, amount={}, threshold={}", 
            userId, coupon.getId(), coupon.getType(), coupon.getAmount(), coupon.getThreshold());
        
        // 构建更详细的领取成功提示，体现"随机"特性
        StringBuilder message = new StringBuilder();
        message.append("🎉 恭喜您随机获得一张优惠券！\n");
        if (type == CouponType.DIRECT) {
            message.append("   类型：立减券（随机金额）\n");
            message.append("   优惠：直接立减 ").append(coupon.getAmount()).append(" 元\n");
            message.append("   使用条件：无门槛，购物即可使用\n");
        } else {
            message.append("   类型：满减券（随机档位）\n");
            message.append("   优惠：满 ").append(coupon.getThreshold()).append(" 元减 ").append(coupon.getAmount()).append(" 元\n");
            message.append("   使用条件：订单金额需满 ").append(coupon.getThreshold()).append(" 元\n");
        }
        message.append("   优惠券ID：").append(coupon.getId());
        
        return message.toString();
    }
    
    /**
     * 查询用户所有优惠券
     */
    public List<Coupon> findByUserId(Long userId) {
        List<Coupon> coupons = couponRepository.findByUserId(userId);
        logger.debug("查询用户优惠券: userId={}, count={}", userId, coupons.size());
        return coupons;
    }
    
    /**
     * 查询用户未使用的优惠券
     */
    public List<Coupon> findUnusedByUserId(Long userId) {
        List<Coupon> coupons = couponRepository.findUnusedByUserId(userId);
        logger.debug("查询用户未使用优惠券: userId={}, count={}", userId, coupons.size());
        return coupons;
    }
    
    /**
     * 根据ID查找优惠券
     */
    public Coupon findById(Long id) {
        logger.debug("查找优惠券: id={}", id);
        return couponRepository.findById(id);
    }
    
    /**
     * 使用优惠券
     */
    public void useCoupon(Long couponId) {
        logger.debug("开始使用优惠券: couponId={}", couponId);
        
        Coupon coupon = couponRepository.findById(couponId);
        if (coupon != null) {
            coupon.markAsUsed();
            couponRepository.update(coupon);
            logger.info("优惠券已使用: couponId={}, userId={}, type={}, amount={}", 
                couponId, coupon.getUserId(), coupon.getType(), coupon.getAmount());
        } else {
            logger.warn("使用优惠券失败：优惠券不存在, couponId={}", couponId);
        }
    }
}
