package com.student.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.management.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员Mapper接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
    
    /**
     * 根据用户名查询管理员
     * MyBatis Plus会自动提供此方法，因为username字段有唯一索引
     * 如果需要自定义，可以在Mapper XML中定义
     */
}

