package com.student.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.ClassAddDTO;
import com.student.management.dto.ClassUpdateDTO;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;
import com.student.management.service.ClassService;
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
 * 班级管理控制器
 * 提供班级管理相关接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin/classes")
@Api(tags = "班级管理接口")
public class ClassController {
    
    @Autowired
    private ClassService classService;
    
    /**
     * 查询班级列表（分页）
     * 
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页数量
     * @param classNo 班级编号（可选）
     * @param className 班级名称（可选）
     * @param grade 年级（可选）
     * @return 班级列表
     */
    @GetMapping
    @ApiOperation(value = "查询班级列表", notes = "支持按班级编号、班级名称、年级查询，支持分页")
    public ResultVO<IPage<ClassEntity>> getClassList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "班级编号（可选）", example = "CS2024-01") @RequestParam(required = false) String classNo,
            @ApiParam(value = "班级名称（可选）", example = "计算机科学与技术2024级1班") @RequestParam(required = false) String className,
            @ApiParam(value = "年级（可选）", example = "2024级") @RequestParam(required = false) String grade) {
        
        log.info("查询班级列表: pageNum={}, pageSize={}, classNo={}, className={}, grade={}", 
                pageNum, pageSize, classNo, className, grade);
        
        Page<ClassEntity> page = new Page<>(pageNum, pageSize);
        IPage<ClassEntity> result = classService.getClassList(page, classNo, className, grade);
        
        return ResultVO.success(result);
    }
    
    /**
     * 根据ID查询班级详情
     * 
     * @param id 班级ID
     * @return 班级信息
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "查询班级详情", notes = "根据班级ID查询班级详细信息")
    public ResultVO<ClassEntity> getClassById(@ApiParam(value = "班级ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("查询班级详情: id={}", id);
        
        ClassEntity classEntity = classService.getClassById(id);
        
        return ResultVO.success(classEntity);
    }
    
    /**
     * 添加班级
     * 
     * @param classAddDTO 班级信息DTO
     * @return 班级信息
     */
    @PostMapping
    @ApiOperation(value = "添加班级", notes = "添加新班级，班级编号必须唯一")
    public ResultVO<ClassEntity> addClass(@ApiParam(value = "班级信息", required = true) @Validated @RequestBody ClassAddDTO classAddDTO) {
        log.info("添加班级: classNo={}, className={}", classAddDTO.getClassNo(), classAddDTO.getClassName());
        
        ClassEntity classEntity = classService.addClass(classAddDTO);
        
        return ResultVO.success(classEntity);
    }
    
    /**
     * 修改班级信息
     * 
     * @param id 班级ID
     * @param classUpdateDTO 班级信息DTO
     * @return 班级信息
     */
    @PutMapping("/{id}")
    @ApiOperation(value = "修改班级信息", notes = "根据班级ID修改班级信息")
    public ResultVO<ClassEntity> updateClass(
            @ApiParam(value = "班级ID", required = true, example = "1") @PathVariable Integer id,
            @ApiParam(value = "班级信息", required = true) @Validated @RequestBody ClassUpdateDTO classUpdateDTO) {
        
        log.info("修改班级信息: id={}", id);
        
        // 设置ID
        classUpdateDTO.setId(id);
        
        ClassEntity classEntity = classService.updateClass(classUpdateDTO);
        
        return ResultVO.success(classEntity);
    }
    
    /**
     * 删除班级（逻辑删除）
     * 
     * @param id 班级ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除班级", notes = "逻辑删除班级，如果班级下有学生则无法删除")
    public ResultVO<Object> deleteClass(@ApiParam(value = "班级ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("删除班级: id={}", id);
        
        classService.deleteClass(id);
        
        return ResultVO.success("删除成功");
    }
    
    /**
     * 查询班级学生列表
     * 
     * @param id 班级ID
     * @return 学生列表
     */
    @GetMapping("/{id}/students")
    @ApiOperation(value = "查询班级学生列表", notes = "根据班级ID查询该班级下的所有学生")
    public ResultVO<List<Student>> getStudentsByClassId(@ApiParam(value = "班级ID", required = true, example = "1") @PathVariable Integer id) {
        log.info("查询班级学生列表: classId={}", id);
        
        List<Student> students = classService.getStudentsByClassId(id);
        
        return ResultVO.success(students);
    }
}

