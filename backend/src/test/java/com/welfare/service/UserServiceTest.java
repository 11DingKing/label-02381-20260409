package com.welfare.service;

import com.welfare.BaseTest;
import com.welfare.entity.User;
import com.welfare.entity.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户服务测试类
 */
@DisplayName("用户服务测试")
class UserServiceTest extends BaseTest {
    
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        userService = new UserService();
    }
    
    @Nested
    @DisplayName("用户注册测试")
    class RegisterTest {
        
        @Test
        @DisplayName("正常注册 - 应该成功")
        void register_withValidData_shouldSucceed() {
            String result = userService.register("张三", "13800138001", "Test@123456");
            
            assertThat(result).contains("注册成功");
            assertThat(result).contains("用户ID为");
        }
        
        @Test
        @DisplayName("姓名为空 - 应该失败")
        void register_withEmptyName_shouldFail() {
            String result = userService.register("", "13800138001", "Test@123456");
            
            assertThat(result).contains("姓名不能为空");
        }
        
        @Test
        @DisplayName("姓名为null - 应该失败")
        void register_withNullName_shouldFail() {
            String result = userService.register(null, "13800138001", "Test@123456");
            
            assertThat(result).contains("姓名不能为空");
        }
        
        @Test
        @DisplayName("手机号为空 - 应该失败")
        void register_withEmptyPhone_shouldFail() {
            String result = userService.register("张三", "", "Test@123456");
            
            assertThat(result).contains("手机号不能为空");
        }
        
        @Test
        @DisplayName("手机号格式错误 - 应该失败")
        void register_withInvalidPhone_shouldFail() {
            String result = userService.register("张三", "12345", "Test@123456");
            
            assertThat(result).contains("手机号格式不正确");
        }
        
        @Test
        @DisplayName("手机号已注册 - 应该失败")
        void register_withDuplicatePhone_shouldFail() {
            userService.register("张三", "13800138001", "Test@123456");
            String result = userService.register("李四", "13800138001", "Test@654321");
            
            assertThat(result).contains("该手机号已被注册");
        }
        
        @Test
        @DisplayName("密码太短 - 应该失败")
        void register_withShortPassword_shouldFail() {
            String result = userService.register("张三", "13800138001", "Test@1");
            
            assertThat(result).contains("密码长度至少8位");
        }
        
        @Test
        @DisplayName("密码缺少大写字母 - 应该失败")
        void register_withoutUppercase_shouldFail() {
            String result = userService.register("张三", "13800138001", "test@123456");
            
            assertThat(result).contains("密码必须包含大写字母");
        }
        
        @Test
        @DisplayName("密码缺少小写字母 - 应该失败")
        void register_withoutLowercase_shouldFail() {
            String result = userService.register("张三", "13800138001", "TEST@123456");
            
            assertThat(result).contains("密码必须包含小写字母");
        }
        
        @Test
        @DisplayName("密码缺少数字 - 应该失败")
        void register_withoutDigit_shouldFail() {
            String result = userService.register("张三", "13800138001", "Test@abcdef");
            
            assertThat(result).contains("密码必须包含数字");
        }
        
        @Test
        @DisplayName("密码缺少特殊符号 - 应该失败")
        void register_withoutSpecialChar_shouldFail() {
            String result = userService.register("张三", "13800138001", "Test123456");
            
            assertThat(result).contains("密码必须包含特殊符号");
        }
    }
    
    @Nested
    @DisplayName("用户登录测试")
    class LoginTest {
        
        @BeforeEach
        void registerUser() {
            userService.register("张三", "13800138001", "Test@123456");
        }
        
        @Test
        @DisplayName("正常登录 - 应该成功")
        void login_withValidCredentials_shouldSucceed() {
            User user = userService.login("13800138001", "Test@123456");
            
            assertThat(user).isNotNull();
            assertThat(user.getName()).isEqualTo("张三");
            assertThat(user.getPhone()).isEqualTo("13800138001");
            assertThat(user.getRole()).isEqualTo(UserRole.USER);
        }
        
        @Test
        @DisplayName("手机号不存在 - 应该失败")
        void login_withNonExistentPhone_shouldFail() {
            User user = userService.login("13900139001", "Test@123456");
            
            assertThat(user).isNull();
        }
        
        @Test
        @DisplayName("密码错误 - 应该失败")
        void login_withWrongPassword_shouldFail() {
            User user = userService.login("13800138001", "WrongPassword@1");
            
            assertThat(user).isNull();
        }
        
        @Test
        @DisplayName("手机号为null - 应该失败")
        void login_withNullPhone_shouldFail() {
            User user = userService.login(null, "Test@123456");
            
            assertThat(user).isNull();
        }
        
        @Test
        @DisplayName("密码为null - 应该失败")
        void login_withNullPassword_shouldFail() {
            User user = userService.login("13800138001", null);
            
            assertThat(user).isNull();
        }
    }
    
    @Nested
    @DisplayName("用户查询测试")
    class FindByIdTest {
        
        @Test
        @DisplayName("根据ID查找用户 - 应该成功")
        void findById_withValidId_shouldReturnUser() {
            userService.register("张三", "13800138001", "Test@123456");
            
            User user = userService.findById(1L);
            
            assertThat(user).isNotNull();
            assertThat(user.getName()).isEqualTo("张三");
        }
        
        @Test
        @DisplayName("根据不存在的ID查找 - 应该返回null")
        void findById_withInvalidId_shouldReturnNull() {
            User user = userService.findById(999L);
            
            assertThat(user).isNull();
        }
    }
}
