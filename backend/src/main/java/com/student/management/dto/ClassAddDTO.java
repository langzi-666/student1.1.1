package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 添加班级DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "添加班级请求参数")
public class ClassAddDTO {
    
    /**
     * 班级编号
     */
    @ApiModelProperty(value = "班级编号", required = true, example = "CS2024-01", notes = "班级编号唯一，不能重复")
    @NotBlank(message = "班级编号不能为空")
    @Size(max = 50, message = "班级编号长度不能超过50个字符")
    private String classNo;
    
    /**
     * 班级名称
     */
    @ApiModelProperty(value = "班级名称", required = true, example = "计算机科学与技术2024级1班")
    @NotBlank(message = "班级名称不能为空")
    @Size(max = 100, message = "班级名称长度不能超过100个字符")
    private String className;
    
    /**
     * 年级
     */
    @ApiModelProperty(value = "年级", example = "2024级")
    @Size(max = 20, message = "年级长度不能超过20个字符")
    private String grade;
    
    /**
     * 专业名称
     */
    @ApiModelProperty(value = "专业名称", example = "计算机科学与技术")
    @Size(max = 50, message = "专业名称长度不能超过50个字符")
    private String major;
    
    /**
     * 班主任
     */
    @ApiModelProperty(value = "班主任", example = "李老师")
    @Size(max = 50, message = "班主任姓名长度不能超过50个字符")
    private String teacher;
}

