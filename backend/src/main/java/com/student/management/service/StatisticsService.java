package com.student.management.service;

import java.util.Map;

/**
 * 数据统计服务接口
 * 
 * @author Student Management System
 * @version 1.0
 */
public interface StatisticsService {
    
    /**
     * 获取统计数据
     */
    Map<String, Object> getStatistics();
}

