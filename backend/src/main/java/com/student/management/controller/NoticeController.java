package com.student.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.NoticeAddDTO;
import com.student.management.dto.NoticeUpdateDTO;
import com.student.management.entity.Notice;
import com.student.management.service.NoticeService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知公告管理控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/admin/notices")
@Api(tags = "通知公告管理接口")
public class NoticeController {
    
    @Autowired
    private NoticeService noticeService;
    
    @GetMapping
    @ApiOperation(value = "查询通知列表", notes = "支持按类型、目标类型查询，支持分页")
    public ResultVO<IPage<Notice>> getNoticeList(
            @ApiParam(value = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "通知类型（可选）") @RequestParam(required = false) String type,
            @ApiParam(value = "目标类型（可选）") @RequestParam(required = false) String targetType) {
        
        Page<Notice> page = new Page<>(pageNum, pageSize);
        IPage<Notice> result = noticeService.getNoticeList(page, type, targetType);
        return ResultVO.success(result);
    }
    
    @GetMapping("/{id}")
    @ApiOperation(value = "查询通知详情")
    public ResultVO<Notice> getNoticeById(@ApiParam(value = "通知ID", required = true) @PathVariable Integer id) {
        Notice notice = noticeService.getNoticeById(id);
        return ResultVO.success(notice);
    }
    
    @PostMapping
    @ApiOperation(value = "添加通知")
    public ResultVO<Notice> addNotice(@ApiParam(value = "通知信息", required = true) @Validated @RequestBody NoticeAddDTO noticeAddDTO) {
        Notice notice = noticeService.addNotice(noticeAddDTO);
        return ResultVO.success(notice);
    }
    
    @PutMapping("/{id}")
    @ApiOperation(value = "修改通知")
    public ResultVO<Notice> updateNotice(
            @ApiParam(value = "通知ID", required = true) @PathVariable Integer id,
            @ApiParam(value = "通知信息", required = true) @Validated @RequestBody NoticeUpdateDTO noticeUpdateDTO) {
        noticeUpdateDTO.setId(id);
        Notice notice = noticeService.updateNotice(noticeUpdateDTO);
        return ResultVO.success(notice);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除通知")
    public ResultVO<Object> deleteNotice(@ApiParam(value = "通知ID", required = true) @PathVariable Integer id) {
        noticeService.deleteNotice(id);
        return ResultVO.success("删除成功");
    }
    
    @PutMapping("/{id}/publish")
    @ApiOperation(value = "发布通知")
    public ResultVO<Object> publishNotice(@ApiParam(value = "通知ID", required = true) @PathVariable Integer id) {
        noticeService.publishNotice(id);
        return ResultVO.success("发布成功");
    }
}

