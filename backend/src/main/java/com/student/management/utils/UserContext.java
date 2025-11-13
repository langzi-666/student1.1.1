package com.student.management.utils;

import lombok.Data;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前登录用户信息
 * 
 * @author Student Management System
 * @version 1.0
 */
public class UserContext {
    
    /**
     * 用户信息内部类
     */
    @Data
    public static class UserInfo {
        private Integer id;
        private String username;
        private String role;
        
        public UserInfo(Integer id, String username, String role) {
            this.id = id;
            this.username = username;
            this.role = role;
        }
    }
    
    /**
     * 使用ThreadLocal存储当前用户信息
     */
    private static final ThreadLocal<UserInfo> USER_INFO = new ThreadLocal<>();
    
    /**
     * 设置当前用户信息
     * 
     * @param id 用户ID
     * @param username 用户名
     * @param role 角色
     */
    public static void setUserInfo(Integer id, String username, String role) {
        USER_INFO.set(new UserInfo(id, username, role));
    }
    
    /**
     * 设置当前用户信息
     * 
     * @param userInfo 用户信息对象
     */
    public static void setUserInfo(UserInfo userInfo) {
        USER_INFO.set(userInfo);
    }
    
    /**
     * 获取当前用户信息
     * 
     * @return 用户信息对象
     */
    public static UserInfo getUserInfo() {
        return USER_INFO.get();
    }
    
    /**
     * 获取当前用户ID
     * 
     * @return 用户ID
     */
    public static Integer getUserId() {
        UserInfo userInfo = USER_INFO.get();
        return userInfo != null ? userInfo.getId() : null;
    }
    
    /**
     * 获取当前用户名
     * 
     * @return 用户名
     */
    public static String getUsername() {
        UserInfo userInfo = USER_INFO.get();
        return userInfo != null ? userInfo.getUsername() : null;
    }
    
    /**
     * 获取当前用户角色
     * 
     * @return 角色（admin或student）
     */
    public static String getRole() {
        UserInfo userInfo = USER_INFO.get();
        return userInfo != null ? userInfo.getRole() : null;
    }
    
    /**
     * 清除当前用户信息
     * 重要：在请求结束后必须调用，避免内存泄漏
     */
    public static void clear() {
        USER_INFO.remove();
    }
    
    /**
     * 判断当前用户是否为管理员
     * 
     * @return true-是管理员，false-不是管理员
     */
    public static boolean isAdmin() {
        return "admin".equals(getRole());
    }
    
    /**
     * 判断当前用户是否为学生
     * 
     * @return true-是学生，false-不是学生
     */
    public static boolean isStudent() {
        return "student".equals(getRole());
    }
}

