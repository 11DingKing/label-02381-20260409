package com.welfare.entity;

import com.welfare.entity.enums.CouponStatus;
import com.welfare.entity.enums.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体
 */
public class Coupon {
    
    private Long id;
    private Long userId;
    private CouponType type;
    private BigDecimal amount;
    private BigDecimal threshold; // 满减门槛，立减券为0
    private CouponStatus status;
    private LocalDateTime createTime;
    
    public Coupon() {
        this.status = CouponStatus.UNUSED;
        this.createTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public CouponType getType() {
        return type;
    }
    
    public void setType(CouponType type) {
        this.type = type;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getThreshold() {
        return threshold;
    }
    
    public void setThreshold(BigDecimal threshold) {
        this.threshold = threshold;
    }
    
    public CouponStatus getStatus() {
        return status;
    }
    
    public void setStatus(CouponStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public boolean isUsed() {
        return this.status == CouponStatus.USED;
    }
    
    public void markAsUsed() {
        this.status = CouponStatus.USED;
    }
    
    @Override
    public String toString() {
        if (type == CouponType.DIRECT) {
            return String.format("优惠券[ID=%d, 类型=%s, 立减%.2f元, 状态=%s]",
                id, type.getDescription(), amount, status.getDescription());
        } else {
            return String.format("优惠券[ID=%d, 类型=%s, 满%.2f减%.2f元, 状态=%s]",
                id, type.getDescription(), threshold, amount, status.getDescription());
        }
    }
}
