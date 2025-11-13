package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.ClassAddDTO;
import com.student.management.dto.ClassUpdateDTO;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.ClassMapper;
import com.student.management.mapper.StudentMapper;
import com.student.management.service.ClassService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 班级服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class ClassServiceImpl implements ClassService {
    
    @Autowired
    private ClassMapper classMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClassEntity addClass(ClassAddDTO classAddDTO) {
        // 验证班级编号唯一性
        QueryWrapper<ClassEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("class_no", classAddDTO.getClassNo());
        ClassEntity existClass = classMapper.selectOne(queryWrapper);
        if (existClass != null) {
            throw new BusinessException("班级编号已存在");
        }
        
        // 创建班级对象
        ClassEntity classEntity = new ClassEntity();
        BeanUtils.copyProperties(classAddDTO, classEntity);
        
        // 设置默认状态（1-正常）
        if (classEntity.getStatus() == null) {
            classEntity.setStatus(1);
        }
        
        // 设置默认学生人数为0
        if (classEntity.getStudentCount() == null) {
            classEntity.setStudentCount(0);
        }
        
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        classEntity.setCreateTime(now);
        classEntity.setUpdateTime(now);
        
        // 保存班级
        classMapper.insert(classEntity);
        
        log.info("添加班级成功: classNo={}, className={}", classEntity.getClassNo(), classEntity.getClassName());
        return classEntity;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteClass(Integer id) {
        // 验证班级是否存在
        ClassEntity classEntity = classMapper.selectById(id);
        if (classEntity == null) {
            throw new BusinessException("班级不存在");
        }
        
        // 验证班级是否有学生（如果有学生，禁止删除）
        QueryWrapper<Student> studentQueryWrapper = new QueryWrapper<>();
        studentQueryWrapper.eq("class_id", id);
        studentQueryWrapper.ne("status", 0); // 只查询未删除的学生
        Long studentCount = studentMapper.selectCount(studentQueryWrapper);
        if (studentCount > 0) {
            throw new BusinessException("该班级下还有学生，无法删除");
        }
        
        // 逻辑删除（设置status=0）
        classEntity.setStatus(0);
        classEntity.setUpdateTime(LocalDateTime.now());
        classMapper.updateById(classEntity);
        
        log.info("删除班级成功: id={}, classNo={}", id, classEntity.getClassNo());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClassEntity updateClass(ClassUpdateDTO classUpdateDTO) {
        // 验证班级是否存在
        ClassEntity classEntity = classMapper.selectById(classUpdateDTO.getId());
        if (classEntity == null) {
            throw new BusinessException("班级不存在");
        }
        
        // 更新班级信息（只更新非空字段）
        if (classUpdateDTO.getClassName() != null) {
            classEntity.setClassName(classUpdateDTO.getClassName());
        }
        if (classUpdateDTO.getGrade() != null) {
            classEntity.setGrade(classUpdateDTO.getGrade());
        }
        if (classUpdateDTO.getMajor() != null) {
            classEntity.setMajor(classUpdateDTO.getMajor());
        }
        if (classUpdateDTO.getTeacher() != null) {
            classEntity.setTeacher(classUpdateDTO.getTeacher());
        }
        if (classUpdateDTO.getStatus() != null) {
            classEntity.setStatus(classUpdateDTO.getStatus());
        }
        
        // 设置更新时间
        classEntity.setUpdateTime(LocalDateTime.now());
        
        // 更新班级
        classMapper.updateById(classEntity);
        
        log.info("更新班级成功: id={}, classNo={}", classEntity.getId(), classEntity.getClassNo());
        return classEntity;
    }
    
    @Override
    public ClassEntity getClassById(Integer id) {
        ClassEntity classEntity = classMapper.selectById(id);
        if (classEntity == null) {
            throw new BusinessException("班级不存在");
        }
        return classEntity;
    }
    
    @Override
    public IPage<ClassEntity> getClassList(Page<ClassEntity> page, String classNo, String className, String grade) {
        QueryWrapper<ClassEntity> queryWrapper = new QueryWrapper<>();
        
        // 只查询未删除的班级（status != 0）
        queryWrapper.ne("status", 0);
        
        // 按班级编号查询
        if (classNo != null && !classNo.trim().isEmpty()) {
            queryWrapper.like("class_no", classNo.trim());
        }
        
        // 按班级名称查询
        if (className != null && !className.trim().isEmpty()) {
            queryWrapper.like("class_name", className.trim());
        }
        
        // 按年级查询
        if (grade != null && !grade.trim().isEmpty()) {
            queryWrapper.eq("grade", grade.trim());
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc("create_time");
        
        return classMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public List<Student> getStudentsByClassId(Integer classId) {
        // 验证班级是否存在
        ClassEntity classEntity = classMapper.selectById(classId);
        if (classEntity == null) {
            throw new BusinessException("班级不存在");
        }
        
        // 查询该班级下的所有学生（只查询未删除的学生）
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("class_id", classId);
        queryWrapper.ne("status", 0);
        queryWrapper.orderByAsc("student_no");
        
        return studentMapper.selectList(queryWrapper);
    }
    
    @Override
    public ClassEntity getClassByClassNo(String classNo) {
        QueryWrapper<ClassEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("class_no", classNo);
        return classMapper.selectOne(queryWrapper);
    }
}

