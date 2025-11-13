package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 成绩实体类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("grade")
public class Grade {
    
    /**
     * 成绩ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 学生ID
     */
    private Integer studentId;
    
    /**
     * 课程ID
     */
    private Integer courseId;
    
    /**
     * 成绩（0-100）
     */
    private BigDecimal score;
    
    /**
     * 考试类型（平时、期中、期末等）
     */
    private String examType;
    
    /**
     * 考试日期
     */
    private LocalDate examDate;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

