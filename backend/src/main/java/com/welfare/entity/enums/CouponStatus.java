package com.welfare.entity.enums;

/**
 * 优惠券状态枚举
 */
public enum CouponStatus {
    
    UNUSED(0, "未使用"),
    USED(1, "已使用");
    
    private final int code;
    private final String description;
    
    CouponStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public int getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
}
