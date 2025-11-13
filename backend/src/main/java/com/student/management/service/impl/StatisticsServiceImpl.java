package com.student.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.student.management.entity.ClassEntity;
import com.student.management.entity.Course;
import com.student.management.entity.Notice;
import com.student.management.entity.Student;
import com.student.management.mapper.ClassMapper;
import com.student.management.mapper.CourseMapper;
import com.student.management.mapper.NoticeMapper;
import com.student.management.mapper.StudentMapper;
import com.student.management.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计服务实现类
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    @Autowired
    private StudentMapper studentMapper;
    
    @Autowired
    private ClassMapper classMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 学生总数（在读）
        QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
        studentWrapper.eq("status", 1);
        Long studentCount = studentMapper.selectCount(studentWrapper);
        statistics.put("studentCount", studentCount);
        
        // 班级总数（正常）
        QueryWrapper<ClassEntity> classWrapper = new QueryWrapper<>();
        classWrapper.eq("status", 1);
        Long classCount = classMapper.selectCount(classWrapper);
        statistics.put("classCount", classCount);
        
        // 课程总数（正常）
        QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("status", 1);
        Long courseCount = courseMapper.selectCount(courseWrapper);
        statistics.put("courseCount", courseCount);
        
        // 已发布通知总数
        QueryWrapper<Notice> noticeWrapper = new QueryWrapper<>();
        noticeWrapper.eq("status", 1);
        Long noticeCount = noticeMapper.selectCount(noticeWrapper);
        statistics.put("noticeCount", noticeCount);
        
        return statistics;
    }
}

