package com.student.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员实体类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@TableName("admin")
public class Admin {
    
    /**
     * 管理员ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 管理员用户名
     */
    private String username;
    
    /**
     * 登录密码（加密）
     */
    private String password;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

