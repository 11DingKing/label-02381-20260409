package com.welfare.entity.enums;

/**
 * 商品状态枚举
 */
public enum ProductStatus {
    
    OFF_SHELF(0, "下架"),
    ON_SHELF(1, "上架");
    
    private final int code;
    private final String description;
    
    ProductStatus(int code, String description) {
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
