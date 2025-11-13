package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("course")
public class Course {
    
    /**
     * 课程ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 课程编号
     */
    private String courseNo;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 授课教师
     */
    private String teacher;
    
    /**
     * 学分
     */
    private BigDecimal credit;
    
    /**
     * 学时
     */
    private Integer classHours;
    
    /**
     * 学期
     */
    private String semester;
    
    /**
     * 课程描述
     */
    private String description;
    
    /**
     * 状态：1-正常，0-已删除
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

