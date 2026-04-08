package com.welfare.entity;

import com.welfare.entity.enums.UserRole;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
public class User {
    
    private Long id;
    private String name;
    private String phone;
    private String password;
    private UserRole role;
    private LocalDateTime createTime;
    
    public User() {
        this.role = UserRole.USER;
        this.createTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }
    
    @Override
    public String toString() {
        return String.format("用户[ID=%d, 姓名=%s, 手机=%s, 角色=%s]", 
            id, name, phone, role.getDescription());
    }
}
