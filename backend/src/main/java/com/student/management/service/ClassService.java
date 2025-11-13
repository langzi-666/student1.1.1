package com.student.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.ClassAddDTO;
import com.student.management.dto.ClassUpdateDTO;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;

import java.util.List;

/**
 * 班级服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface ClassService {
    
    /**
     * 添加班级
     * 
     * @param classAddDTO 班级信息DTO
     * @return 班级信息
     */
    ClassEntity addClass(ClassAddDTO classAddDTO);
    
    /**
     * 删除班级（逻辑删除）
     * 
     * @param id 班级ID
     */
    void deleteClass(Integer id);
    
    /**
     * 更新班级信息
     * 
     * @param classUpdateDTO 班级信息DTO
     * @return 班级信息
     */
    ClassEntity updateClass(ClassUpdateDTO classUpdateDTO);
    
    /**
     * 根据ID查询班级
     * 
     * @param id 班级ID
     * @return 班级信息
     */
    ClassEntity getClassById(Integer id);
    
    /**
     * 查询班级列表（分页）
     * 
     * @param page 分页对象
     * @param classNo 班级编号（可选）
     * @param className 班级名称（可选）
     * @param grade 年级（可选）
     * @return 分页结果
     */
    IPage<ClassEntity> getClassList(Page<ClassEntity> page, String classNo, String className, String grade);
    
    /**
     * 根据班级ID查询学生列表
     * 
     * @param classId 班级ID
     * @return 学生列表
     */
    List<Student> getStudentsByClassId(Integer classId);
    
    /**
     * 根据班级编号查询班级
     * 
     * @param classNo 班级编号
     * @return 班级信息
     */
    ClassEntity getClassByClassNo(String classNo);
}

