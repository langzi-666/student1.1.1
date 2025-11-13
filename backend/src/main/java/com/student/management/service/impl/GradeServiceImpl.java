package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.GradeAddDTO;
import com.student.management.dto.GradeUpdateDTO;
import com.student.management.entity.Grade;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.GradeMapper;
import com.student.management.service.GradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 成绩服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class GradeServiceImpl implements GradeService {
    
    @Autowired
    private GradeMapper gradeMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Grade addGrade(GradeAddDTO gradeAddDTO) {
        // 检查是否已存在相同学生、课程、考试类型的成绩
        QueryWrapper<Grade> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", gradeAddDTO.getStudentId());
        queryWrapper.eq("course_id", gradeAddDTO.getCourseId());
        if (gradeAddDTO.getExamType() != null) {
            queryWrapper.eq("exam_type", gradeAddDTO.getExamType());
        }
        Grade existGrade = gradeMapper.selectOne(queryWrapper);
        if (existGrade != null) {
            throw new BusinessException("该学生该课程该考试类型的成绩已存在");
        }
        
        Grade grade = new Grade();
        BeanUtils.copyProperties(gradeAddDTO, grade);
        
        if (grade.getExamType() == null || grade.getExamType().trim().isEmpty()) {
            grade.setExamType("期末");
        }
        
        LocalDateTime now = LocalDateTime.now();
        grade.setCreateTime(now);
        grade.setUpdateTime(now);
        
        gradeMapper.insert(grade);
        log.info("添加成绩成功: studentId={}, courseId={}, score={}", 
                grade.getStudentId(), grade.getCourseId(), grade.getScore());
        return grade;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGrade(Integer id) {
        Grade grade = gradeMapper.selectById(id);
        if (grade == null) {
            throw new BusinessException("成绩不存在");
        }
        
        gradeMapper.deleteById(id);
        log.info("删除成绩成功: id={}", id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Grade updateGrade(GradeUpdateDTO gradeUpdateDTO) {
        Grade grade = gradeMapper.selectById(gradeUpdateDTO.getId());
        if (grade == null) {
            throw new BusinessException("成绩不存在");
        }
        
        if (gradeUpdateDTO.getScore() != null) {
            grade.setScore(gradeUpdateDTO.getScore());
        }
        if (gradeUpdateDTO.getExamType() != null) {
            grade.setExamType(gradeUpdateDTO.getExamType());
        }
        if (gradeUpdateDTO.getExamDate() != null) {
            grade.setExamDate(gradeUpdateDTO.getExamDate());
        }
        if (gradeUpdateDTO.getRemark() != null) {
            grade.setRemark(gradeUpdateDTO.getRemark());
        }
        
        grade.setUpdateTime(LocalDateTime.now());
        gradeMapper.updateById(grade);
        
        log.info("更新成绩成功: id={}", grade.getId());
        return grade;
    }
    
    @Override
    public Grade getGradeById(Integer id) {
        Grade grade = gradeMapper.selectById(id);
        if (grade == null) {
            throw new BusinessException("成绩不存在");
        }
        return grade;
    }
    
    @Override
    public IPage<Grade> getGradeList(Page<Grade> page, Integer studentId, Integer courseId) {
        QueryWrapper<Grade> queryWrapper = new QueryWrapper<>();
        
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        return gradeMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public List<Grade> getGradesByStudentId(Integer studentId) {
        QueryWrapper<Grade> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        queryWrapper.orderByDesc("create_time");
        return gradeMapper.selectList(queryWrapper);
    }
    
    @Override
    public List<Grade> getGradesByCourseId(Integer courseId) {
        QueryWrapper<Grade> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("course_id", courseId);
        queryWrapper.orderByDesc("create_time");
        return gradeMapper.selectList(queryWrapper);
    }
}

