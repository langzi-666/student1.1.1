package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 更新学生DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "更新学生请求参数")
public class StudentUpdateDTO {
    
    /**
     * 学生ID
     */
    @ApiModelProperty(value = "学生ID", required = true, example = "1")
    @NotNull(message = "学生ID不能为空")
    private Integer id;
    
    /**
     * 学生姓名
     */
    @ApiModelProperty(value = "学生姓名", example = "张三")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;
    
    /**
     * 所属班级ID
     */
    @ApiModelProperty(value = "班级ID", example = "1")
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
    @ApiModelProperty(value = "年龄", example = "20")
    private Integer age;
    
    /**
     * 联系电话
     */
    @ApiModelProperty(value = "联系电话", example = "13800138000")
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
    @ApiModelProperty(value = "入学日期", example = "2024-09-01")
    private LocalDate enrollmentDate;
    
    /**
     * 状态：1-在读，2-休学，3-退学，0-已删除
     */
    @ApiModelProperty(value = "状态", example = "1", allowableValues = "1,2,3,0", notes = "1-在读，2-休学，3-退学，0-已删除")
    private Integer status;
}

