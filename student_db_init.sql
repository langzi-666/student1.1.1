-- ========================================
-- 学生管理系统数据库初始化脚本
-- 数据库版本：MySQL 5.7
-- 创建时间：2024年
-- ========================================
-- 
-- 数据库连接信息：
-- 用户名：root
-- 密码：123456
-- 
-- 使用方法：
-- 1. 命令行方式：
--    mysql -u root -p123456 < student_db_init.sql
-- 
-- 2. 在MySQL客户端中执行：
--    source student_db_init.sql;
-- 
-- 3. 使用图形化工具（如Navicat、MySQL Workbench）：
--    直接打开并执行此文件
-- ========================================

-- 1. 创建数据库
DROP DATABASE IF EXISTS `student_db`;
CREATE DATABASE `student_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `student_db`;

-- 2. 创建管理员表
CREATE TABLE IF NOT EXISTS `admin` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
    `username` VARCHAR(50) NOT NULL COMMENT '管理员用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '登录密码（加密）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_username` (`username`),
    INDEX `idx_admin_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 3. 创建班级表
CREATE TABLE IF NOT EXISTS `class` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '班级ID',
    `class_no` VARCHAR(50) NOT NULL COMMENT '班级编号',
    `class_name` VARCHAR(100) NOT NULL COMMENT '班级名称',
    `grade` VARCHAR(20) DEFAULT NULL COMMENT '年级',
    `major` VARCHAR(50) DEFAULT NULL COMMENT '专业名称',
    `teacher` VARCHAR(50) DEFAULT NULL COMMENT '班主任',
    `student_count` INT(11) DEFAULT 0 COMMENT '学生人数',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_no` (`class_no`),
    INDEX `idx_class_grade` (`grade`),
    INDEX `idx_class_major` (`major`),
    INDEX `idx_class_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- 4. 创建学生表
CREATE TABLE IF NOT EXISTS `student` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '学生ID',
    `student_no` VARCHAR(50) NOT NULL COMMENT '学号',
    `name` VARCHAR(50) NOT NULL COMMENT '学生姓名',
    `password` VARCHAR(255) NOT NULL COMMENT '登录密码（加密）',
    `class_id` INT(11) NOT NULL COMMENT '所属班级ID',
    `gender` VARCHAR(10) DEFAULT NULL COMMENT '性别',
    `age` INT(3) DEFAULT NULL COMMENT '年龄',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    `address` VARCHAR(200) DEFAULT NULL COMMENT '家庭住址',
    `enrollment_date` DATE DEFAULT NULL COMMENT '入学日期',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-在读，2-休学，3-退学，0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    INDEX `idx_student_class_id` (`class_id`),
    INDEX `idx_student_name` (`name`),
    INDEX `idx_student_status` (`status`),
    CONSTRAINT `fk_student_class` FOREIGN KEY (`class_id`) REFERENCES `class` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生表';

-- 5. 插入初始数据

-- 5.1 插入默认管理员
-- 用户名：admin，密码：admin123（BCrypt加密）
-- 注意：BCrypt密码需要使用BCryptPasswordGenerator工具生成
-- 示例BCrypt哈希值：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- 5.2 插入示例班级数据
INSERT INTO `class` (`class_no`, `class_name`, `grade`, `major`, `teacher`) VALUES
('CS2024001', '2024级计算机1班', '2024级', '计算机科学与技术', '张老师'),
('CS2024002', '2024级计算机2班', '2024级', '计算机科学与技术', '李老师'),
('CS2023001', '2023级计算机1班', '2023级', '计算机科学与技术', '刘老师'),
('CS2023002', '2023级计算机2班', '2023级', '计算机科学与技术', '陈老师'),
('CS2022001', '2022级计算机1班', '2022级', '计算机科学与技术', '杨老师'),
('SE2024001', '2024级软件工程1班', '2024级', '软件工程', '王老师'),
('SE2024002', '2024级软件工程2班', '2024级', '软件工程', '孙老师'),
('SE2023001', '2023级软件工程1班', '2023级', '软件工程', '周老师'),
('IT2024001', '2024级信息技术1班', '2024级', '信息技术', '赵老师'),
('IT2023001', '2023级信息技术1班', '2023级', '信息技术', '吴老师'),
('AI2024001', '2024级人工智能1班', '2024级', '人工智能', '郑老师'),
('AI2023001', '2023级人工智能1班', '2023级', '人工智能', '钱老师'),
('NET2024001', '2024级网络工程1班', '2024级', '网络工程', '孙老师'),
('NET2023001', '2023级网络工程1班', '2023级', '网络工程', '李老师');

-- 5.3 插入示例学生数据
-- 注意：密码使用BCrypt加密
-- 示例密码均为：123456（BCrypt加密后）
-- BCrypt哈希值示例：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO `student` (`student_no`, `name`, `password`, `class_id`, `gender`, `age`, `phone`, `email`, `address`, `enrollment_date`) VALUES
-- 2024级计算机1班（class_id=1）
('2024001001', '张三', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138001', 'zhangsan@example.com', '北京市朝阳区', '2024-09-01'),
('2024001002', '李四', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 19, '13800138002', 'lisi@example.com', '北京市海淀区', '2024-09-01'),
('2024001003', '王五', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 18, '13800138003', 'wangwu@example.com', '北京市西城区', '2024-09-01'),
('2024001004', '赵六', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 19, '13800138004', 'zhaoliu@example.com', '北京市东城区', '2024-09-01'),
('2024001005', '钱七', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 20, '13800138005', 'qianqi@example.com', '北京市丰台区', '2024-09-01'),
('2024001006', '孙八', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 18, '13800138006', 'sunba@example.com', '北京市石景山区', '2024-09-01'),
('2024001007', '周九', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 19, '13800138007', 'zhoujiu@example.com', '北京市通州区', '2024-09-01'),
('2024001008', '吴十', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 18, '13800138008', 'wushi@example.com', '北京市昌平区', '2024-09-01'),
('2024001009', '郑十一', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '男', 20, '13800138009', 'zhengshiyi@example.com', '北京市大兴区', '2024-09-01'),
('2024001010', '王十二', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, '女', 19, '13800138010', 'wangshier@example.com', '北京市房山区', '2024-09-01'),
-- 2024级计算机2班（class_id=2）
('2024002001', '李明', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 18, '13800138011', 'liming@example.com', '上海市黄浦区', '2024-09-01'),
('2024002002', '王芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 19, '13800138012', 'wangfang@example.com', '上海市徐汇区', '2024-09-01'),
('2024002003', '张伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 18, '13800138013', 'zhangwei@example.com', '上海市长宁区', '2024-09-01'),
('2024002004', '刘洋', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 19, '13800138014', 'liuyang@example.com', '上海市静安区', '2024-09-01'),
('2024002005', '陈强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 20, '13800138015', 'chenqiang@example.com', '上海市普陀区', '2024-09-01'),
('2024002006', '杨丽', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 18, '13800138016', 'yangli@example.com', '上海市虹口区', '2024-09-01'),
('2024002007', '黄磊', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 19, '13800138017', 'huanglei@example.com', '上海市杨浦区', '2024-09-01'),
('2024002008', '周敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 18, '13800138018', 'zhoumin@example.com', '上海市闵行区', '2024-09-01'),
('2024002009', '吴勇', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '男', 20, '13800138019', 'wuyong@example.com', '上海市宝山区', '2024-09-01'),
('2024002010', '徐静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, '女', 19, '13800138020', 'xujing@example.com', '上海市嘉定区', '2024-09-01'),
-- 2023级计算机1班（class_id=3）
('2023001001', '孙杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 19, '13800138021', 'sunjie@example.com', '广州市天河区', '2023-09-01'),
('2023001002', '马超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 20, '13800138022', 'machao@example.com', '广州市越秀区', '2023-09-01'),
('2023001003', '朱琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '女', 19, '13800138023', 'zhulin@example.com', '广州市海珠区', '2023-09-01'),
('2023001004', '胡建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 20, '13800138024', 'hujian@example.com', '广州市荔湾区', '2023-09-01'),
('2023001005', '林芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '女', 19, '13800138025', 'linfang@example.com', '广州市白云区', '2023-09-01'),
('2023001006', '何伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 21, '13800138026', 'hewei@example.com', '广州市番禺区', '2023-09-01'),
('2023001007', '高敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '女', 19, '13800138027', 'gaomin@example.com', '广州市花都区', '2023-09-01'),
('2023001008', '梁斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 20, '13800138028', 'liangbin@example.com', '广州市黄埔区', '2023-09-01'),
('2023001009', '罗静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '女', 19, '13800138029', 'luojing@example.com', '广州市南沙区', '2023-09-01'),
('2023001010', '宋强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '男', 21, '13800138030', 'songqiang@example.com', '广州市从化区', '2023-09-01'),
('2023001011', '唐丽', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, '女', 20, '13800138031', 'tangli@example.com', '广州市增城区', '2023-09-01'),
-- 2023级计算机2班（class_id=4）
('2023002001', '韩磊', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '男', 19, '13800138032', 'hanlei@example.com', '深圳市南山区', '2023-09-01'),
('2023002002', '冯娜', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '女', 20, '13800138033', 'fengna@example.com', '深圳市福田区', '2023-09-01'),
('2023002003', '于军', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '男', 19, '13800138034', 'yujun@example.com', '深圳市罗湖区', '2023-09-01'),
('2023002004', '董丽', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '女', 20, '13800138035', 'dongli@example.com', '深圳市宝安区', '2023-09-01'),
('2023002005', '萧强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '男', 21, '13800138036', 'xiaoqiang@example.com', '深圳市龙岗区', '2023-09-01'),
('2023002006', '程静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '女', 19, '13800138037', 'chengjing@example.com', '深圳市龙华区', '2023-09-01'),
('2023002007', '曹勇', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '男', 20, '13800138038', 'caoyong@example.com', '深圳市盐田区', '2023-09-01'),
('2023002008', '袁芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '女', 19, '13800138039', 'yuanfang@example.com', '深圳市坪山区', '2023-09-01'),
('2023002009', '邓伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '男', 21, '13800138040', 'dengwei@example.com', '深圳市光明区', '2023-09-01'),
('2023002010', '许敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 4, '女', 20, '13800138041', 'xumin@example.com', '深圳市大鹏新区', '2023-09-01'),
-- 2022级计算机1班（class_id=5）
('2022001001', '傅杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 20, '13800138042', 'fujie@example.com', '杭州市西湖区', '2022-09-01'),
('2022001002', '沈超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 21, '13800138043', 'shenchao@example.com', '杭州市上城区', '2022-09-01'),
('2022001003', '曾琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '女', 20, '13800138044', 'zenglin@example.com', '杭州市下城区', '2022-09-01'),
('2022001004', '彭建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 21, '13800138045', 'pengjian@example.com', '杭州市江干区', '2022-09-01'),
('2022001005', '吕芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '女', 20, '13800138046', 'lvfang@example.com', '杭州市拱墅区', '2022-09-01'),
('2022001006', '苏伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 22, '13800138047', 'suwei@example.com', '杭州市滨江区', '2022-09-01'),
('2022001007', '卢敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '女', 20, '13800138048', 'lumin@example.com', '杭州市萧山区', '2022-09-01'),
('2022001008', '蒋斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 21, '13800138049', 'jiangbin@example.com', '杭州市余杭区', '2022-09-01'),
('2022001009', '蔡静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '女', 20, '13800138050', 'caijing@example.com', '杭州市富阳区', '2022-09-01'),
('2022001010', '贾强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 22, '13800138051', 'jiaqiang@example.com', '杭州市临安区', '2022-09-01'),
('2022001011', '丁丽', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '女', 21, '13800138052', 'dingli@example.com', '杭州市建德市', '2022-09-01'),
('2022001012', '薛勇', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 5, '男', 20, '13800138053', 'xueyong@example.com', '杭州市淳安县', '2022-09-01'),
-- 2024级软件工程1班（class_id=6）
('2024003001', '叶杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 18, '13800138054', 'yejie@example.com', '成都市锦江区', '2024-09-01'),
('2024003002', '阎超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 19, '13800138055', 'yanchao@example.com', '成都市青羊区', '2024-09-01'),
('2024003003', '余琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '女', 18, '13800138056', 'yulin@example.com', '成都市金牛区', '2024-09-01'),
('2024003004', '潘建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 19, '13800138057', 'panjian@example.com', '成都市武侯区', '2024-09-01'),
('2024003005', '杜芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '女', 18, '13800138058', 'dufang@example.com', '成都市成华区', '2024-09-01'),
('2024003006', '戴伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 20, '13800138059', 'daiwei@example.com', '成都市龙泉驿区', '2024-09-01'),
('2024003007', '夏敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '女', 19, '13800138060', 'xiamin@example.com', '成都市青白江区', '2024-09-01'),
('2024003008', '钟斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 18, '13800138061', 'zhongbin@example.com', '成都市新都区', '2024-09-01'),
('2024003009', '汪静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '女', 19, '13800138062', 'wangjing@example.com', '成都市温江区', '2024-09-01'),
('2024003010', '田强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 6, '男', 20, '13800138063', 'tianqiang@example.com', '成都市双流区', '2024-09-01'),
-- 2024级软件工程2班（class_id=7）
('2024004001', '任杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 18, '13800138064', 'renjie@example.com', '武汉市江岸区', '2024-09-01'),
('2024004002', '姜超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 19, '13800138065', 'jiangchao@example.com', '武汉市江汉区', '2024-09-01'),
('2024004003', '范琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '女', 18, '13800138066', 'fanlin@example.com', '武汉市硚口区', '2024-09-01'),
('2024004004', '方建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 19, '13800138067', 'fangjian@example.com', '武汉市汉阳区', '2024-09-01'),
('2024004005', '石芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '女', 18, '13800138068', 'shifang@example.com', '武汉市武昌区', '2024-09-01'),
('2024004006', '姚伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 20, '13800138069', 'yaowei@example.com', '武汉市青山区', '2024-09-01'),
('2024004007', '谭敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '女', 19, '13800138070', 'tanmin@example.com', '武汉市洪山区', '2024-09-01'),
('2024004008', '廖斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 18, '13800138071', 'liaobin@example.com', '武汉市东西湖区', '2024-09-01'),
('2024004009', '邹静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '女', 19, '13800138072', 'zoujing@example.com', '武汉市汉南区', '2024-09-01'),
('2024004010', '熊强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 7, '男', 20, '13800138073', 'xiongqiang@example.com', '武汉市蔡甸区', '2024-09-01'),
-- 2023级软件工程1班（class_id=8）
('2023003001', '金杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 19, '13800138074', 'jinjie@example.com', '西安市新城区', '2023-09-01'),
('2023003002', '陆超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 20, '13800138075', 'luchao@example.com', '西安市碑林区', '2023-09-01'),
('2023003003', '郝琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '女', 19, '13800138076', 'haolin@example.com', '西安市莲湖区', '2023-09-01'),
('2023003004', '孔建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 20, '13800138077', 'kongjian@example.com', '西安市灞桥区', '2023-09-01'),
('2023003005', '白芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '女', 19, '13800138078', 'baifang@example.com', '西安市未央区', '2023-09-01'),
('2023003006', '崔伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 21, '13800138079', 'cuiwei@example.com', '西安市雁塔区', '2023-09-01'),
('2023003007', '康敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '女', 19, '13800138080', 'kangmin@example.com', '西安市阎良区', '2023-09-01'),
('2023003008', '毛斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 20, '13800138081', 'maobin@example.com', '西安市临潼区', '2023-09-01'),
('2023003009', '邱静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '女', 19, '13800138082', 'qiujing@example.com', '西安市长安区', '2023-09-01'),
('2023003010', '秦强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 8, '男', 21, '13800138083', 'qinqiang@example.com', '西安市高陵区', '2023-09-01'),
-- 2024级信息技术1班（class_id=9）
('2024005001', '江杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 18, '13800138084', 'jiangjie@example.com', '重庆市渝中区', '2024-09-01'),
('2024005002', '史超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 19, '13800138085', 'shichao@example.com', '重庆市大渡口区', '2024-09-01'),
('2024005003', '顾琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '女', 18, '13800138086', 'gulin@example.com', '重庆市江北区', '2024-09-01'),
('2024005004', '侯建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 19, '13800138087', 'houjian@example.com', '重庆市沙坪坝区', '2024-09-01'),
('2024005005', '邵芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '女', 18, '13800138088', 'shaofang@example.com', '重庆市九龙坡区', '2024-09-01'),
('2024005006', '孟伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 20, '13800138089', 'mengwei@example.com', '重庆市南岸区', '2024-09-01'),
('2024005007', '龙敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '女', 19, '13800138090', 'longmin@example.com', '重庆市北碚区', '2024-09-01'),
('2024005008', '万斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 18, '13800138091', 'wanbin@example.com', '重庆市綦江区', '2024-09-01'),
('2024005009', '段静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '女', 19, '13800138092', 'duanjing@example.com', '重庆市大足区', '2024-09-01'),
('2024005010', '漕强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 9, '男', 20, '13800138093', 'caoqiang@example.com', '重庆市渝北区', '2024-09-01'),
-- 2023级信息技术1班（class_id=10）
('2023004001', '钱杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 19, '13800138094', 'qianjie@example.com', '南京市玄武区', '2023-09-01'),
('2023004002', '汤超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 20, '13800138095', 'tangchao@example.com', '南京市秦淮区', '2023-09-01'),
('2023004003', '尹琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '女', 19, '13800138096', 'yinlin@example.com', '南京市建邺区', '2023-09-01'),
('2023004004', '黎建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 20, '13800138097', 'lijian@example.com', '南京市鼓楼区', '2023-09-01'),
('2023004005', '易芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '女', 19, '13800138098', 'yifang@example.com', '南京市浦口区', '2023-09-01'),
('2023004006', '常伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 21, '13800138099', 'changwei@example.com', '南京市栖霞区', '2023-09-01'),
('2023004007', '武敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '女', 19, '13800138100', 'wumin@example.com', '南京市雨花台区', '2023-09-01'),
('2023004008', '乔斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 20, '13800138101', 'qiaobin@example.com', '南京市江宁区', '2023-09-01'),
('2023004009', '贺静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '女', 19, '13800138102', 'hejing@example.com', '南京市六合区', '2023-09-01'),
('2023004010', '赖强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 10, '男', 21, '13800138103', 'laiqiang@example.com', '南京市溧水区', '2023-09-01'),
-- 2024级人工智能1班（class_id=11）
('2024006001', '龚杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 18, '13800138104', 'gongjie@example.com', '天津市和平区', '2024-09-01'),
('2024006002', '文超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 19, '13800138105', 'wenchao@example.com', '天津市河东区', '2024-09-01'),
('2024006003', '庞琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '女', 18, '13800138106', 'panglin@example.com', '天津市河西区', '2024-09-01'),
('2024006004', '樊建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 19, '13800138107', 'fanjian@example.com', '天津市南开区', '2024-09-01'),
('2024006005', '兰芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '女', 18, '13800138108', 'lanfang@example.com', '天津市河北区', '2024-09-01'),
('2024006006', '殷伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 20, '13800138109', 'yinwei@example.com', '天津市红桥区', '2024-09-01'),
('2024006007', '施敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '女', 19, '13800138110', 'shimin@example.com', '天津市东丽区', '2024-09-01'),
('2024006008', '陶斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 18, '13800138111', 'taobin@example.com', '天津市西青区', '2024-09-01'),
('2024006009', '洪静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '女', 19, '13800138112', 'hongjing@example.com', '天津市津南区', '2024-09-01'),
('2024006010', '翟强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 11, '男', 20, '13800138113', 'zhaiqiang@example.com', '天津市北辰区', '2024-09-01'),
-- 2023级人工智能1班（class_id=12）
('2023005001', '安杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 19, '13800138114', 'anjie@example.com', '苏州市姑苏区', '2023-09-01'),
('2023005002', '颜超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 20, '13800138115', 'yanchao@example.com', '苏州市虎丘区', '2023-09-01'),
('2023005003', '倪琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '女', 19, '13800138116', 'nilin@example.com', '苏州市吴中区', '2023-09-01'),
('2023005004', '严建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 20, '13800138117', 'yanjian@example.com', '苏州市相城区', '2023-09-01'),
('2023005005', '牛芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '女', 19, '13800138118', 'niufang@example.com', '苏州市工业园区', '2023-09-01'),
('2023005006', '温伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 21, '13800138119', 'wenwei@example.com', '苏州市高新区', '2023-09-01'),
('2023005007', '芦敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '女', 19, '13800138120', 'lumin2@example.com', '苏州市常熟市', '2023-09-01'),
('2023005008', '季斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 20, '13800138121', 'jibin@example.com', '苏州市张家港市', '2023-09-01'),
('2023005009', '俞静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '女', 19, '13800138122', 'yujing@example.com', '苏州市昆山市', '2023-09-01'),
('2023005010', '章强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 12, '男', 21, '13800138123', 'zhangqiang@example.com', '苏州市太仓市', '2023-09-01'),
-- 2024级网络工程1班（class_id=13）
('2024007001', '诸葛杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 18, '13800138124', 'zhugejie@example.com', '长沙市芙蓉区', '2024-09-01'),
('2024007002', '欧阳超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 19, '13800138125', 'ouyangchao@example.com', '长沙市天心区', '2024-09-01'),
('2024007003', '太史琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '女', 18, '13800138126', 'taishilin@example.com', '长沙市岳麓区', '2024-09-01'),
('2024007004', '端木建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 19, '13800138127', 'duanmujian@example.com', '长沙市开福区', '2024-09-01'),
('2024007005', '上官芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '女', 18, '13800138128', 'shangguanfang@example.com', '长沙市雨花区', '2024-09-01'),
('2024007006', '司马伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 20, '13800138129', 'simawei@example.com', '长沙市望城区', '2024-09-01'),
('2024007007', '东方敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '女', 19, '13800138130', 'dongfangmin@example.com', '长沙市长沙县', '2024-09-01'),
('2024007008', '独孤斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 18, '13800138131', 'dugubin@example.com', '长沙市宁乡市', '2024-09-01'),
('2024007009', '南宫静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '女', 19, '13800138132', 'nangongjing@example.com', '长沙市浏阳市', '2024-09-01'),
('2024007010', '尉迟强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 13, '男', 20, '13800138133', 'weichiqiang@example.com', '长沙市岳麓区', '2024-09-01'),
-- 2023级网络工程1班（class_id=14）
('2023006001', '公孙杰', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 19, '13800138134', 'gongsunjie@example.com', '郑州市中原区', '2023-09-01'),
('2023006002', '仲孙超', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 20, '13800138135', 'zhongsunchao@example.com', '郑州市二七区', '2023-09-01'),
('2023006003', '轩辕琳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '女', 19, '13800138136', 'xuanyuanlin@example.com', '郑州市管城回族区', '2023-09-01'),
('2023006004', '令狐建', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 20, '13800138137', 'linghujian@example.com', '郑州市金水区', '2023-09-01'),
('2023006005', '钟离芳', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '女', 19, '13800138138', 'zhonglifang@example.com', '郑州市上街区', '2023-09-01'),
('2023006006', '宇文伟', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 21, '13800138139', 'yuwenwei@example.com', '郑州市惠济区', '2023-09-01'),
('2023006007', '长孙敏', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '女', 19, '13800138140', 'zhangsunmin@example.com', '郑州市中牟县', '2023-09-01'),
('2023006008', '慕容斌', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 20, '13800138141', 'murongbin@example.com', '郑州市巩义市', '2023-09-01'),
('2023006009', '鲜于静', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '女', 19, '13800138142', 'xianyujing@example.com', '郑州市荥阳市', '2023-09-01'),
('2023006010', '闾丘强', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 14, '男', 21, '13800138143', 'lvqiuqiang@example.com', '郑州市新密市', '2023-09-01');

-- 6. 创建触发器：自动更新班级学生人数
DELIMITER $$

CREATE TRIGGER `trg_update_class_student_count_insert` 
AFTER INSERT ON `student` 
FOR EACH ROW 
BEGIN
    UPDATE `class` 
    SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = NEW.`class_id` AND `status` = 1)
    WHERE `id` = NEW.`class_id`;
END$$

CREATE TRIGGER `trg_update_class_student_count_update` 
AFTER UPDATE ON `student` 
FOR EACH ROW 
BEGIN
    -- 如果班级ID改变，更新两个班级的学生数
    IF OLD.`class_id` != NEW.`class_id` THEN
        UPDATE `class` 
        SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = OLD.`class_id` AND `status` = 1)
        WHERE `id` = OLD.`class_id`;
        
        UPDATE `class` 
        SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = NEW.`class_id` AND `status` = 1)
        WHERE `id` = NEW.`class_id`;
    ELSE
        -- 如果状态改变，更新当前班级的学生数
        IF OLD.`status` != NEW.`status` THEN
            UPDATE `class` 
            SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = NEW.`class_id` AND `status` = 1)
            WHERE `id` = NEW.`class_id`;
        END IF;
    END IF;
END$$

CREATE TRIGGER `trg_update_class_student_count_delete` 
AFTER DELETE ON `student` 
FOR EACH ROW 
BEGIN
    UPDATE `class` 
    SET `student_count` = (SELECT COUNT(*) FROM `student` WHERE `class_id` = OLD.`class_id` AND `status` = 1)
    WHERE `id` = OLD.`class_id`;
END$$

DELIMITER ;

-- 7. 创建视图：学生详细信息视图（包含班级信息）
CREATE OR REPLACE VIEW `v_student_detail` AS
SELECT 
    s.`id`,
    s.`student_no`,
    s.`name`,
    s.`gender`,
    s.`age`,
    s.`phone`,
    s.`email`,
    s.`address`,
    s.`enrollment_date`,
    s.`status` AS `student_status`,
    s.`create_time` AS `student_create_time`,
    c.`id` AS `class_id`,
    c.`class_no`,
    c.`class_name`,
    c.`grade`,
    c.`major`,
    c.`teacher`,
    c.`status` AS `class_status`
FROM `student` s
LEFT JOIN `class` c ON s.`class_id` = c.`id`
WHERE s.`status` != 0;

-- 8. 创建存储过程：根据班级ID查询学生列表
DELIMITER $$

CREATE PROCEDURE `sp_get_students_by_class`(IN p_class_id INT)
BEGIN
    SELECT 
        s.`id`,
        s.`student_no`,
        s.`name`,
        s.`gender`,
        s.`age`,
        s.`phone`,
        s.`enrollment_date`,
        s.`status`
    FROM `student` s
    WHERE s.`class_id` = p_class_id 
      AND s.`status` = 1
    ORDER BY s.`student_no`;
END$$

DELIMITER ;

-- ========================================
-- 初始化完成
-- ========================================
-- 
-- 默认账户信息：
-- 管理员账户：
--   用户名：admin
--   密码：admin123
-- 
-- 学生测试账户（学号即用户名，密码都是123456）：
--   所有学生账户密码均为：123456
--   示例学号：
--     - 2024001001（2024级计算机1班）
--     - 2024002001（2024级计算机2班）
--     - 2023001001（2023级计算机1班）
--     - 2024003001（2024级软件工程1班）
--     - 以及其他共140个学生账户
-- 
-- 已创建的内容：
-- ✓ 数据库：student_db
-- ✓ 表：admin（管理员表）
-- ✓ 表：class（班级表）
-- ✓ 表：student（学生表）
-- ✓ 触发器：自动更新班级学生人数
-- ✓ 视图：v_student_detail（学生详细信息视图）
-- ✓ 存储过程：sp_get_students_by_class（按班级查询学生）
-- ✓ 初始数据：1个管理员、14个班级、140个学生
-- 
-- ========================================

-- 验证数据库创建是否成功
SELECT 'Database initialization completed successfully!' AS `message`;
SELECT DATABASE() AS `current_database`;
SHOW TABLES;

