package com.student.management.interceptor;

import com.student.management.exception.BusinessException;
import com.student.management.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 角色权限拦截器
 * 验证用户角色，确保管理员只能访问管理员接口，学生只能访问学生接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {
    
    /**
     * 在请求处理之前进行拦截
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param handler 处理器
     * @return true-继续处理，false-中断处理
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();
        String role = UserContext.getRole();
        
        if (role == null) {
            log.warn("无法获取用户角色: {}", requestURI);
            throw new BusinessException("无法获取用户角色，请重新登录");
        }
        
        // 检查管理员接口权限
        if (requestURI.startsWith("/api/admin/")) {
            if (!"admin".equals(role)) {
                log.warn("学生尝试访问管理员接口: role={}, uri={}", role, requestURI);
                throw new BusinessException("无权限访问该接口，仅管理员可访问");
            }
            log.debug("管理员访问管理员接口: uri={}", requestURI);
            return true;
        }
        
        // 检查学生接口权限
        if (requestURI.startsWith("/api/student/")) {
            if (!"student".equals(role)) {
                log.warn("管理员尝试访问学生接口: role={}, uri={}", role, requestURI);
                throw new BusinessException("无权限访问该接口，仅学生可访问");
            }
            log.debug("学生访问学生接口: uri={}", requestURI);
            return true;
        }
        
        // 其他接口（如/api/auth/logout）允许所有已认证用户访问
        return true;
    }
}

