package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.StudentAddDTO;
import com.student.management.dto.StudentChangePasswordDTO;
import com.student.management.dto.StudentUpdateDTO;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Student;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.ClassMapper;
import com.student.management.mapper.StudentMapper;
import com.student.management.service.StudentService;
import com.student.management.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 学生服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class StudentServiceImpl implements StudentService {
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private ClassMapper classMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Student addStudent(StudentAddDTO studentAddDTO) {
        // 验证学号唯一性
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_no", studentAddDTO.getStudentNo());
        Student existStudent = studentMapper.selectOne(queryWrapper);
        if (existStudent != null) {
            throw new BusinessException("学号已存在");
        }
        
        // 验证班级是否存在
        ClassEntity classEntity = classMapper.selectById(studentAddDTO.getClassId());
        if (classEntity == null) {
            throw new BusinessException("班级不存在");
        }
        
        // 验证班级状态
        if (classEntity.getStatus() == null || classEntity.getStatus() == 0) {
            throw new BusinessException("班级已被删除");
        }
        
        // 创建学生对象
        Student student = new Student();
        BeanUtils.copyProperties(studentAddDTO, student);
        
        // 密码加密
        student.setPassword(passwordUtil.encode(studentAddDTO.getPassword()));
        
        // 设置默认状态（1-在读）
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        student.setCreateTime(now);
        student.setUpdateTime(now);
        
        // 保存学生
        studentMapper.insert(student);
        
        log.info("添加学生成功: studentNo={}, name={}", student.getStudentNo(), student.getName());
        return student;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(Integer id) {
        // 验证学生是否存在
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 逻辑删除（设置status=0）
        student.setStatus(0);
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.updateById(student);
        
        log.info("删除学生成功: id={}, studentNo={}", id, student.getStudentNo());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Student updateStudent(StudentUpdateDTO studentUpdateDTO) {
        // 验证学生是否存在
        Student student = studentMapper.selectById(studentUpdateDTO.getId());
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 验证班级是否存在（如果提供了classId）
        if (studentUpdateDTO.getClassId() != null) {
            ClassEntity classEntity = classMapper.selectById(studentUpdateDTO.getClassId());
            if (classEntity == null) {
                throw new BusinessException("班级不存在");
            }
            
            // 验证班级状态
            if (classEntity.getStatus() == null || classEntity.getStatus() == 0) {
                throw new BusinessException("班级已被删除");
            }
        }
        
        // 更新学生信息（只更新非空字段）
        if (studentUpdateDTO.getName() != null) {
            student.setName(studentUpdateDTO.getName());
        }
        if (studentUpdateDTO.getClassId() != null) {
            student.setClassId(studentUpdateDTO.getClassId());
        }
        if (studentUpdateDTO.getGender() != null) {
            student.setGender(studentUpdateDTO.getGender());
        }
        if (studentUpdateDTO.getAge() != null) {
            student.setAge(studentUpdateDTO.getAge());
        }
        if (studentUpdateDTO.getPhone() != null) {
            student.setPhone(studentUpdateDTO.getPhone());
        }
        if (studentUpdateDTO.getEmail() != null) {
            student.setEmail(studentUpdateDTO.getEmail());
        }
        if (studentUpdateDTO.getAddress() != null) {
            student.setAddress(studentUpdateDTO.getAddress());
        }
        if (studentUpdateDTO.getEnrollmentDate() != null) {
            student.setEnrollmentDate(studentUpdateDTO.getEnrollmentDate());
        }
        if (studentUpdateDTO.getStatus() != null) {
            student.setStatus(studentUpdateDTO.getStatus());
        }
        
        // 设置更新时间
        student.setUpdateTime(LocalDateTime.now());
        
        // 更新学生
        studentMapper.updateById(student);
        
        log.info("更新学生成功: id={}, studentNo={}", student.getId(), student.getStudentNo());
        return student;
    }
    
    @Override
    public Student getStudentById(Integer id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        return student;
    }
    
    @Override
    public IPage<Student> getStudentList(Page<Student> page, String studentNo, String name, Integer classId) {
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        
        // 只查询未删除的学生（status != 0）
        queryWrapper.ne("status", 0);
        
        // 按学号查询
        if (studentNo != null && !studentNo.trim().isEmpty()) {
            queryWrapper.like("student_no", studentNo.trim());
        }
        
        // 按姓名查询
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like("name", name.trim());
        }
        
        // 按班级查询
        if (classId != null) {
            queryWrapper.eq("class_id", classId);
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc("create_time");
        
        return studentMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer studentId, StudentChangePasswordDTO changePasswordDTO) {
        // 验证学生是否存在
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 验证原密码
        if (!passwordUtil.matches(changePasswordDTO.getOldPassword(), student.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 加密新密码
        String encodedPassword = passwordUtil.encode(changePasswordDTO.getNewPassword());
        
        // 更新密码
        student.setPassword(encodedPassword);
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.updateById(student);
        
        log.info("学生修改密码成功: studentId={}, studentNo={}", studentId, student.getStudentNo());
    }
    
    @Override
    public Student getStudentByStudentNo(String studentNo) {
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_no", studentNo);
        return studentMapper.selectOne(queryWrapper);
    }
}

