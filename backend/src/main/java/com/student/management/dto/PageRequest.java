package com.student.management.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 分页请求参数DTO
 * 统一的分页请求参数，用于所有需要分页的接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "分页请求参数")
public class PageRequest {
    
    /**
     * 页码（从1开始）
     */
    @ApiModelProperty(value = "页码", example = "1", notes = "从1开始，默认值为1")
    private Integer pageNum = 1;
    
    /**
     * 每页数量
     */
    @ApiModelProperty(value = "每页数量", example = "10", notes = "默认值为10，最大值为100")
    private Integer pageSize = 10;
    
    /**
     * 验证分页参数
     * 如果参数不合法，设置默认值
     */
    public void validate() {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100; // 限制最大每页数量
        }
    }
}

