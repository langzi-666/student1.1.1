package com.student.management.service;

import com.student.management.dto.LoginDTO;
import com.student.management.vo.LoginVO;

/**
 * 认证服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface AuthService {
    
    /**
     * 登录
     * 
     * @param loginDTO 登录DTO
     * @return LoginVO 登录响应VO
     */
    LoginVO login(LoginDTO loginDTO);
}

