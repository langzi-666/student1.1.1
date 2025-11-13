-- ========================================
-- 密码更新脚本：将BCrypt密码更新为纯文本密码
-- 执行时机：在代码改为纯文本密码后执行此脚本
-- ========================================
-- 
-- 说明：
-- 此脚本将数据库中的BCrypt加密密码更新为纯文本密码
-- 修改后的代码使用纯文本密码比较，不再进行加密
-- 
-- 使用方法：
-- 在MySQL客户端中执行：source update_password_to_plaintext.sql;
-- ========================================

USE `student_db`;

-- 更新管理员密码为纯文本：admin123
UPDATE `admin` SET `password` = 'admin123' WHERE `username` = 'admin';

-- 如果admin不存在，则插入
INSERT INTO `admin` (`username`, `password`) 
SELECT 'admin', 'admin123'
WHERE NOT EXISTS (SELECT 1 FROM `admin` WHERE `username` = 'admin');

-- 更新学生密码为纯文本：123456（所有学生的默认密码）
UPDATE `student` SET `password` = '123456' WHERE `status` = 1;

-- 验证更新结果
SELECT '密码已更新为纯文本格式' AS `message`;
SELECT `username`, `password` FROM `admin` WHERE `username` = 'admin';
SELECT `student_no`, `password` FROM `student` LIMIT 5;

-- ========================================
-- 重要提示：
-- 1. 现在密码以纯文本存储，不再加密
-- 2. 管理员默认密码：admin123
-- 3. 学生默认密码：123456
-- 4. 登录时直接使用原始密码进行字符串比较
-- ========================================

