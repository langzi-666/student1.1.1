package com.student.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.CourseAddDTO;
import com.student.management.dto.CourseUpdateDTO;
import com.student.management.entity.Course;
import com.student.management.service.CourseService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程管理控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin/courses")
@Api(tags = "课程管理接口")
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    @GetMapping
    @ApiOperation(value = "查询课程列表", notes = "支持按课程编号、课程名称、学期查询，支持分页")
    public ResultVO<IPage<Course>> getCourseList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "课程编号（可选）") @RequestParam(required = false) String courseNo,
            @ApiParam(value = "课程名称（可选）") @RequestParam(required = false) String courseName,
            @ApiParam(value = "学期（可选）") @RequestParam(required = false) String semester) {
        
        Page<Course> page = new Page<>(pageNum, pageSize);
        IPage<Course> result = courseService.getCourseList(page, courseNo, courseName, semester);
        return ResultVO.success(result);
    }
    
    @GetMapping("/all")
    @ApiOperation(value = "查询所有课程列表", notes = "不分页，用于下拉选择")
    public ResultVO<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        return ResultVO.success(courses);
    }
    
    @GetMapping("/{id}")
    @ApiOperation(value = "查询课程详情")
    public ResultVO<Course> getCourseById(@ApiParam(value = "课程ID", required = true) @PathVariable Integer id) {
        Course course = courseService.getCourseById(id);
        return ResultVO.success(course);
    }
    
    @PostMapping
    @ApiOperation(value = "添加课程")
    public ResultVO<Course> addCourse(@ApiParam(value = "课程信息", required = true) @Validated @RequestBody CourseAddDTO courseAddDTO) {
        Course course = courseService.addCourse(courseAddDTO);
        return ResultVO.success(course);
    }
    
    @PutMapping("/{id}")
    @ApiOperation(value = "修改课程信息")
    public ResultVO<Course> updateCourse(
            @ApiParam(value = "课程ID", required = true) @PathVariable Integer id,
            @ApiParam(value = "课程信息", required = true) @Validated @RequestBody CourseUpdateDTO courseUpdateDTO) {
        courseUpdateDTO.setId(id);
        Course course = courseService.updateCourse(courseUpdateDTO);
        return ResultVO.success(course);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除课程")
    public ResultVO<Object> deleteCourse(@ApiParam(value = "课程ID", required = true) @PathVariable Integer id) {
        courseService.deleteCourse(id);
        return ResultVO.success("删除成功");
    }
}

