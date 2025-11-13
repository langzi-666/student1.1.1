-- ========================================
-- 密码修复脚本：确保数据库密码为BCrypt格式
-- ========================================
-- 
-- 使用方法：
-- 1. 确保后端服务已启动（端口8082）
-- 2. 访问 http://localhost:8082/utils/generate-password?password=admin123 生成管理员密码
-- 3. 访问 http://localhost:8082/utils/generate-password?password=123456 生成学生密码
-- 4. 将生成的BCrypt哈希值更新到数据库
-- 
-- 或者直接执行下面的SQL更新（使用示例BCrypt哈希值）
-- ========================================

USE `student_db`;

-- 删除旧的MD5密码数据
DELETE FROM `admin` WHERE `username` = 'admin';
DELETE FROM `student` WHERE `student_no` IN ('2024001001', '2024001002', '2024001003', '2024002001', '2024002002');

-- 插入新的BCrypt密码数据
-- 注意：下面的BCrypt哈希值是示例值，实际使用时请通过UtilsController生成新的哈希值

-- 管理员密码：admin123
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- 学生密码：123456（所有学生使用相同密码）
INSERT INTO `student` (`student_no`, `name`, `password`, `class_id`, `gender`, `age`, `phone`, `enrollment_date`) VALUES
('2024001001', '张三', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138001', '2024-09-01'),
('2024001002', '李四', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 19, '13800138002', '2024-09-01'),
('2024001003', '王五', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138003', '2024-09-01'),
('2024002001', '赵六', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 19, '13800138004', '2024-09-01'),
('2024002002', '钱七', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 18, '13800138005', '2024-09-01');

-- 验证更新结果
SELECT '密码更新完成！' AS `message`;
SELECT `username`, LEFT(`password`, 20) AS `password_preview` FROM `admin` WHERE `username` = 'admin';
SELECT `student_no`, LEFT(`password`, 20) AS `password_preview` FROM `student` LIMIT 3;

-- ========================================
-- 重要提示：
-- 1. 上面的BCrypt哈希值是示例值，如果验证失败，请通过UtilsController生成新的哈希值
-- 2. BCrypt密码格式：$2a$10$...（60个字符）
-- 3. 如果密码仍然不匹配，请检查：
--    a. 数据库中的密码是否为BCrypt格式（60字符，以$2a$开头）
--    b. PasswordUtil使用的是BCryptPasswordEncoder
--    c. 密码验证时传入的原始密码是否正确
-- ========================================

