package com.student.management.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.student.management.utils.JwtUtil;
import com.student.management.utils.UserContext;
import com.student.management.vo.ResultVO;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * JWT认证拦截器
 * 拦截需要认证的请求，验证token有效性
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Component
public class JwtAuthenticationInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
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
        
        // 如果是OPTIONS请求（CORS预检请求），直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        // 双重检查：如果是登录接口，直接放行（防止路径匹配问题）
        if (requestURI.equals("/auth/login") || requestURI.equals("/api/auth/login")) {
            log.debug("登录接口，跳过JWT认证: {}", requestURI);
            return true;
        }
        
        // 从请求头中获取token
        String token = getTokenFromRequest(request);
        
        if (token == null || token.isEmpty()) {
            log.warn("请求缺少token: {}", requestURI);
            return handleUnauthorized(response, "未登录或token已过期，请重新登录");
        }
        
        try {
            // 验证token是否有效
            if (!jwtUtil.validateToken(token)) {
                log.warn("Token无效: {}", requestURI);
                return handleUnauthorized(response, "token无效，请重新登录");
            }
            
            // 从token中获取用户信息
            Integer id = jwtUtil.getIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String role = jwtUtil.getRoleFromToken(token);
            
            // 将用户信息存入ThreadLocal
            UserContext.setUserInfo(id, username, role);
            
            log.debug("用户认证成功: username={}, role={}, uri={}", username, role, requestURI);
            return true;
            
        } catch (ExpiredJwtException e) {
            log.warn("Token已过期: {}", requestURI);
            return handleUnauthorized(response, "token已过期，请重新登录");
        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage(), e);
            return handleUnauthorized(response, "token验证失败，请重新登录");
        }
    }
    
    /**
     * 处理未授权响应
     * 
     * @param response HTTP响应
     * @param message 错误消息
     * @return false，中断请求处理
     */
    private boolean handleUnauthorized(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            
            ResultVO<Object> result = ResultVO.error(401, message);
            String json = objectMapper.writeValueAsString(result);
            response.getWriter().write(json);
            response.getWriter().flush();
        } catch (IOException e) {
            log.error("写入响应失败: {}", e.getMessage(), e);
        }
        return false;
    }
    
    /**
     * 请求处理完成后清除ThreadLocal，避免内存泄漏
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param handler 处理器
     * @param ex 异常（如果有）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清除ThreadLocal，避免内存泄漏
        UserContext.clear();
    }
    
    /**
     * 从请求中获取token
     * 支持从请求头Authorization中获取（Bearer token格式）
     * 也支持从请求参数token中获取（兼容性）
     * 
     * @param request HTTP请求
     * @return token字符串
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 优先从请求头中获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // 去掉"Bearer "前缀
        }
        
        // 如果请求头中没有，尝试从参数中获取（兼容性）
        String token = request.getParameter("token");
        if (token != null && !token.isEmpty()) {
            return token;
        }
        
        return null;
    }
}

