package com.student.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.management.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知公告Mapper接口
 * 
 * @author Student Management System
 * @version 1.0
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {
}

