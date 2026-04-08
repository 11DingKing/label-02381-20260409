package com.welfare.repository;

import com.welfare.entity.Order;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 订单仓储 - 单例模式
 */
public class OrderRepository {
    
    private static volatile OrderRepository instance;
    private final Map<Long, Order> orderMap = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    private OrderRepository() {}
    
    public static OrderRepository getInstance() {
        if (instance == null) {
            synchronized (OrderRepository.class) {
                if (instance == null) {
                    instance = new OrderRepository();
                }
            }
        }
        return instance;
    }
    
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idGenerator.getAndIncrement());
        }
        orderMap.put(order.getId(), order);
        return order;
    }
    
    public Order findById(Long id) {
        return orderMap.get(id);
    }
    
    public List<Order> findByUserId(Long userId) {
        return orderMap.values().stream()
            .filter(o -> o.getUserId().equals(userId))
            .collect(Collectors.toList());
    }
    
    public List<Order> findAll() {
        return new ArrayList<>(orderMap.values());
    }
}
