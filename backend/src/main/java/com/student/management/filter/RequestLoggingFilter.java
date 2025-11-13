package com.student.management.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 请求日志过滤器
 * 用于记录请求体内容，方便调试JSON解析问题
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // 只记录POST请求的JSON内容
        if ("POST".equalsIgnoreCase(request.getMethod()) && 
            request.getContentType() != null && 
            request.getContentType().contains("application/json")) {
            
            // 包装请求以支持多次读取body
            CachedBodyHttpServletRequest cachedBodyHttpServletRequest = 
                new CachedBodyHttpServletRequest(request);
            
            // 记录请求体
            String body = cachedBodyHttpServletRequest.getBody();
            log.info("收到请求: {} {}, Content-Type: {}", 
                request.getMethod(), request.getRequestURI(), request.getContentType());
            log.debug("请求体内容: {}", body);
            
            // 继续处理请求
            filterChain.doFilter(cachedBodyHttpServletRequest, response);
        } else {
            filterChain.doFilter(request, response);
        }
    }
}

