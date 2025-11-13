-- ========================================
-- 学生管理系统数据库优化脚本
-- 用于优化数据库性能和索引
-- ========================================

USE `student_db`;

-- ========================================
-- 1. 索引优化（已包含在初始化脚本中，这里作为检查清单）
-- ========================================

-- 1.1 管理员表索引
-- PRIMARY KEY (`id`) - 主键索引
-- UNIQUE KEY `uk_admin_username` (`username`) - 用户名唯一索引
-- INDEX `idx_admin_create_time` (`create_time`) - 创建时间索引

-- 1.2 班级表索引
-- PRIMARY KEY (`id`) - 主键索引
-- UNIQUE KEY `uk_class_no` (`class_no`) - 班级编号唯一索引
-- INDEX `idx_class_grade` (`grade`) - 年级索引
-- INDEX `idx_class_major` (`major`) - 专业索引
-- INDEX `idx_class_status` (`status`) - 状态索引

-- 1.3 学生表索引
-- PRIMARY KEY (`id`) - 主键索引
-- UNIQUE KEY `uk_student_no` (`student_no`) - 学号唯一索引
-- INDEX `idx_student_class_id` (`class_id`) - 班级ID索引（外键）
-- INDEX `idx_student_name` (`name`) - 姓名索引
-- INDEX `idx_student_status` (`status`) - 状态索引

-- ========================================
-- 2. 复合索引优化（用于多条件查询）
-- ========================================

-- 2.1 学生表复合索引：status + class_id（用于查询某个班级的学生）
-- 如果经常需要按班级和状态查询学生，可以添加复合索引
-- CREATE INDEX `idx_student_class_status` ON `student` (`class_id`, `status`);

-- 2.2 学生表复合索引：status + name（用于按状态和姓名查询）
-- CREATE INDEX `idx_student_status_name` ON `student` (`status`, `name`);

-- 2.3 班级表复合索引：status + grade（用于按状态和年级查询）
-- CREATE INDEX `idx_class_status_grade` ON `class` (`status`, `grade`);

-- ========================================
-- 3. 慢查询优化配置
-- ========================================

-- 3.1 开启慢查询日志（需要在MySQL配置文件中设置）
-- 编辑 /etc/mysql/my.cnf 或 /etc/my.cnf，添加：
-- [mysqld]
-- slow_query_log = 1
-- slow_query_log_file = /var/log/mysql/slow-query.log
-- long_query_time = 2  # 超过2秒的查询记录

-- 3.2 检查慢查询日志
-- SHOW VARIABLES LIKE 'slow_query%';
-- SHOW VARIABLES LIKE 'long_query_time';

-- ========================================
-- 4. 表优化（定期执行）
-- ========================================

-- 4.1 优化表（释放未使用的空间）
-- OPTIMIZE TABLE `admin`;
-- OPTIMIZE TABLE `class`;
-- OPTIMIZE TABLE `student`;

-- 4.2 分析表（更新表的统计信息）
-- ANALYZE TABLE `admin`;
-- ANALYZE TABLE `class`;
-- ANALYZE TABLE `student`;

-- ========================================
-- 5. 查询优化建议
-- ========================================

-- 5.1 使用EXPLAIN分析查询计划
-- EXPLAIN SELECT * FROM `student` WHERE `class_id` = 1 AND `status` = 1;

-- 5.2 避免全表扫描
-- - 确保WHERE条件中的字段有索引
-- - 避免在WHERE子句中使用函数
-- - 避免使用LIKE '%xxx%'（前导模糊查询）

-- 5.3 分页查询优化
-- - 使用LIMIT进行分页
-- - 避免使用OFFSET过大（大数据量时考虑使用游标分页）

-- ========================================
-- 6. 数据库参数优化建议
-- ========================================

-- 编辑MySQL配置文件，建议调整以下参数：
-- [mysqld]
-- # 连接相关
-- max_connections = 200  # 最大连接数
-- max_connect_errors = 1000  # 最大连接错误数
-- 
-- # 缓存相关
-- key_buffer_size = 256M  # 索引缓存大小
-- query_cache_size = 64M  # 查询缓存大小（MySQL 8.0已移除）
-- innodb_buffer_pool_size = 1G  # InnoDB缓冲池大小
-- 
-- # 日志相关
-- slow_query_log = 1
-- slow_query_log_file = /var/log/mysql/slow-query.log
-- long_query_time = 2
-- 
-- # InnoDB相关
-- innodb_log_file_size = 256M
-- innodb_log_buffer_size = 16M
-- innodb_flush_log_at_trx_commit = 2

-- ========================================
-- 7. 监控和维护
-- ========================================

-- 7.1 查看表大小
-- SELECT 
--     table_name AS '表名',
--     ROUND(((data_length + index_length) / 1024 / 1024), 2) AS '大小(MB)'
-- FROM information_schema.tables
-- WHERE table_schema = 'student_db'
-- ORDER BY (data_length + index_length) DESC;

-- 7.2 查看索引使用情况
-- SHOW INDEX FROM `student`;
-- SHOW INDEX FROM `class`;
-- SHOW INDEX FROM `admin`;

-- 7.3 查看表状态
-- SHOW TABLE STATUS FROM `student_db`;

-- ========================================
-- 8. 性能测试查询
-- ========================================

-- 8.1 测试学生查询性能
-- EXPLAIN SELECT * FROM `student` WHERE `class_id` = 1 AND `status` = 1 LIMIT 10;

-- 8.2 测试班级查询性能
-- EXPLAIN SELECT * FROM `class` WHERE `status` = 1 AND `grade` = '2024级' LIMIT 10;

-- 8.3 测试关联查询性能
-- EXPLAIN SELECT s.*, c.class_name 
-- FROM `student` s 
-- LEFT JOIN `class` c ON s.class_id = c.id 
-- WHERE s.status = 1 
-- LIMIT 10;

-- ========================================
-- 注意事项
-- ========================================
-- 1. 索引不是越多越好，过多的索引会影响写入性能
-- 2. 定期分析慢查询日志，优化慢查询
-- 3. 根据实际业务场景调整索引策略
-- 4. 定期执行OPTIMIZE TABLE和ANALYZE TABLE
-- 5. 监控数据库性能指标，及时调整配置

