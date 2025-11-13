package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.student.management.dto.LoginDTO;
import com.student.management.entity.Admin;
import com.student.management.entity.Student;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.AdminMapper;
import com.student.management.mapper.StudentMapper;
import com.student.management.service.AuthService;
import com.student.management.utils.JwtUtil;
import com.student.management.utils.PasswordUtil;
import com.student.management.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String role = loginDTO.getRole();
        String username = loginDTO.getUsername();
        String password = loginDTO.getPassword();
        
        if ("admin".equals(role)) {
            // 管理员登录
            return adminLogin(username, password);
        } else if ("student".equals(role)) {
            // 学生登录
            return studentLogin(username, password);
        } else {
            throw new BusinessException("角色参数错误");
        }
    }
    
    /**
     * 管理员登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return LoginVO
     */
    private LoginVO adminLogin(String username, String password) {
        // 根据用户名查询管理员
        QueryWrapper<Admin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        Admin admin = adminMapper.selectOne(queryWrapper);
        
        if (admin == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 验证密码
        if (!passwordUtil.matches(password, admin.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 生成Token（包含用户ID）
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");
        
        // 构建响应VO
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUsername(admin.getUsername());
        loginVO.setRole("admin");
        loginVO.setId(admin.getId());
        
        log.info("管理员登录成功: {}", username);
        return loginVO;
    }
    
    /**
     * 学生登录
     * 
     * @param studentNo 学号
     * @param password 密码
     * @return LoginVO
     */
    private LoginVO studentLogin(String studentNo, String password) {
        // 根据学号查询学生
        QueryWrapper<Student> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_no", studentNo);
        Student student = studentMapper.selectOne(queryWrapper);
        
        if (student == null) {
            throw new BusinessException("学号或密码错误");
        }
        
        // 检查学生状态（0-已删除，不允许登录）
        if (student.getStatus() == null || student.getStatus() == 0) {
            throw new BusinessException("该学生账号已被删除");
        }
        
        // 验证密码
        if (!passwordUtil.matches(password, student.getPassword())) {
            throw new BusinessException("学号或密码错误");
        }
        
        // 生成Token（包含用户ID）
        String token = jwtUtil.generateToken(student.getId(), student.getStudentNo(), "student");
        
        // 构建响应VO
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUsername(student.getStudentNo());
        loginVO.setRole("student");
        loginVO.setId(student.getId());
        
        log.info("学生登录成功: {}", studentNo);
        return loginVO;
    }
}

