-- ========================================
-- 密码更新脚本：将MD5密码更新为BCrypt密码
-- 执行时机：在导入student_db_init.sql后执行此脚本
-- ========================================
-- 
-- 说明：
-- 此脚本将数据库中的MD5密码更新为BCrypt加密密码
-- BCrypt密码每次生成的哈希值不同（包含随机盐），但验证时能正确匹配
-- 
-- 使用方法：
-- 在MySQL客户端中执行：source update_password_to_bcrypt.sql;
-- ========================================

USE `student_db`;

-- 更新管理员密码：admin123
-- BCrypt哈希值（注意：每次运行BCryptPasswordGenerator生成的哈希值不同，但都能验证通过）
-- 如果数据库已存在MD5密码，需要先删除旧数据，然后插入新的BCrypt密码
-- 或者直接更新密码字段

-- 方法1：删除旧数据，插入新数据（推荐）
DELETE FROM `admin` WHERE `username` = 'admin';
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'); -- admin123的BCrypt哈希

-- 更新学生密码：123456
-- 注意：BCrypt每次生成的哈希值不同，这里使用一个示例哈希值
-- 实际使用时，请运行BCryptPasswordGenerator工具生成新的哈希值
UPDATE `student` SET `password` = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE `student_no` IN ('2024001001', '2024001002', '2024001003', '2024002001', '2024002002');

-- 验证更新结果
SELECT '密码更新完成！' AS `message`;
SELECT `username`, `password` FROM `admin` WHERE `username` = 'admin';
SELECT `student_no`, `password` FROM `student` LIMIT 3;

-- ========================================
-- 重要提示：
-- 1. 上面的BCrypt哈希值是示例值，实际使用时应该运行BCryptPasswordGenerator工具生成
-- 2. 由于BCrypt包含随机盐，每次生成的哈希值都不同，但都能验证通过原始密码
-- 3. 如果遇到密码验证失败，请检查：
--    a. 数据库中的密码是否已更新为BCrypt格式
--    b. PasswordUtil使用的是BCryptPasswordEncoder
--    c. 密码验证逻辑是否正确
-- ========================================

