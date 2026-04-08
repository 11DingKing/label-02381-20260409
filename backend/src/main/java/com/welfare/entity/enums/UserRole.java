package com.welfare.entity.enums;

/**
 * 用户角色枚举
 */
public enum UserRole {
    
    USER(0, "普通用户"),
    ADMIN(1, "管理员");
    
    private final int code;
    private final String description;
    
    UserRole(int code, String description) {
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
