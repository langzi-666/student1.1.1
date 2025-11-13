package com.student.management.utils;

import org.springframework.stereotype.Component;

/**
 * 密码工具类
 * 使用纯文本密码，不做加密处理
 * 
 * @author Student Management System
 * @version 1.0
 */
@Component
public class PasswordUtil {
    
    /**
     * 处理密码（纯文本，直接返回）
     * 
     * @param rawPassword 原始密码
     * @return 原始密码（不做加密）
     */
    public String encode(String rawPassword) {
        return rawPassword;
    }
    
    /**
     * 验证密码（纯文本字符串比较）
     * 
     * @param rawPassword 原始密码
     * @param storedPassword 存储的密码
     * @return true-密码匹配，false-密码不匹配
     */
    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        return rawPassword.equals(storedPassword);
    }
}

