package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 添加学生DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "添加学生请求参数")
public class StudentAddDTO {
    
    /**
     * 学号
     */
    @ApiModelProperty(value = "学号", required = true, example = "2024001", notes = "学号唯一，不能重复")
    @NotBlank(message = "学号不能为空")
    @Size(max = 50, message = "学号长度不能超过50个字符")
    private String studentNo;
    
    /**
     * 学生姓名
     */
    @ApiModelProperty(value = "学生姓名", required = true, example = "张三")
    @NotBlank(message = "学生姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;
    
    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", required = true, example = "123456", notes = "密码长度6-20个字符")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    /**
     * 所属班级ID
     */
    @ApiModelProperty(value = "班级ID", required = true, example = "1", notes = "必须是一个存在的班级ID")
    @NotNull(message = "班级ID不能为空")
    private Integer classId;
    
    /**
     * 性别
     */
    @ApiModelProperty(value = "性别", example = "男", allowableValues = "男,女")
    @Pattern(regexp = "^[男女]$", message = "性别只能是男或女")
    private String gender;
    
    /**
     * 年龄
     */
    @ApiModelProperty(value = "年龄", example = "20", notes = "年龄范围：1-150")
    private Integer age;
    
    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话", example = "13800138000", notes = "11位手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 电子邮箱
     */
    @ApiModelProperty(value = "电子邮箱", example = "student@example.com")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "邮箱格式不正确")
    private String email;
    
    /**
     * 家庭住址
     */
    @ApiModelProperty(value = "家庭住址", example = "北京市朝阳区xxx街道xxx号")
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;
    
    /**
     * 入学日期
     */
    @ApiModelProperty(value = "入学日期", example = "2024-09-01", notes = "格式：yyyy-MM-dd")
    private LocalDate enrollmentDate;
}

