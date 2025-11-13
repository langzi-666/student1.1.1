package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.CourseAddDTO;
import com.student.management.dto.CourseUpdateDTO;
import com.student.management.entity.Course;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.CourseMapper;
import com.student.management.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class CourseServiceImpl implements CourseService {
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course addCourse(CourseAddDTO courseAddDTO) {
        // 验证课程编号唯一性
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("course_no", courseAddDTO.getCourseNo());
        Course existCourse = courseMapper.selectOne(queryWrapper);
        if (existCourse != null) {
            throw new BusinessException("课程编号已存在");
        }
        
        Course course = new Course();
        BeanUtils.copyProperties(courseAddDTO, course);
        
        if (course.getStatus() == null) {
            course.setStatus(1);
        }
        
        LocalDateTime now = LocalDateTime.now();
        course.setCreateTime(now);
        course.setUpdateTime(now);
        
        courseMapper.insert(course);
        log.info("添加课程成功: courseNo={}, courseName={}", course.getCourseNo(), course.getCourseName());
        return course;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCourse(Integer id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        
        course.setStatus(0);
        course.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(course);
        
        log.info("删除课程成功: id={}, courseNo={}", id, course.getCourseNo());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course updateCourse(CourseUpdateDTO courseUpdateDTO) {
        Course course = courseMapper.selectById(courseUpdateDTO.getId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        
        if (courseUpdateDTO.getCourseName() != null) {
            course.setCourseName(courseUpdateDTO.getCourseName());
        }
        if (courseUpdateDTO.getTeacher() != null) {
            course.setTeacher(courseUpdateDTO.getTeacher());
        }
        if (courseUpdateDTO.getCredit() != null) {
            course.setCredit(courseUpdateDTO.getCredit());
        }
        if (courseUpdateDTO.getClassHours() != null) {
            course.setClassHours(courseUpdateDTO.getClassHours());
        }
        if (courseUpdateDTO.getSemester() != null) {
            course.setSemester(courseUpdateDTO.getSemester());
        }
        if (courseUpdateDTO.getDescription() != null) {
            course.setDescription(courseUpdateDTO.getDescription());
        }
        if (courseUpdateDTO.getStatus() != null) {
            course.setStatus(courseUpdateDTO.getStatus());
        }
        
        course.setUpdateTime(LocalDateTime.now());
        courseMapper.updateById(course);
        
        log.info("更新课程成功: id={}, courseNo={}", course.getId(), course.getCourseNo());
        return course;
    }
    
    @Override
    public Course getCourseById(Integer id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        return course;
    }
    
    @Override
    public IPage<Course> getCourseList(Page<Course> page, String courseNo, String courseName, String semester) {
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        
        queryWrapper.ne("status", 0);
        
        if (courseNo != null && !courseNo.trim().isEmpty()) {
            queryWrapper.like("course_no", courseNo.trim());
        }
        if (courseName != null && !courseName.trim().isEmpty()) {
            queryWrapper.like("course_name", courseName.trim());
        }
        if (semester != null && !semester.trim().isEmpty()) {
            queryWrapper.eq("semester", semester.trim());
        }
        
        queryWrapper.orderByDesc("create_time");
        
        return courseMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public List<Course> getAllCourses() {
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("create_time");
        return courseMapper.selectList(queryWrapper);
    }
    
    @Override
    public Course getCourseByCourseNo(String courseNo) {
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("course_no", courseNo);
        return courseMapper.selectOne(queryWrapper);
    }
}

