package com.welfare;

import com.welfare.repository.CouponRepository;
import com.welfare.repository.OrderRepository;
import com.welfare.repository.ProductRepository;
import com.welfare.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Field;

/**
 * 测试基类 - 提供仓库重置功能
 */
public abstract class BaseTest {
    
    @BeforeEach
    void resetRepositories() throws Exception {
        // 重置所有单例仓库，确保测试隔离
        resetSingleton(UserRepository.class, "instance");
        resetSingleton(ProductRepository.class, "instance");
        resetSingleton(CouponRepository.class, "instance");
        resetSingleton(OrderRepository.class, "instance");
    }
    
    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        Field instance = clazz.getDeclaredField(fieldName);
        instance.setAccessible(true);
        instance.set(null, null);
    }
}
