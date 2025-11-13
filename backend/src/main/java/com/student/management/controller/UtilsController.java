package com.student.management.controller;

import com.student.management.utils.PasswordUtil;
import com.student.management.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 工具控制器 - 用于密码相关工具（仅用于开发测试）
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/utils")
public class UtilsController {
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    /**
     * 处理密码（纯文本，不做加密）
     * 支持GET和POST请求
     * GET示例：/utils/generate-password?password=admin123
     * POST示例：/utils/generate-password，参数：password=admin123
     * 
     * @param password 原始密码
     * @return 密码信息
     */
    @GetMapping("/generate-password")
    @PostMapping("/generate-password")
    public ResultVO<Map<String, String>> generatePassword(@RequestParam String password) {
        String encodedPassword = passwordUtil.encode(password);
        
        Map<String, String> result = new HashMap<>();
        result.put("originalPassword", password);
        result.put("storedPassword", encodedPassword);
        result.put("verifyResult", String.valueOf(passwordUtil.matches(password, encodedPassword)));
        
        log.info("处理密码: {} -> {}", password, encodedPassword);
        return ResultVO.success(result);
    }
    
    /**
     * 验证密码（纯文本比较）
     * 
     * @param password 原始密码
     * @param storedPassword 存储的密码
     * @return 验证结果
     */
    @PostMapping("/verify-password")
    public ResultVO<Map<String, Object>> verifyPassword(
            @RequestParam String password,
            @RequestParam String storedPassword) {
        boolean matches = passwordUtil.matches(password, storedPassword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("matches", matches);
        result.put("message", matches ? "密码匹配" : "密码不匹配");
        
        return ResultVO.success(result);
    }
}

