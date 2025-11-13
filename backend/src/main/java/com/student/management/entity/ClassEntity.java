package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级实体类
 * 注意：Class是Java关键字，使用@TableName指定表名
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("`class`")
public class ClassEntity {
    
    /**
     * 班级ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 班级编号
     */
    private String classNo;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 年级
     */
    private String grade;
    
    /**
     * 专业名称
     */
    private String major;
    
    /**
     * 班主任
     */
    private String teacher;
    
    /**
     * 学生人数
     */
    private Integer studentCount;
    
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

