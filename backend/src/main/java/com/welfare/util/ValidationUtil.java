package com.welfare.util;

import java.util.regex.Pattern;

/**
 * 校验工具类
 */
public class ValidationUtil {
    
    // 手机号正则：11位数字，以1开头
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    // 密码正则：至少8位，必须包含大写字母、小写字母、数字、特殊符号
    private static final Pattern PASSWORD_UPPERCASE = Pattern.compile(".*[A-Z].*");
    private static final Pattern PASSWORD_LOWERCASE = Pattern.compile(".*[a-z].*");
    private static final Pattern PASSWORD_DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern PASSWORD_SPECIAL = Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    
    /**
     * 校验手机号格式
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }
    
    /**
     * 校验密码
     * @return 错误信息，null表示校验通过
     */
    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "密码不能为空";
        }
        if (password.length() < 8) {
            return "密码长度至少8位";
        }
        if (!PASSWORD_UPPERCASE.matcher(password).matches()) {
            return "密码必须包含大写字母";
        }
        if (!PASSWORD_LOWERCASE.matcher(password).matches()) {
            return "密码必须包含小写字母";
        }
        if (!PASSWORD_DIGIT.matcher(password).matches()) {
            return "密码必须包含数字";
        }
        if (!PASSWORD_SPECIAL.matcher(password).matches()) {
            return "密码必须包含特殊符号（如!@#$%^&*等）";
        }
        return null;
    }
    
    /**
     * 校验是否为正整数
     */
    public static boolean isPositiveInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(str);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 校验是否为非负整数
     */
    public static boolean isNonNegativeInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            int value = Integer.parseInt(str);
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 校验是否为正数（BigDecimal）
     */
    public static boolean isPositiveDecimal(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(str);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
