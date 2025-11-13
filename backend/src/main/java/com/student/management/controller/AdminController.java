package com.student.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.StudentAddDTO;
import com.student.management.dto.StudentUpdateDTO;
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
 * 管理员控制器
 * 提供学生管理相关接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@Api(tags = "管理员接口")
public class AdminController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 查询学生列表（分页）
     * 
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页数量
     * @param studentNo 学号（可选）
     * @param name 姓名（可选）
     * @param classId 班级ID（可选）
     * @return 学生列表
     */
    @GetMapping("/students")
    @ApiOperation(value = "查询学生列表", notes = "支持按学号、姓名、班级ID查询，支持分页")
    public ResultVO<IPage<Student>> getStudentList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "学号（可选）", example = "2024001") @RequestParam(required = false) String studentNo,
            @ApiParam(value = "姓名（可选）", example = "张三") @RequestParam(required = false) String name,
            @ApiParam(value = "班级ID（可选）", example = "1") @RequestParam(required = false) Integer classId) {
        
        log.info("查询学生列表: pageNum={}, pageSize={}, studentNo={}, name={}, classId={}", 
                pageNum, pageSize, studentNo, name, classId);
        
        Page<Student> page = new Page<>(pageNum, pageSize);
        IPage<Student> result = studentService.getStudentList(page, studentNo, name, classId);
        
        return ResultVO.success(result);
    }
    
    /**
     * 根据ID查询学生详情
     * 
     * @param id 学生ID
     * @return 学生信息
     */
    @GetMapping("/students/{id}")
    @ApiOperation(value = "查询学生详情", notes = "根据学生ID查询学生详细信息")
    public ResultVO<Student> getStudentById(@ApiParam(value = "学生ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("查询学生详情: id={}", id);
        
        Student student = studentService.getStudentById(id);
        
        return ResultVO.success(student);
    }
    
    /**
     * 添加学生
     * 
     * @param studentAddDTO 学生信息DTO
     * @return 学生信息
     */
    @PostMapping("/students")
    @ApiOperation(value = "添加学生", notes = "添加新学生，学号必须唯一")
    public ResultVO<Student> addStudent(@ApiParam(value = "学生信息", required = true) @Validated @RequestBody StudentAddDTO studentAddDTO) {
        log.info("添加学生: studentNo={}, name={}", studentAddDTO.getStudentNo(), studentAddDTO.getName());
        
        Student student = studentService.addStudent(studentAddDTO);
        
        return ResultVO.success(student);
    }
    
    /**
     * 修改学生信息
     * 
     * @param id 学生ID
     * @param studentUpdateDTO 学生信息DTO
     * @return 学生信息
     */
    @PutMapping("/students/{id}")
    @ApiOperation(value = "修改学生信息", notes = "根据学生ID修改学生信息")
    public ResultVO<Student> updateStudent(
            @ApiParam(value = "学生ID", required = true, example = "1") @PathVariable Integer id,
            @ApiParam(value = "学生信息", required = true) @Validated @RequestBody StudentUpdateDTO studentUpdateDTO) {
        
        log.info("修改学生信息: id={}", id);
        
        // 设置ID
        studentUpdateDTO.setId(id);
        
        Student student = studentService.updateStudent(studentUpdateDTO);
        
        return ResultVO.success(student);
    }
    
    /**
     * 删除学生（逻辑删除）
     * 
     * @param id 学生ID
     * @return 操作结果
     */
    @DeleteMapping("/students/{id}")
    @ApiOperation(value = "删除学生", notes = "逻辑删除学生，设置status=0")
    public ResultVO<Object> deleteStudent(@ApiParam(value = "学生ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("删除学生: id={}", id);
        
        studentService.deleteStudent(id);
        
        return ResultVO.success("删除成功");
    }
}

