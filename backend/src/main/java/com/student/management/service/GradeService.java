package com.student.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.GradeAddDTO;
import com.student.management.dto.GradeUpdateDTO;
import com.student.management.entity.Grade;

import java.util.List;

/**
 * 成绩服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface GradeService {
    
    /**
     * 添加成绩
     */
    Grade addGrade(GradeAddDTO gradeAddDTO);
    
    /**
     * 删除成绩
     */
    void deleteGrade(Integer id);
    
    /**
     * 更新成绩
     */
    Grade updateGrade(GradeUpdateDTO gradeUpdateDTO);
    
    /**
     * 根据ID查询成绩
     */
    Grade getGradeById(Integer id);
    
    /**
     * 查询成绩列表（分页）
     */
    IPage<Grade> getGradeList(Page<Grade> page, Integer studentId, Integer courseId);
    
    /**
     * 根据学生ID查询成绩列表
     */
    List<Grade> getGradesByStudentId(Integer studentId);
    
    /**
     * 根据课程ID查询成绩列表
     */
    List<Grade> getGradesByCourseId(Integer courseId);
}

