-- ========================================
-- 快速修复登录密码问题
-- ========================================
-- 
-- 重要：BCrypt哈希值每次生成都不同，需要动态生成
-- 
-- 方法1：使用UtilsController生成（推荐）
-- 1. 启动后端服务
-- 2. 访问：http://localhost:8082/utils/generate-password?password=admin123
-- 3. 复制返回的bcryptHash值
-- 4. 执行下面的SQL更新（替换哈希值）
-- 
-- 方法2：直接执行此脚本（使用示例哈希值，如果失败请使用方法1）
-- ========================================

USE `student_db`;

-- 删除旧数据
DELETE FROM `admin` WHERE `username` = 'admin';
DELETE FROM `student` WHERE `student_no` IN ('2024001001', '2024001002', '2024001003', '2024002001', '2024002002');

-- 插入BCrypt密码
-- 注意：下面的哈希值是示例值，如果验证失败，请通过UtilsController生成新的

-- 管理员密码：admin123
-- 请访问 http://localhost:8082/utils/generate-password?password=admin123 获取正确的哈希值
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- 学生密码：123456
-- 请访问 http://localhost:8082/utils/generate-password?password=123456 获取正确的哈希值
INSERT INTO `student` (`student_no`, `name`, `password`, `class_id`, `gender`, `age`, `phone`, `enrollment_date`) VALUES
('2024001001', '张三', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138001', '2024-09-01'),
('2024001002', '李四', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 19, '13800138002', '2024-09-01'),
('2024001003', '王五', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138003', '2024-09-01'),
('2024002001', '赵六', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 19, '13800138004', '2024-09-01'),
('2024002002', '钱七', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 18, '13800138005', '2024-09-01');

-- 验证
SELECT '密码已更新' AS status;
SELECT username, LEFT(password, 10) AS password_preview FROM admin WHERE username = 'admin';
SELECT COUNT(*) AS updated_students FROM student WHERE password LIKE '$2a$10$%';

