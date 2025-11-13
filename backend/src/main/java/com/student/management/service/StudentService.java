package com.student.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.StudentAddDTO;
import com.student.management.dto.StudentChangePasswordDTO;
import com.student.management.dto.StudentUpdateDTO;
import com.student.management.entity.Student;

/**
 * 学生服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface StudentService {
    
    /**
     * 添加学生
     * 
     * @param studentAddDTO 学生信息DTO
     * @return 学生信息
     */
    Student addStudent(StudentAddDTO studentAddDTO);
    
    /**
     * 删除学生（逻辑删除）
     * 
     * @param id 学生ID
     */
    void deleteStudent(Integer id);
    
    /**
     * 更新学生信息
     * 
     * @param studentUpdateDTO 学生信息DTO
     * @return 学生信息
     */
    Student updateStudent(StudentUpdateDTO studentUpdateDTO);
    
    /**
     * 根据ID查询学生
     * 
     * @param id 学生ID
     * @return 学生信息
     */
    Student getStudentById(Integer id);
    
    /**
     * 查询学生列表（分页）
     * 
     * @param page 分页对象
     * @param studentNo 学号（可选）
     * @param name 姓名（可选）
     * @param classId 班级ID（可选）
     * @return 分页结果
     */
    IPage<Student> getStudentList(Page<Student> page, String studentNo, String name, Integer classId);
    
    /**
     * 学生修改密码
     * 
     * @param studentId 学生ID
     * @param changePasswordDTO 密码修改DTO
     */
    void changePassword(Integer studentId, StudentChangePasswordDTO changePasswordDTO);
    
    /**
     * 根据学号查询学生
     * 
     * @param studentNo 学号
     * @return 学生信息
     */
    Student getStudentByStudentNo(String studentNo);
}

