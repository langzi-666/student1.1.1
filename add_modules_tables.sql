-- ========================================
-- 新增模块数据库表结构
-- 课程管理、成绩管理、通知公告模块
-- ========================================

USE `student_db`;

-- 1. 创建课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    `course_no` VARCHAR(50) NOT NULL COMMENT '课程编号',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `teacher` VARCHAR(50) DEFAULT NULL COMMENT '授课教师',
    `credit` DECIMAL(3,1) DEFAULT 0.0 COMMENT '学分',
    `class_hours` INT(11) DEFAULT 0 COMMENT '学时',
    `semester` VARCHAR(20) DEFAULT NULL COMMENT '学期（如：2024-2025学年第一学期）',
    `description` TEXT COMMENT '课程描述',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_no` (`course_no`),
    INDEX `idx_course_semester` (`semester`),
    INDEX `idx_course_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程表';

-- 2. 创建成绩表
CREATE TABLE IF NOT EXISTS `grade` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '成绩ID',
    `student_id` INT(11) NOT NULL COMMENT '学生ID',
    `course_id` INT(11) NOT NULL COMMENT '课程ID',
    `score` DECIMAL(5,2) DEFAULT NULL COMMENT '成绩（0-100）',
    `exam_type` VARCHAR(20) DEFAULT '期末' COMMENT '考试类型（平时、期中、期末等）',
    `exam_date` DATE DEFAULT NULL COMMENT '考试日期',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_grade_student_id` (`student_id`),
    INDEX `idx_grade_course_id` (`course_id`),
    INDEX `idx_grade_exam_type` (`exam_type`),
    UNIQUE KEY `uk_grade_student_course_type` (`student_id`, `course_id`, `exam_type`),
    CONSTRAINT `fk_grade_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_grade_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩表';

-- 3. 创建通知公告表
CREATE TABLE IF NOT EXISTS `notice` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT NOT NULL COMMENT '通知内容',
    `type` VARCHAR(20) DEFAULT '普通' COMMENT '通知类型（普通、重要、紧急）',
    `publisher` VARCHAR(50) DEFAULT NULL COMMENT '发布人',
    `target_type` VARCHAR(20) DEFAULT '全部' COMMENT '目标类型（全部、学生、管理员）',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-发布，0-草稿，2-已删除',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_notice_type` (`type`),
    INDEX `idx_notice_status` (`status`),
    INDEX `idx_notice_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知公告表';

-- 4. 插入示例课程数据
INSERT INTO `course` (`course_no`, `course_name`, `teacher`, `credit`, `class_hours`, `semester`, `description`) VALUES
('CS101', '计算机基础', '张教授', 3.0, 48, '2024-2025学年第一学期', '介绍计算机的基本概念和原理'),
('CS102', '数据结构', '李教授', 4.0, 64, '2024-2025学年第一学期', '学习数据结构和算法'),
('CS201', 'Java程序设计', '王教授', 4.0, 64, '2024-2025学年第一学期', 'Java语言基础和应用开发'),
('CS202', '数据库原理', '刘教授', 3.5, 56, '2024-2025学年第一学期', '数据库设计与应用'),
('CS301', 'Web开发技术', '陈教授', 3.5, 56, '2024-2025学年第一学期', '前端和后端Web开发'),
('CS302', '软件工程', '杨教授', 3.0, 48, '2024-2025学年第一学期', '软件开发和项目管理'),
('SE101', '软件工程基础', '周教授', 3.0, 48, '2024-2025学年第一学期', '软件工程基本概念和方法'),
('SE201', '软件测试', '赵教授', 2.5, 40, '2024-2025学年第一学期', '软件测试理论和方法'),
('IT101', '信息技术基础', '吴教授', 3.0, 48, '2024-2025学年第一学期', '信息技术基础课程'),
('AI101', '人工智能导论', '郑教授', 3.5, 56, '2024-2025学年第一学期', '人工智能基础理论');

-- 5. 插入示例通知数据
INSERT INTO `notice` (`title`, `content`, `type`, `publisher`, `target_type`, `status`, `publish_time`) VALUES
('欢迎新同学入学', '欢迎2024级新同学加入我们的大家庭！请各位同学尽快完成注册和选课。', '重要', 'admin', '全部', 1, NOW()),
('期末考试安排通知', '本学期期末考试将于下月举行，请各位同学认真复习，做好考试准备。具体时间安排请查看课程表。', '重要', 'admin', '学生', 1, NOW()),
('系统维护通知', '系统将于本周六晚上22:00-24:00进行维护，期间可能无法访问，请提前做好准备。', '普通', 'admin', '全部', 1, NOW()),
('奖学金申请通知', '本年度奖学金申请工作已开始，符合条件的同学请于本月底前提交申请材料。', '重要', 'admin', '学生', 1, NOW()),
('课程选课提醒', '本学期选课系统已开放，请同学们及时完成选课，选课截止时间为本周五。', '普通', 'admin', '学生', 1, NOW());

-- ========================================
-- 表结构创建完成
-- ========================================

