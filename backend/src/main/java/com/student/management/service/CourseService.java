package com.student.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.CourseAddDTO;
import com.student.management.dto.CourseUpdateDTO;
import com.student.management.entity.Course;

import java.util.List;

/**
 * 课程服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface CourseService {
    
    /**
     * 添加课程
     */
    Course addCourse(CourseAddDTO courseAddDTO);
    
    /**
     * 删除课程（逻辑删除）
     */
    void deleteCourse(Integer id);
    
    /**
     * 更新课程信息
     */
    Course updateCourse(CourseUpdateDTO courseUpdateDTO);
    
    /**
     * 根据ID查询课程
     */
    Course getCourseById(Integer id);
    
    /**
     * 查询课程列表（分页）
     */
    IPage<Course> getCourseList(Page<Course> page, String courseNo, String courseName, String semester);
    
    /**
     * 查询所有课程列表（不分页）
     */
    List<Course> getAllCourses();
    
    /**
     * 根据课程编号查询课程
     */
    Course getCourseByCourseNo(String courseNo);
}

