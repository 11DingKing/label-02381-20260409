package com.welfare.repository;

import com.welfare.entity.Product;
import com.welfare.entity.enums.ProductStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 商品仓储 - 单例模式
 */
public class ProductRepository {
    
    private static volatile ProductRepository instance;
    private final Map<Long, Product> productMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    private ProductRepository() {}
    
    public static ProductRepository getInstance() {
        if (instance == null) {
            synchronized (ProductRepository.class) {
                if (instance == null) {
                    instance = new ProductRepository();
                }
            }
        }
        return instance;
    }
    
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
        }
        productMap.put(product.getId(), product);
        return product;
    }
    
    public Product findById(Long id) {
        return productMap.get(id);
    }
    
    public List<Product> findAll() {
        return new ArrayList<>(productMap.values());
    }
    
    public List<Product> findAllOnShelf() {
        return productMap.values().stream()
            .filter(p -> p.getStatus() == ProductStatus.ON_SHELF)
            .collect(Collectors.toList());
    }
    
    public void delete(Long id) {
        productMap.remove(id);
    }
    
    public void update(Product product) {
        if (product.getId() != null && productMap.containsKey(product.getId())) {
            product.setUpdateTime(java.time.LocalDateTime.now());
            productMap.put(product.getId(), product);
        }
    }
}
