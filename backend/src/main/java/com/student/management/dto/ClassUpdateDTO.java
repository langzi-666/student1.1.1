package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 更新班级DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "更新班级请求参数")
public class ClassUpdateDTO {
    
    /**
     * 班级ID
     */
    @ApiModelProperty(value = "班级ID", required = true, example = "1")
    @NotNull(message = "班级ID不能为空")
    private Integer id;
    
    /**
     * 班级名称
     */
    @ApiModelProperty(value = "班级名称", example = "计算机科学与技术2024级1班")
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
    
    /**
     * 状态：1-正常，0-已删除
     */
    @ApiModelProperty(value = "状态", example = "1", allowableValues = "1,0", notes = "1-正常，0-已删除")
    private Integer status;
}

