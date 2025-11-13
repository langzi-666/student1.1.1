package com.student.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.management.entity.Course;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程Mapper接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}

