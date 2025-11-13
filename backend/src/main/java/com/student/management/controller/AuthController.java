package com.student.management.controller;

import com.student.management.dto.LoginDTO;
import com.student.management.service.AuthService;
import com.student.management.utils.UserContext;
import com.student.management.vo.LoginVO;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 * 提供登录和退出登录接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Api(tags = "认证接口")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 登录接口
     * 支持管理员和学生登录，根据role参数区分登录类型
     * 
     * @param loginDTO 登录DTO（包含role、username、password）
     * @return ResultVO<LoginVO> 登录成功返回token和用户信息
     */
    @PostMapping("/login")
    @ApiOperation(value = "用户登录", notes = "管理员使用role=admin，学生使用role=student")
    public ResultVO<LoginVO> login(
            @ApiParam(value = "登录信息", required = true) @Validated @RequestBody LoginDTO loginDTO) {
        log.info("登录请求: role={}, username={}", loginDTO.getRole(), loginDTO.getUsername());
        
        LoginVO loginVO = authService.login(loginDTO);
        
        return ResultVO.success(loginVO);
    }
    
    /**
     * 退出登录接口
     * 注意：JWT是无状态的，退出登录主要是清除前端的token
     * 后端不需要做特殊处理，但可以提供这个接口用于统一处理
     * 
     * @return ResultVO<String> 退出登录成功消息
     */
    @PostMapping("/logout")
    @ApiOperation(value = "退出登录", notes = "需要携带token，退出登录后前端需要清除localStorage中的token")
    public ResultVO<String> logout() {
        String username = UserContext.getUsername();
        String role = UserContext.getRole();
        
        log.info("用户退出登录: username={}, role={}", username, role);
        
        // 注意：JWT是无状态的，这里只是记录日志
        // 实际的token清除由前端完成（清除localStorage中的token）
        // 如果需要在服务端实现token黑名单，可以在这里添加逻辑
        
        return ResultVO.success("退出登录成功");
    }
}

