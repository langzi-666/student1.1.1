package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 统一登录DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "登录请求参数")
public class LoginDTO {
    
    /**
     * 角色：admin（管理员）或student（学生）
     */
    @ApiModelProperty(value = "角色", required = true, example = "admin", allowableValues = "admin,student", notes = "admin表示管理员，student表示学生")
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(admin|student)$", message = "角色只能是admin或student")
    private String role;
    
    /**
     * 用户名（管理员）或学号（学生）
     */
    @ApiModelProperty(value = "用户名/学号", required = true, example = "admin001", notes = "管理员使用用户名，学生使用学号")
    @NotBlank(message = "用户名/学号不能为空")
    private String username;
    
    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", required = true, example = "123456", notes = "密码长度6-20个字符")
    @NotBlank(message = "密码不能为空")
    private String password;
}

