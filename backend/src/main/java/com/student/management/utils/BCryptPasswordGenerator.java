package com.student.management.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCrypt密码生成工具
 * 用于生成BCrypt加密的密码，更新数据库初始化脚本
 */
public class BCryptPasswordGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成管理员密码：admin123
        String adminPassword = encoder.encode("admin123");
        System.out.println("管理员密码（admin123）的BCrypt哈希值：");
        System.out.println(adminPassword);
        System.out.println();
        
        // 生成学生密码：123456
        String studentPassword = encoder.encode("123456");
        System.out.println("学生密码（123456）的BCrypt哈希值：");
        System.out.println(studentPassword);
        System.out.println();
        
        // 验证密码
        System.out.println("验证密码：");
        System.out.println("admin123 匹配: " + encoder.matches("admin123", adminPassword));
        System.out.println("123456 匹配: " + encoder.matches("123456", studentPassword));
    }
}
