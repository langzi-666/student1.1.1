package com.student.management.controller;

import com.student.management.entity.Notice;
import com.student.management.service.NoticeService;
import com.student.management.vo.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生端通知控制器
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/student/notices")
@Api(tags = "学生通知接口")
public class StudentNoticeController {
    
    @Autowired
    private NoticeService noticeService;
    
    @GetMapping
    @ApiOperation(value = "查询已发布的通知列表", notes = "学生查看所有已发布的通知")
    public ResultVO<List<Notice>> getPublishedNotices() {
        List<Notice> notices = noticeService.getPublishedNotices("学生");
        return ResultVO.success(notices);
    }
    
    @GetMapping("/{id}")
    @ApiOperation(value = "查询通知详情")
    public ResultVO<Notice> getNoticeById(@PathVariable Integer id) {
        Notice notice = noticeService.getNoticeById(id);
        return ResultVO.success(notice);
    }
}

