package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 添加成绩DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "添加成绩请求参数")
public class GradeAddDTO {
    
    @ApiModelProperty(value = "学生ID", required = true, example = "1")
    @NotNull(message = "学生ID不能为空")
    private Integer studentId;
    
    @ApiModelProperty(value = "课程ID", required = true, example = "1")
    @NotNull(message = "课程ID不能为空")
    private Integer courseId;
    
    @ApiModelProperty(value = "成绩", example = "85.5", notes = "0-100分")
    private BigDecimal score;
    
    @ApiModelProperty(value = "考试类型", example = "期末", notes = "平时、期中、期末等")
    @Size(max = 20, message = "考试类型长度不能超过20个字符")
    private String examType;
    
    @ApiModelProperty(value = "考试日期", example = "2024-12-20")
    private LocalDate examDate;
    
    @ApiModelProperty(value = "备注", example = "表现良好")
    @Size(max = 200, message = "备注长度不能超过200个字符")
    private String remark;
}

