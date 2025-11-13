package com.student.management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.NoticeAddDTO;
import com.student.management.dto.NoticeUpdateDTO;
import com.student.management.entity.Notice;

import java.util.List;

/**
 * 通知公告服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface NoticeService {
    
    /**
     * 添加通知
     */
    Notice addNotice(NoticeAddDTO noticeAddDTO);
    
    /**
     * 删除通知（逻辑删除）
     */
    void deleteNotice(Integer id);
    
    /**
     * 更新通知
     */
    Notice updateNotice(NoticeUpdateDTO noticeUpdateDTO);
    
    /**
     * 根据ID查询通知
     */
    Notice getNoticeById(Integer id);
    
    /**
     * 查询通知列表（分页）
     */
    IPage<Notice> getNoticeList(Page<Notice> page, String type, String targetType);
    
    /**
     * 查询已发布的通知列表（学生端）
     */
    List<Notice> getPublishedNotices(String targetType);
    
    /**
     * 发布通知
     */
    void publishNotice(Integer id);
}

