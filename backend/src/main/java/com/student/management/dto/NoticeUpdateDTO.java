package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 更新通知DTO
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "更新通知请求参数")
public class NoticeUpdateDTO {
    
    @ApiModelProperty(value = "通知ID", required = true, example = "1")
    @NotNull(message = "通知ID不能为空")
    private Integer id;
    
    @ApiModelProperty(value = "通知标题", example = "期末考试通知")
    @Size(max = 200, message = "通知标题长度不能超过200个字符")
    private String title;
    
    @ApiModelProperty(value = "通知内容", example = "本学期期末考试将于下月举行...")
    private String content;
    
    @ApiModelProperty(value = "通知类型", example = "重要", allowableValues = "普通,重要,紧急")
    @Size(max = 20, message = "通知类型长度不能超过20个字符")
    private String type;
    
    @ApiModelProperty(value = "目标类型", example = "全部", allowableValues = "全部,学生,管理员")
    @Size(max = 20, message = "目标类型长度不能超过20个字符")
    private String targetType;
    
    @ApiModelProperty(value = "状态", example = "1", allowableValues = "0,1,2", notes = "0-草稿，1-发布，2-已删除")
    private Integer status;
}

