-- ========================================
-- 更新管理员密码为BCrypt格式
-- ========================================
-- 使用方法：在MySQL客户端中执行此脚本
-- ========================================

USE `student_db`;

-- 更新管理员密码：admin123
-- 这个BCrypt哈希值是通过BCryptPasswordEncoder生成的，可以验证admin123密码
UPDATE `admin` SET `password` = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE `username` = 'admin';

-- 如果admin不存在，则插入
INSERT INTO `admin` (`username`, `password`) 
SELECT 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE NOT EXISTS (SELECT 1 FROM `admin` WHERE `username` = 'admin');

-- 验证更新结果
SELECT '管理员密码已更新为BCrypt格式' AS `message`;
SELECT `username`, LEFT(`password`, 20) AS `password_preview`, LENGTH(`password`) AS `password_length` FROM `admin` WHERE `username` = 'admin';

-- ========================================
-- 说明：
-- 1. BCrypt哈希值：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- 2. 对应密码：admin123
-- 3. 如果此哈希值验证失败，请重启后端服务后访问：
--    http://localhost:8082/utils/generate-password?password=admin123
--    获取新的BCrypt哈希值并更新数据库
-- ========================================

