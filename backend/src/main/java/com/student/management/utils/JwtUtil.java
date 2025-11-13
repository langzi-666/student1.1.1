package com.student.management.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和验证JWT Token
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * 获取签名密钥
     * 
     * @return Key对象
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    
    /**
     * 生成Token
     * 
     * @param username 用户名
     * @param role 角色（admin或student）
     * @return JWT Token字符串
     */
    public String generateToken(String username, String role) {
        return generateToken(null, username, role);
    }
    
    /**
     * 生成Token（包含用户ID）
     * 
     * @param id 用户ID
     * @param username 用户名
     * @param role 角色（admin或student）
     * @return JWT Token字符串
     */
    public String generateToken(Integer id, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        if (id != null) {
            claims.put("id", id);
        }
        claims.put("username", username);
        claims.put("role", role);
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * 从Token中获取Claims
     * 
     * @param token JWT Token
     * @return Claims对象
     */
    public Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.error("Token已过期: {}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            log.error("不支持的Token: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            log.error("Token格式错误: {}", e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            log.error("Token为空: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * 从Token中获取用户名
     * 
     * @param token JWT Token
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.getSubject();
    }
    
    /**
     * 从Token中获取角色
     * 
     * @param token JWT Token
     * @return 角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return (String) claims.get("role");
    }
    
    /**
     * 从Token中获取用户ID
     * 
     * @param token JWT Token
     * @return 用户ID（如果token中没有ID则返回null）
     */
    public Integer getIdFromToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Object idObj = claims.get("id");
            if (idObj == null) {
                return null;
            }
            // 处理Integer类型
            if (idObj instanceof Integer) {
                return (Integer) idObj;
            }
            // 处理数字类型（可能是Long）
            if (idObj instanceof Number) {
                return ((Number) idObj).intValue();
            }
            return null;
        } catch (Exception e) {
            log.error("从Token中获取ID失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 验证Token是否过期
     * 
     * @param token JWT Token
     * @return true-已过期，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            log.error("验证Token过期状态失败: {}", e.getMessage());
            return true;
        }
    }
    
    /**
     * 验证Token是否有效
     * 
     * @param token JWT Token
     * @return true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage());
            return false;
        }
    }
}

