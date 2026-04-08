package com.welfare;

import com.welfare.controller.MenuController;
import com.welfare.repository.UserRepository;
import com.welfare.entity.User;
import com.welfare.entity.enums.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 企业内部福利购物系统 - 主入口
 */
public class Application {
    
    private static final Logger logger = LoggerFactory.getLogger(Application.class);
    
    public static void main(String[] args) {
        logger.info("========== 企业内部福利购物系统启动 ==========");
        
        // 初始化默认管理员账号
        initDefaultAdmin();
        
        // 启动菜单控制器
        MenuController menuController = new MenuController();
        menuController.start();
        
        logger.info("========== 企业内部福利购物系统关闭 ==========");
    }
    
    /**
     * 初始化默认管理员账号
     */
    private static void initDefaultAdmin() {
        UserRepository userRepository = UserRepository.getInstance();
        
        // 检查是否已存在管理员
        if (userRepository.findByPhone("13800000000") == null) {
            User admin = new User();
            admin.setName("系统管理员");
            admin.setPhone("13800000000");
            admin.setPassword("Admin@123");
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
            logger.info("默认管理员账号已创建: 手机号=13800000000, 密码=Admin@123");
        }
    }
}
