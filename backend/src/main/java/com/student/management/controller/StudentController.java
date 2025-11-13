package com.student.management.controller;

import com.student.management.dto.StudentChangePasswordDTO;
import com.student.management.entity.Student;
import com.student.management.service.StudentService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 学生控制器
 * 提供学生端相关接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/student")
@Api(tags = "学生接口")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 查看个人信息
     * 
     * @param id 学生ID（从token中获取，这里暂时使用路径参数）
     * @return 学生信息
     */
    @GetMapping("/profile/{id}")
    @ApiOperation(value = "查看个人信息", notes = "学生查看自己的个人信息")
    public ResultVO<Student> getStudentProfile(@ApiParam(value = "学生ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("查看个人信息: id={}", id);
        
        Student student = studentService.getStudentById(id);
        
        // 不返回密码字段
        student.setPassword(null);
        
        return ResultVO.success(student);
    }
    
    /**
     * 修改密码
     * 
     * @param id 学生ID（从token中获取，这里暂时使用路径参数）
     * @param changePasswordDTO 密码修改DTO
     * @return 操作结果
     */
    @PutMapping("/password/{id}")
    @ApiOperation(value = "修改密码", notes = "学生修改自己的登录密码")
    public ResultVO<Object> changePassword(
            @ApiParam(value = "学生ID", required = true, example = "1") @PathVariable Integer id,
            @ApiParam(value = "密码修改信息", required = true) @Validated @RequestBody StudentChangePasswordDTO changePasswordDTO) {
        
        log.info("修改密码: id={}", id);
        
        studentService.changePassword(id, changePasswordDTO);
        
        return ResultVO.success("密码修改成功");
    }
}

