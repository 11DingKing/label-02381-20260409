package com.welfare.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 校验工具类测试
 */
@DisplayName("校验工具类测试")
class ValidationUtilTest {
    
    @Nested
    @DisplayName("手机号校验测试")
    class PhoneValidationTest {
        
        @ParameterizedTest
        @ValueSource(strings = {"13800138000", "15912345678", "18600001111", "17700009999", "19988887777"})
        @DisplayName("有效手机号 - 应该返回true")
        void isValidPhone_validPhones_shouldReturnTrue(String phone) {
            assertThat(ValidationUtil.isValidPhone(phone)).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"12345678901", "23800138000", "1380013800", "138001380001", "1380013800a"})
        @DisplayName("无效手机号 - 应该返回false")
        void isValidPhone_invalidPhones_shouldReturnFalse(String phone) {
            assertThat(ValidationUtil.isValidPhone(phone)).isFalse();
        }
        
        @Test
        @DisplayName("手机号为null - 应该返回false")
        void isValidPhone_null_shouldReturnFalse() {
            assertThat(ValidationUtil.isValidPhone(null)).isFalse();
        }
        
        @Test
        @DisplayName("手机号为空字符串 - 应该返回false")
        void isValidPhone_empty_shouldReturnFalse() {
            assertThat(ValidationUtil.isValidPhone("")).isFalse();
        }
    }
    
    @Nested
    @DisplayName("密码校验测试")
    class PasswordValidationTest {
        
        @Test
        @DisplayName("有效密码 - 应该返回null")
        void validatePassword_valid_shouldReturnNull() {
            assertThat(ValidationUtil.validatePassword("Test@123456")).isNull();
            assertThat(ValidationUtil.validatePassword("Abc!1234")).isNull();
            assertThat(ValidationUtil.validatePassword("P@ssw0rd")).isNull();
        }
        
        @Test
        @DisplayName("密码为null - 应该返回错误信息")
        void validatePassword_null_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword(null)).contains("密码不能为空");
        }
        
        @Test
        @DisplayName("密码为空 - 应该返回错误信息")
        void validatePassword_empty_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("")).contains("密码不能为空");
        }
        
        @Test
        @DisplayName("密码太短 - 应该返回错误信息")
        void validatePassword_tooShort_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("Ab@1234")).contains("密码长度至少8位");
        }
        
        @Test
        @DisplayName("密码缺少大写字母 - 应该返回错误信息")
        void validatePassword_noUppercase_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("test@123456")).contains("密码必须包含大写字母");
        }
        
        @Test
        @DisplayName("密码缺少小写字母 - 应该返回错误信息")
        void validatePassword_noLowercase_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("TEST@123456")).contains("密码必须包含小写字母");
        }
        
        @Test
        @DisplayName("密码缺少数字 - 应该返回错误信息")
        void validatePassword_noDigit_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("Test@abcdef")).contains("密码必须包含数字");
        }
        
        @Test
        @DisplayName("密码缺少特殊符号 - 应该返回错误信息")
        void validatePassword_noSpecialChar_shouldReturnError() {
            assertThat(ValidationUtil.validatePassword("Test123456")).contains("密码必须包含特殊符号");
        }
    }
    
    @Nested
    @DisplayName("正整数校验测试")
    class PositiveIntegerTest {
        
        @ParameterizedTest
        @ValueSource(strings = {"1", "10", "100", "999999"})
        @DisplayName("正整数 - 应该返回true")
        void isPositiveInteger_positive_shouldReturnTrue(String str) {
            assertThat(ValidationUtil.isPositiveInteger(str)).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"0", "-1", "-100"})
        @DisplayName("非正整数 - 应该返回false")
        void isPositiveInteger_nonPositive_shouldReturnFalse(String str) {
            assertThat(ValidationUtil.isPositiveInteger(str)).isFalse();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"abc", "1.5", "1a", ""})
        @DisplayName("非数字 - 应该返回false")
        void isPositiveInteger_nonNumber_shouldReturnFalse(String str) {
            assertThat(ValidationUtil.isPositiveInteger(str)).isFalse();
        }
        
        @Test
        @DisplayName("null - 应该返回false")
        void isPositiveInteger_null_shouldReturnFalse() {
            assertThat(ValidationUtil.isPositiveInteger(null)).isFalse();
        }
    }
    
    @Nested
    @DisplayName("非负整数校验测试")
    class NonNegativeIntegerTest {
        
        @ParameterizedTest
        @ValueSource(strings = {"0", "1", "10", "100"})
        @DisplayName("非负整数 - 应该返回true")
        void isNonNegativeInteger_nonNegative_shouldReturnTrue(String str) {
            assertThat(ValidationUtil.isNonNegativeInteger(str)).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"-1", "-100"})
        @DisplayName("负整数 - 应该返回false")
        void isNonNegativeInteger_negative_shouldReturnFalse(String str) {
            assertThat(ValidationUtil.isNonNegativeInteger(str)).isFalse();
        }
        
        @Test
        @DisplayName("null - 应该返回false")
        void isNonNegativeInteger_null_shouldReturnFalse() {
            assertThat(ValidationUtil.isNonNegativeInteger(null)).isFalse();
        }
    }
    
    @Nested
    @DisplayName("正数校验测试")
    class PositiveDecimalTest {
        
        @ParameterizedTest
        @ValueSource(strings = {"0.01", "1", "1.5", "99.99", "100.00"})
        @DisplayName("正数 - 应该返回true")
        void isPositiveDecimal_positive_shouldReturnTrue(String str) {
            assertThat(ValidationUtil.isPositiveDecimal(str)).isTrue();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"0", "-0.01", "-1", "-99.99"})
        @DisplayName("非正数 - 应该返回false")
        void isPositiveDecimal_nonPositive_shouldReturnFalse(String str) {
            assertThat(ValidationUtil.isPositiveDecimal(str)).isFalse();
        }
        
        @ParameterizedTest
        @ValueSource(strings = {"abc", "1.2.3", ""})
        @DisplayName("非数字 - 应该返回false")
        void isPositiveDecimal_nonNumber_shouldReturnFalse(String str) {
            assertThat(ValidationUtil.isPositiveDecimal(str)).isFalse();
        }
        
        @Test
        @DisplayName("null - 应该返回false")
        void isPositiveDecimal_null_shouldReturnFalse() {
            assertThat(ValidationUtil.isPositiveDecimal(null)).isFalse();
        }
    }
}
