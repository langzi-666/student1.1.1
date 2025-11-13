package com.student.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.management.entity.ClassEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班级Mapper接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Mapper
public interface ClassMapper extends BaseMapper<ClassEntity> {
    
    /**
     * MyBatis Plus的BaseMapper提供了以下基础方法：
     * - insert: 插入一条记录
     * - deleteById: 根据ID删除
     * - updateById: 根据ID更新
     * - selectById: 根据ID查询
     * - selectList: 查询列表
     * - selectPage: 分页查询
     * 等等...
     * 
     * 如果需要自定义SQL，可以在resources/mapper/ClassMapper.xml中定义
     */
}

