package com.student.management.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 分页响应结果VO
 * 统一的分页响应结果，用于所有分页查询接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
@ApiModel(description = "分页响应结果")
public class PageResponse<T> {
    
    /**
     * 数据列表
     */
    @ApiModelProperty(value = "数据列表")
    private List<T> records;
    
    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数", example = "100")
    private Long total;
    
    /**
     * 当前页码
     */
    @ApiModelProperty(value = "当前页码", example = "1")
    private Long current;
    
    /**
     * 每页数量
     */
    @ApiModelProperty(value = "每页数量", example = "10")
    private Long size;
    
    /**
     * 总页数
     */
    @ApiModelProperty(value = "总页数", example = "10")
    private Long pages;
    
    /**
     * 是否有上一页
     */
    @ApiModelProperty(value = "是否有上一页", example = "false")
    private Boolean hasPrevious;
    
    /**
     * 是否有下一页
     */
    @ApiModelProperty(value = "是否有下一页", example = "true")
    private Boolean hasNext;
    
    /**
     * 从MyBatis Plus的IPage对象创建PageResponse
     * 
     * @param page MyBatis Plus的分页对象
     * @param <T> 数据类型
     * @return PageResponse对象
     */
    public static <T> PageResponse<T> of(com.baomidou.mybatisplus.core.metadata.IPage<T> page) {
        PageResponse<T> response = new PageResponse<>();
        response.setRecords(page.getRecords());
        response.setTotal(page.getTotal());
        response.setCurrent(page.getCurrent());
        response.setSize(page.getSize());
        response.setPages(page.getPages());
        response.setHasPrevious(page.getCurrent() > 1);
        response.setHasNext(page.getCurrent() < page.getPages());
        return response;
    }
}

