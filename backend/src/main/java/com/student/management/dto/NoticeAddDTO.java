package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 添加通知DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "添加通知请求参数")
public class NoticeAddDTO {
    
    @ApiModelProperty(value = "通知标题", required = true, example = "期末考试通知")
    @NotBlank(message = "通知标题不能为空")
    @Size(max = 200, message = "通知标题长度不能超过200个字符")
    private String title;
    
    @ApiModelProperty(value = "通知内容", required = true, example = "本学期期末考试将于下月举行...")
    @NotBlank(message = "通知内容不能为空")
    private String content;
    
    @ApiModelProperty(value = "通知类型", example = "重要", allowableValues = "普通,重要,紧急")
    @Size(max = 20, message = "通知类型长度不能超过20个字符")
    private String type;
    
    @ApiModelProperty(value = "发布人", example = "admin")
    @Size(max = 50, message = "发布人长度不能超过50个字符")
    private String publisher;
    
    @ApiModelProperty(value = "目标类型", example = "全部", allowableValues = "全部,学生,管理员")
    @Size(max = 20, message = "目标类型长度不能超过20个字符")
    private String targetType;
}

