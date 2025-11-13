package com.student.management.controller;

import com.student.management.entity.Grade;
import com.student.management.service.GradeService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端成绩控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/student/grades")
@Api(tags = "学生成绩接口")
public class StudentGradeController {
    
    @Autowired
    private GradeService gradeService;
    
    @GetMapping("/{studentId}")
    @ApiOperation(value = "查询学生成绩列表", notes = "根据学生ID查询该学生的所有成绩")
    public ResultVO<List<Grade>> getGradesByStudentId(@PathVariable Integer studentId) {
        List<Grade> grades = gradeService.getGradesByStudentId(studentId);
        return ResultVO.success(grades);
    }
}

