package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知公告实体类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("notice")
public class Notice {
    
    /**
     * 通知ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 通知标题
     */
    private String title;
    
    /**
     * 通知内容
     */
    private String content;
    
    /**
     * 通知类型（普通、重要、紧急）
     */
    private String type;
    
    /**
     * 发布人
     */
    private String publisher;
    
    /**
     * 目标类型（全部、学生、管理员）
     */
    private String targetType;
    
    /**
     * 状态：1-发布，0-草稿，2-已删除
     */
    private Integer status;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

