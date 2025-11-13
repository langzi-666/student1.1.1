package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生实体类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("student")
public class Student {
    
    /**
     * 学生ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 学号
     */
    private String studentNo;
    
    /**
     * 学生姓名
     */
    private String name;
    
    /**
     * 登录密码（加密）
     */
    private String password;
    
    /**
     * 所属班级ID
     */
    private Integer classId;
    
    /**
     * 性别
     */
    private String gender;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 电子邮箱
     */
    private String email;
    
    /**
     * 家庭住址
     */
    private String address;
    
    /**
     * 入学日期
     */
    private LocalDate enrollmentDate;
    
    /**
     * 状态：1-在读，2-休学，3-退学，0-已删除
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

