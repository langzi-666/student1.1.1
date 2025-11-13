package com.student.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.GradeAddDTO;
import com.student.management.dto.GradeUpdateDTO;
import com.student.management.entity.Grade;
import com.student.management.service.GradeService;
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
 * 成绩管理控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin/grades")
@Api(tags = "成绩管理接口")
public class GradeController {
    
    @Autowired
    private GradeService gradeService;
    
    @GetMapping
    @ApiOperation(value = "查询成绩列表", notes = "支持按学生ID、课程ID查询，支持分页")
    public ResultVO<IPage<Grade>> getGradeList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "学生ID（可选）") @RequestParam(required = false) Integer studentId,
            @ApiParam(value = "课程ID（可选）") @RequestParam(required = false) Integer courseId) {
        
        Page<Grade> page = new Page<>(pageNum, pageSize);
        IPage<Grade> result = gradeService.getGradeList(page, studentId, courseId);
        return ResultVO.success(result);
    }
    
    @GetMapping("/{id}")
    @ApiOperation(value = "查询成绩详情")
    public ResultVO<Grade> getGradeById(@ApiParam(value = "成绩ID", required = true) @PathVariable Integer id) {
        Grade grade = gradeService.getGradeById(id);
        return ResultVO.success(grade);
    }
    
    @PostMapping
    @ApiOperation(value = "添加成绩")
    public ResultVO<Grade> addGrade(@ApiParam(value = "成绩信息", required = true) @Validated @RequestBody GradeAddDTO gradeAddDTO) {
        Grade grade = gradeService.addGrade(gradeAddDTO);
        return ResultVO.success(grade);
    }
    
    @PutMapping("/{id}")
    @ApiOperation(value = "修改成绩")
    public ResultVO<Grade> updateGrade(
            @ApiParam(value = "成绩ID", required = true) @PathVariable Integer id,
            @ApiParam(value = "成绩信息", required = true) @Validated @RequestBody GradeUpdateDTO gradeUpdateDTO) {
        gradeUpdateDTO.setId(id);
        Grade grade = gradeService.updateGrade(gradeUpdateDTO);
        return ResultVO.success(grade);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除成绩")
    public ResultVO<Object> deleteGrade(@ApiParam(value = "成绩ID", required = true) @PathVariable Integer id) {
        gradeService.deleteGrade(id);
        return ResultVO.success("删除成功");
    }
}

