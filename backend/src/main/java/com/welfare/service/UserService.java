package com.welfare.service;

import com.welfare.entity.User;
import com.welfare.entity.enums.UserRole;
import com.welfare.repository.UserRepository;
import com.welfare.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户服务
 */
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository = UserRepository.getInstance();
    
    /**
     * 用户注册
     * @param name 姓名
     * @param phone 手机号
     * @param password 密码
     * @return 注册结果
     */
    public String register(String name, String phone, String password) {
        logger.debug("开始用户注册流程: name={}, phone={}", name, phone);
        
        // 参数校验
        if (name == null || name.trim().isEmpty()) {
            logger.warn("注册失败：姓名为空");
            return "注册失败：姓名不能为空";
        }
        if (phone == null || phone.trim().isEmpty()) {
            logger.warn("注册失败：手机号为空");
            return "注册失败：手机号不能为空";
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            logger.warn("注册失败：手机号格式不正确, phone={}", phone);
            return "注册失败：手机号格式不正确";
        }
        
        // 检查手机号是否已注册
        if (userRepository.existsByPhone(phone)) {
            logger.warn("注册失败：手机号已被注册, phone={}", phone);
            return "注册失败：该手机号已被注册";
        }
        
        // 密码校验
        String passwordError = ValidationUtil.validatePassword(password);
        if (passwordError != null) {
            logger.warn("注册失败：密码校验不通过, phone={}, error={}", phone, passwordError);
            return "注册失败：" + passwordError;
        }
        
        // 创建用户
        User user = new User();
        user.setName(name.trim());
        user.setPhone(phone.trim());
        user.setPassword(password);
        user.setRole(UserRole.USER);
        
        userRepository.save(user);
        logger.info("用户注册成功: userId={}, name={}, phone={}", user.getId(), user.getName(), user.getPhone());
        
        return "注册成功！您的用户ID为：" + user.getId();
    }
    
    /**
     * 用户登录
     * @param phone 手机号
     * @param password 密码
     * @return 登录用户，失败返回null
     */
    public User login(String phone, String password) {
        logger.debug("开始用户登录流程: phone={}", phone);
        
        if (phone == null || password == null) {
            logger.warn("登录失败：手机号或密码为空");
            return null;
        }
        
        User user = userRepository.findByPhone(phone.trim());
        if (user == null) {
            logger.warn("登录失败：用户不存在, phone={}", phone);
            return null;
        }
        
        if (!user.getPassword().equals(password)) {
            logger.warn("登录失败：密码错误, phone={}, userId={}", phone, user.getId());
            return null;
        }
        
        logger.info("用户登录成功: userId={}, name={}, phone={}, role={}", 
            user.getId(), user.getName(), user.getPhone(), user.getRole());
        return user;
    }
    
    /**
     * 根据ID查找用户
     */
    public User findById(Long id) {
        logger.debug("查找用户: id={}", id);
        User user = userRepository.findById(id);
        if (user == null) {
            logger.debug("用户不存在: id={}", id);
        }
        return user;
    }
}
