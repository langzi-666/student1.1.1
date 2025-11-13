package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 更新课程DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "更新课程请求参数")
public class CourseUpdateDTO {
    
    @ApiModelProperty(value = "课程ID", required = true, example = "1")
    @NotNull(message = "课程ID不能为空")
    private Integer id;
    
    @ApiModelProperty(value = "课程名称", example = "计算机基础")
    @Size(max = 100, message = "课程名称长度不能超过100个字符")
    private String courseName;
    
    @ApiModelProperty(value = "授课教师", example = "张教授")
    @Size(max = 50, message = "教师姓名长度不能超过50个字符")
    private String teacher;
    
    @ApiModelProperty(value = "学分", example = "3.0")
    @Positive(message = "学分必须大于0")
    private BigDecimal credit;
    
    @ApiModelProperty(value = "学时", example = "48")
    @Positive(message = "学时必须大于0")
    private Integer classHours;
    
    @ApiModelProperty(value = "学期", example = "2024-2025学年第一学期")
    @Size(max = 20, message = "学期长度不能超过20个字符")
    private String semester;
    
    @ApiModelProperty(value = "课程描述", example = "介绍计算机的基本概念和原理")
    private String description;
    
    @ApiModelProperty(value = "状态", example = "1", allowableValues = "1,0")
    private Integer status;
}

