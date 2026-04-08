package com.welfare.entity;

import com.welfare.entity.enums.ProductStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 */
public class Product {
    
    private Long id;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private ProductStatus status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    public Product() {
        this.status = ProductStatus.ON_SHELF;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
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
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Integer getStock() {
        return stock;
    }
    
    public void setStock(Integer stock) {
        this.stock = stock;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public ProductStatus getStatus() {
        return status;
    }
    
    public void setStatus(ProductStatus status) {
        this.status = status;
        this.updateTime = LocalDateTime.now();
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public boolean isOnShelf() {
        return this.status == ProductStatus.ON_SHELF;
    }
    
    @Override
    public String toString() {
        return String.format("商品[ID=%d, 名称=%s, 价格=%.2f, 库存=%d, 状态=%s, 描述=%s]",
            id, name, price, stock, status.getDescription(), description);
    }
}
