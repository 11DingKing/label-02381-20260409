package com.welfare.repository;

import com.welfare.entity.Coupon;
import com.welfare.entity.enums.CouponStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 优惠券仓储 - 单例模式
 */
public class CouponRepository {
    
    private static volatile CouponRepository instance;
    private final Map<Long, Coupon> couponMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    private CouponRepository() {}
    
    public static CouponRepository getInstance() {
        if (instance == null) {
            synchronized (CouponRepository.class) {
                if (instance == null) {
                    instance = new CouponRepository();
                }
            }
        }
        return instance;
    }
    
    public Coupon save(Coupon coupon) {
        if (coupon.getId() == null) {
            coupon.setId(idGenerator.getAndIncrement());
        }
        couponMap.put(coupon.getId(), coupon);
        return coupon;
    }
    
    public Coupon findById(Long id) {
        return couponMap.get(id);
    }
    
    public List<Coupon> findByUserId(Long userId) {
        return couponMap.values().stream()
            .filter(c -> c.getUserId().equals(userId))
            .collect(Collectors.toList());
    }
    
    public List<Coupon> findUnusedByUserId(Long userId) {
        return couponMap.values().stream()
            .filter(c -> c.getUserId().equals(userId) && c.getStatus() == CouponStatus.UNUSED)
            .collect(Collectors.toList());
    }
    
    public List<Coupon> findAll() {
        return new ArrayList<>(couponMap.values());
    }
    
    public void update(Coupon coupon) {
        if (coupon.getId() != null && couponMap.containsKey(coupon.getId())) {
            couponMap.put(coupon.getId(), coupon);
        }
    }
}
