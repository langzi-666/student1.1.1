package com.student.management.config;

import com.student.management.interceptor.JwtAuthenticationInterceptor;
import com.student.management.interceptor.RoleAuthorizationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 配置静态资源处理，支持Knife4j文档访问
 * 配置拦截器，实现JWT认证和角色权限验证
 * 使用 WebMvcConfigurer 接口而不是继承 WebMvcConfigurationSupport，
 * 避免覆盖 Spring Boot 的自动配置
 * 
 * @author Student Management System
 * @version 1.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtAuthenticationInterceptor jwtAuthenticationInterceptor;
    
    @Autowired
    private RoleAuthorizationInterceptor roleAuthorizationInterceptor;

    /**
     * 配置静态资源处理器，支持Knife4j文档访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        registry.addResourceHandler("/swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/swagger-resources/**").addResourceLocations("classpath:/META-INF/resources/swagger-resources/");
    }

    /**
     * 配置CORS跨域访问
     * 允许前端（localhost:3000）访问后端API
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
    
    /**
     * 配置拦截器
     * 注册JWT认证拦截器和角色权限拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT认证拦截器
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns(
                        // 排除登录接口
                        "/auth/login",
                        "/api/auth/login",
                        // 排除工具接口（用于生成密码等）
                        "/utils/**",
                        // 排除Swagger相关接口
                        "/doc.html",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/v2/api-docs",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        // 排除测试接口（可选，生产环境应该删除）
                        "/test/**",
                        "/api/test/**",
                        // 排除静态资源
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js",
                        "/**/*.png",
                        "/**/*.jpg",
                        "/**/*.gif",
                        "/**/*.ico"
                );
        
        // 注册角色权限拦截器（在JWT认证拦截器之后执行）
        registry.addInterceptor(roleAuthorizationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 排除登录接口
                        "/auth/login",
                        "/api/auth/login",
                        // 排除工具接口（用于生成密码等）
                        "/utils/**",
                        // 排除Swagger相关接口
                        "/doc.html",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/v2/api-docs",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        // 排除测试接口
                        "/test/**",
                        "/api/test/**",
                        // 排除静态资源
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js",
                        "/**/*.png",
                        "/**/*.jpg",
                        "/**/*.gif",
                        "/**/*.ico"
                );
    }
}

