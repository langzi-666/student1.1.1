package com.student.management.controller;

import com.student.management.entity.Course;
import com.student.management.service.CourseService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端课程控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/student/courses")
@Api(tags = "学生课程接口")
public class StudentCourseController {
    
    @Autowired
    private CourseService courseService;
    
    @GetMapping
    @ApiOperation(value = "查询所有课程列表", notes = "学生查看所有课程")
    public ResultVO<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        return ResultVO.success(courses);
    }
    
    @GetMapping("/{id}")
    @ApiOperation(value = "查询课程详情")
    public ResultVO<Course> getCourseById(@PathVariable Integer id) {
        Course course = courseService.getCourseById(id);
        return ResultVO.success(course);
    }
}

