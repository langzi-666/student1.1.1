package com.student.management.vo;

import lombok.Data;

/**
 * 登录响应VO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
public class LoginVO {
    
    /**
     * JWT Token
     */
    private String token;
    
    /**
     * 用户名/学号
     */
    private String username;
    
    /**
     * 角色（admin或student）
     */
    private String role;
    
    /**
     * 用户ID
     */
    private Integer id;
}

