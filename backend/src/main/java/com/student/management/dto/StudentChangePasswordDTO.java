package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 学生修改密码DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "学生修改密码请求参数")
public class StudentChangePasswordDTO {
    
    /**
     * 旧密码
     */
    @ApiModelProperty(value = "旧密码", required = true, example = "123456")
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;
    
    /**
     * 新密码
     */
    @ApiModelProperty(value = "新密码", required = true, example = "654321", notes = "密码长度6-20个字符")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String newPassword;
}

