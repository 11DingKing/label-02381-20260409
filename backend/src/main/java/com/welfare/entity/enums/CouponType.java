package com.welfare.entity.enums;

/**
 * 优惠券类型枚举
 */
public enum CouponType {
    
    DIRECT(1, "立减券"),
    FULL(2, "满减券");
    
    private final int code;
    private final String description;
    
    CouponType(int code, String description) {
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
