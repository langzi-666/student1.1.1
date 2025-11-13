package com.student.management.controller;

import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试Controller - 用于验证Knife4j配置和ResultVO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Api(tags = "系统测试")
@RestController
@RequestMapping("/api/test")
public class TestController {

    @ApiOperation(value = "健康检查", notes = "测试API是否正常工作")
    @GetMapping("/health")
    public ResultVO<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "ok");
        data.put("message", "API is working");
        data.put("timestamp", System.currentTimeMillis());
        return ResultVO.success("系统运行正常", data);
    }
}
