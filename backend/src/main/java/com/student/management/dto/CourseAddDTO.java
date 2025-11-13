package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 添加课程DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "添加课程请求参数")
public class CourseAddDTO {
    
    @ApiModelProperty(value = "课程编号", required = true, example = "CS101")
    @NotBlank(message = "课程编号不能为空")
    @Size(max = 50, message = "课程编号长度不能超过50个字符")
    private String courseNo;
    
    @ApiModelProperty(value = "课程名称", required = true, example = "计算机基础")
    @NotBlank(message = "课程名称不能为空")
    @Size(max = 100, message = "课程名称长度不能超过100个字符")
    private String courseName;
    
    @ApiModelProperty(value = "授课教师", example = "张教授")
    @Size(max = 50, message = "教师姓名长度不能超过50个字符")
    private String teacher;
    
    @ApiModelProperty(value = "学分", example = "3.0")
    @NotNull(message = "学分不能为空")
    @Positive(message = "学分必须大于0")
    private BigDecimal credit;
    
    @ApiModelProperty(value = "学时", example = "48")
    @NotNull(message = "学时不能为空")
    @Positive(message = "学时必须大于0")
    private Integer classHours;
    
    @ApiModelProperty(value = "学期", example = "2024-2025学年第一学期")
    @Size(max = 20, message = "学期长度不能超过20个字符")
    private String semester;
    
    @ApiModelProperty(value = "课程描述", example = "介绍计算机的基本概念和原理")
    private String description;
}

