package com.student.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 学生登录DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
public class StudentLoginDTO {
    
    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    private String studentNo;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}

