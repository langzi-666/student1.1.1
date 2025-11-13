package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.student.management.dto.NoticeAddDTO;
import com.student.management.dto.NoticeUpdateDTO;
import com.student.management.entity.Notice;
import com.student.management.exception.BusinessException;
import com.student.management.mapper.NoticeMapper;
import com.student.management.service.NoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知公告服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class NoticeServiceImpl implements NoticeService {
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Notice addNotice(NoticeAddDTO noticeAddDTO) {
        Notice notice = new Notice();
        BeanUtils.copyProperties(noticeAddDTO, notice);
        
        if (notice.getType() == null || notice.getType().trim().isEmpty()) {
            notice.setType("普通");
        }
        if (notice.getTargetType() == null || notice.getTargetType().trim().isEmpty()) {
            notice.setTargetType("全部");
        }
        if (notice.getStatus() == null) {
            notice.setStatus(0); // 默认草稿
        }
        
        LocalDateTime now = LocalDateTime.now();
        notice.setCreateTime(now);
        notice.setUpdateTime(now);
        
        noticeMapper.insert(notice);
        log.info("添加通知成功: title={}", notice.getTitle());
        return notice;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Integer id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("通知不存在");
        }
        
        notice.setStatus(2); // 已删除
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
        
        log.info("删除通知成功: id={}, title={}", id, notice.getTitle());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Notice updateNotice(NoticeUpdateDTO noticeUpdateDTO) {
        Notice notice = noticeMapper.selectById(noticeUpdateDTO.getId());
        if (notice == null) {
            throw new BusinessException("通知不存在");
        }
        
        if (noticeUpdateDTO.getTitle() != null) {
            notice.setTitle(noticeUpdateDTO.getTitle());
        }
        if (noticeUpdateDTO.getContent() != null) {
            notice.setContent(noticeUpdateDTO.getContent());
        }
        if (noticeUpdateDTO.getType() != null) {
            notice.setType(noticeUpdateDTO.getType());
        }
        if (noticeUpdateDTO.getTargetType() != null) {
            notice.setTargetType(noticeUpdateDTO.getTargetType());
        }
        if (noticeUpdateDTO.getStatus() != null) {
            notice.setStatus(noticeUpdateDTO.getStatus());
        }
        
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
        
        log.info("更新通知成功: id={}, title={}", notice.getId(), notice.getTitle());
        return notice;
    }
    
    @Override
    public Notice getNoticeById(Integer id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("通知不存在");
        }
        return notice;
    }
    
    @Override
    public IPage<Notice> getNoticeList(Page<Notice> page, String type, String targetType) {
        QueryWrapper<Notice> queryWrapper = new QueryWrapper<>();
        
        queryWrapper.ne("status", 2); // 排除已删除的
        
        if (type != null && !type.trim().isEmpty()) {
            queryWrapper.eq("type", type.trim());
        }
        if (targetType != null && !targetType.trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.eq("target_type", targetType.trim())
                    .or().eq("target_type", "全部"));
        }
        
        queryWrapper.orderByDesc("publish_time", "create_time");
        
        return noticeMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public List<Notice> getPublishedNotices(String targetType) {
        QueryWrapper<Notice> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 已发布
        queryWrapper.and(wrapper -> wrapper.eq("target_type", targetType)
                .or().eq("target_type", "全部"));
        queryWrapper.orderByDesc("publish_time");
        return noticeMapper.selectList(queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishNotice(Integer id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("通知不存在");
        }
        
        notice.setStatus(1); // 发布
        notice.setPublishTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());
        noticeMapper.updateById(notice);
        
        log.info("发布通知成功: id={}, title={}", id, notice.getTitle());
    }
}

