package com.welfare.repository;

import com.welfare.entity.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 用户仓储 - 单例模式
 */
public class UserRepository {
    
    private static volatile UserRepository instance;
    private final Map<Long, User> userMap = new ConcurrentHashMap<>();
    private final Map<String, User> phoneIndex = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    private UserRepository() {}
    
    public static UserRepository getInstance() {
        if (instance == null) {
            synchronized (UserRepository.class) {
                if (instance == null) {
                    instance = new UserRepository();
                }
            }
        }
        return instance;
    }
    
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.getAndIncrement());
        }
        userMap.put(user.getId(), user);
        phoneIndex.put(user.getPhone(), user);
        return user;
    }
    
    public User findById(Long id) {
        return userMap.get(id);
    }
    
    public User findByPhone(String phone) {
        return phoneIndex.get(phone);
    }
    
    public boolean existsByPhone(String phone) {
        return phoneIndex.containsKey(phone);
    }
    
    public List<User> findAll() {
        return new ArrayList<>(userMap.values());
    }
    
    public void delete(Long id) {
        User user = userMap.remove(id);
        if (user != null) {
            phoneIndex.remove(user.getPhone());
        }
    }
}
