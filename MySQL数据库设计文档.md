# 学生管理系统 MySQL 数据库设计文档

## 1. 数据库设计概述

### 1.1 数据库基本信息
- **数据库名称**：`student_db`
- **数据库版本**：MySQL 5.7
- **字符集**：utf8mb4
- **排序规则**：utf8mb4_unicode_ci
- **存储引擎**：InnoDB

### 1.2 设计原则
- **规范化设计**：遵循数据库第三范式，减少数据冗余
- **数据完整性**：通过外键约束、唯一约束、非空约束保证数据完整性
- **性能优化**：合理设计索引，提高查询效率
- **扩展性**：预留扩展字段，方便后续功能扩展
- **安全性**：敏感信息（密码）加密存储

### 1.3 实体关系说明
- **管理员（admin）**：独立实体，无关联关系
- **班级（class）**：独立实体，可被学生引用
- **学生（student）**：关联班级，通过`class_id`外键关联

```
┌─────────┐         ┌──────────┐
│  Admin  │         │  Class   │
│         │         │          │
└─────────┘         └────┬─────┘
                          │
                          │ 1:N
                          │
                     ┌────▼─────┐
                     │ Student  │
                     │          │
                     └──────────┘
```

---

## 2. 数据表详细设计

### 2.1 管理员表（admin）

#### 2.1.1 表结构

```sql
CREATE TABLE IF NOT EXISTS `admin` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '管理员ID，主键',
    `username` VARCHAR(50) NOT NULL COMMENT '管理员用户名，唯一标识',
    `password` VARCHAR(255) NOT NULL COMMENT '登录密码，MD5或BCrypt加密存储',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_admin_username` (`username`),
    INDEX `idx_admin_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';
```

#### 2.1.2 字段详细说明

| 字段名 | 数据类型 | 长度 | 是否为空 | 默认值 | 说明 | 备注 |
|--------|---------|------|---------|--------|------|------|
| id | INT | 11 | NOT NULL | AUTO_INCREMENT | 管理员ID | 主键，自增 |
| username | VARCHAR | 50 | NOT NULL | - | 管理员用户名 | 唯一，用于登录 |
| password | VARCHAR | 255 | NOT NULL | - | 密码 | MD5或BCrypt加密 |
| create_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动记录创建时间 |
| update_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 更新时间 | 自动更新修改时间 |

#### 2.1.3 索引设计
- **主键索引（PRIMARY KEY）**：`id` - 聚簇索引，提高查询效率
- **唯一索引（UNIQUE KEY）**：`uk_admin_username` - 保证用户名唯一性
- **普通索引（INDEX）**：`idx_admin_create_time` - 便于按创建时间排序查询

#### 2.1.4 约束说明
- **主键约束**：`id`字段为主键，唯一且非空
- **唯一约束**：`username`字段唯一，不允许重复
- **非空约束**：`username`和`password`不允许为空

#### 2.1.5 初始数据

```sql
-- 插入默认管理员账户
-- 用户名：admin，密码：admin123（使用MD5加密）
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', MD5('admin123'));

-- 如果需要使用BCrypt，可在应用层加密后插入
-- BCrypt加密后的密码示例（实际使用时需在代码中生成）
-- INSERT INTO `admin` (`username`, `password`) VALUES 
-- ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');
```

---

### 2.2 班级表（class）

#### 2.2.1 表结构

```sql
CREATE TABLE IF NOT EXISTS `class` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '班级ID，主键',
    `class_no` VARCHAR(50) NOT NULL COMMENT '班级编号，唯一标识，如：CS2024001',
    `class_name` VARCHAR(100) NOT NULL COMMENT '班级名称，如：2024级计算机1班',
    `grade` VARCHAR(20) DEFAULT NULL COMMENT '年级，如：2024级',
    `major` VARCHAR(50) DEFAULT NULL COMMENT '专业名称，如：计算机科学与技术',
    `teacher` VARCHAR(50) DEFAULT NULL COMMENT '班主任姓名',
    `student_count` INT(11) DEFAULT 0 COMMENT '学生人数（冗余字段，便于统计）',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-正常，0-已删除（逻辑删除）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_class_no` (`class_no`),
    INDEX `idx_class_grade` (`grade`),
    INDEX `idx_class_major` (`major`),
    INDEX `idx_class_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';
```

#### 2.2.2 字段详细说明

| 字段名 | 数据类型 | 长度 | 是否为空 | 默认值 | 说明 | 备注 |
|--------|---------|------|---------|--------|------|------|
| id | INT | 11 | NOT NULL | AUTO_INCREMENT | 班级ID | 主键，自增 |
| class_no | VARCHAR | 50 | NOT NULL | - | 班级编号 | 唯一，业务主键 |
| class_name | VARCHAR | 100 | NOT NULL | - | 班级名称 | 如：2024级计算机1班 |
| grade | VARCHAR | 20 | NULL | NULL | 年级 | 如：2024级 |
| major | VARCHAR | 50 | NULL | NULL | 专业 | 如：计算机科学与技术 |
| teacher | VARCHAR | 50 | NULL | NULL | 班主任 | 班主任姓名 |
| student_count | INT | 11 | NULL | 0 | 学生人数 | 冗余字段，统计用 |
| status | TINYINT | 1 | NULL | 1 | 状态 | 1-正常，0-已删除 |
| create_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动记录 |
| update_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 更新时间 | 自动更新 |

#### 2.2.3 索引设计
- **主键索引（PRIMARY KEY）**：`id` - 聚簇索引
- **唯一索引（UNIQUE KEY）**：`uk_class_no` - 保证班级编号唯一
- **普通索引（INDEX）**：
  - `idx_class_grade` - 按年级查询
  - `idx_class_major` - 按专业查询
  - `idx_class_status` - 按状态过滤

#### 2.2.4 约束说明
- **主键约束**：`id`字段为主键
- **唯一约束**：`class_no`字段唯一
- **非空约束**：`class_no`和`class_name`不允许为空

#### 2.2.5 业务规则
- 班级编号（`class_no`）格式建议：专业代码+年份+序号，如：CS2024001
- `student_count`字段可通过触发器或应用层维护，保持与实际学生数一致
- `status`字段支持逻辑删除，避免物理删除导致的数据不一致

---

### 2.3 学生表（student）

#### 2.3.1 表结构

```sql
CREATE TABLE IF NOT EXISTS `student` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '学生ID，主键',
    `student_no` VARCHAR(50) NOT NULL COMMENT '学号，唯一标识，如：2024001001',
    `name` VARCHAR(50) NOT NULL COMMENT '学生姓名',
    `password` VARCHAR(255) NOT NULL COMMENT '登录密码，MD5或BCrypt加密存储',
    `class_id` INT(11) NOT NULL COMMENT '所属班级ID，外键关联class表',
    `gender` VARCHAR(10) DEFAULT NULL COMMENT '性别：男/女',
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
```

#### 2.3.2 字段详细说明

| 字段名 | 数据类型 | 长度 | 是否为空 | 默认值 | 说明 | 备注 |
|--------|---------|------|---------|--------|------|------|
| id | INT | 11 | NOT NULL | AUTO_INCREMENT | 学生ID | 主键，自增 |
| student_no | VARCHAR | 50 | NOT NULL | - | 学号 | 唯一，用于登录 |
| name | VARCHAR | 50 | NOT NULL | - | 学生姓名 | - |
| password | VARCHAR | 255 | NOT NULL | - | 密码 | MD5或BCrypt加密 |
| class_id | INT | 11 | NOT NULL | - | 班级ID | 外键，关联class表 |
| gender | VARCHAR | 10 | NULL | NULL | 性别 | 男/女 |
| age | INT | 3 | NULL | NULL | 年龄 | 范围：1-150 |
| phone | VARCHAR | 20 | NULL | NULL | 联系电话 | 手机号或固话 |
| email | VARCHAR | 100 | NULL | NULL | 电子邮箱 | - |
| address | VARCHAR | 200 | NULL | NULL | 家庭住址 | - |
| enrollment_date | DATE | - | NULL | NULL | 入学日期 | YYYY-MM-DD格式 |
| status | TINYINT | 1 | NULL | 1 | 状态 | 1-在读，2-休学，3-退学，0-已删除 |
| create_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 创建时间 | 自动记录 |
| update_time | DATETIME | - | NULL | CURRENT_TIMESTAMP | 更新时间 | 自动更新 |

#### 2.3.3 索引设计
- **主键索引（PRIMARY KEY）**：`id` - 聚簇索引
- **唯一索引（UNIQUE KEY）**：`uk_student_no` - 保证学号唯一
- **普通索引（INDEX）**：
  - `idx_student_class_id` - 外键索引，提高关联查询效率
  - `idx_student_name` - 按姓名查询
  - `idx_student_status` - 按状态过滤

#### 2.3.4 约束说明
- **主键约束**：`id`字段为主键
- **唯一约束**：`student_no`字段唯一
- **非空约束**：`student_no`、`name`、`password`、`class_id`不允许为空
- **外键约束**：`class_id`关联`class`表的`id`字段
  - `ON DELETE RESTRICT`：删除班级时，如果该班级有学生，禁止删除
  - `ON UPDATE CASCADE`：班级ID更新时，自动更新学生表中的关联ID

#### 2.3.5 业务规则
- 学号（`student_no`）格式建议：年份+班级序号+学生序号，如：2024001001
- `status`字段支持逻辑删除和多状态管理
- 密码建议使用BCrypt加密，比MD5更安全
- `enrollment_date`用于记录学生入学时间，便于统计和查询

---

## 3. 数据库初始化脚本

### 3.1 完整初始化SQL

```sql
-- ========================================
-- 学生管理系统数据库初始化脚本
-- 数据库版本：MySQL 5.7
-- 创建时间：2024年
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
-- 用户名：admin，密码：admin123（MD5加密）
INSERT INTO `admin` (`username`, `password`) VALUES 
('admin', MD5('admin123'));

-- 5.2 插入示例班级数据
INSERT INTO `class` (`class_no`, `class_name`, `grade`, `major`, `teacher`) VALUES
('CS2024001', '2024级计算机1班', '2024级', '计算机科学与技术', '张老师'),
('CS2024002', '2024级计算机2班', '2024级', '计算机科学与技术', '李老师'),
('SE2024001', '2024级软件工程1班', '2024级', '软件工程', '王老师'),
('IT2024001', '2024级信息技术1班', '2024级', '信息技术', '赵老师');

-- 5.3 插入示例学生数据
-- 注意：密码使用MD5加密，实际生产环境建议使用BCrypt
-- 示例密码均为：123456（MD5加密后）
INSERT INTO `student` (`student_no`, `name`, `password`, `class_id`, `gender`, `age`, `phone`, `enrollment_date`) VALUES
('2024001001', '张三', MD5('123456'), 1, '男', 18, '13800138001', '2024-09-01'),
('2024001002', '李四', MD5('123456'), 1, '女', 19, '13800138002', '2024-09-01'),
('2024001003', '王五', MD5('123456'), 1, '男', 18, '13800138003', '2024-09-01'),
('2024002001', '赵六', MD5('123456'), 2, '女', 19, '13800138004', '2024-09-01'),
('2024002002', '钱七', MD5('123456'), 2, '男', 18, '13800138005', '2024-09-01');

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

-- 初始化完成提示
SELECT 'Database initialization completed successfully!' AS `message`;
```

---

## 4. 索引优化设计

### 4.1 索引设计原则
- **主键索引**：每个表必须有一个主键，使用自增INT类型
- **唯一索引**：业务唯一字段（如学号、班级编号）创建唯一索引
- **外键索引**：外键字段自动创建索引，提高关联查询效率
- **普通索引**：频繁查询和排序的字段创建索引
- **联合索引**：多字段组合查询时，考虑创建联合索引

### 4.2 索引清单

| 表名 | 索引名 | 索引类型 | 字段 | 说明 |
|------|--------|---------|------|------|
| admin | PRIMARY | 主键 | id | 聚簇索引 |
| admin | uk_admin_username | 唯一 | username | 登录用户名 |
| admin | idx_admin_create_time | 普通 | create_time | 按创建时间排序 |
| class | PRIMARY | 主键 | id | 聚簇索引 |
| class | uk_class_no | 唯一 | class_no | 班级编号 |
| class | idx_class_grade | 普通 | grade | 按年级查询 |
| class | idx_class_major | 普通 | major | 按专业查询 |
| class | idx_class_status | 普通 | status | 状态过滤 |
| student | PRIMARY | 主键 | id | 聚簇索引 |
| student | uk_student_no | 唯一 | student_no | 学号 |
| student | idx_student_class_id | 普通 | class_id | 外键索引 |
| student | idx_student_name | 普通 | name | 按姓名查询 |
| student | idx_student_status | 普通 | status | 状态过滤 |

### 4.3 联合索引建议

如果需要频繁按多个字段组合查询，可以考虑创建联合索引：

```sql
-- 示例：按班级和状态查询学生
CREATE INDEX `idx_student_class_status` ON `student` (`class_id`, `status`);

-- 示例：按年级和专业查询班级
CREATE INDEX `idx_class_grade_major` ON `class` (`grade`, `major`);
```

---

## 5. 外键关系设计

### 5.1 外键约束

| 外键名称 | 主表 | 主键字段 | 从表 | 外键字段 | 删除规则 | 更新规则 |
|---------|------|---------|------|---------|---------|---------|
| fk_student_class | class | id | student | class_id | RESTRICT | CASCADE |

### 5.2 外键规则说明
- **RESTRICT（限制）**：当尝试删除或更新被引用的主键时，如果存在引用该主键的外键记录，则禁止删除或更新操作。这保证了数据的完整性。
- **CASCADE（级联）**：当更新主键值时，自动更新所有引用该主键的外键值。

### 5.3 外键设计说明
- **删除规则使用RESTRICT**：防止误删除有学生的班级，保证数据完整性
- **更新规则使用CASCADE**：当班级ID更新时，自动更新学生表中的关联ID

---

## 6. 数据完整性约束

### 6.1 主键约束
- 每个表都有主键，保证记录唯一性
- 主键使用自增INT类型，性能好且节省空间

### 6.2 唯一约束
- `admin.username`：保证管理员用户名唯一
- `class.class_no`：保证班级编号唯一
- `student.student_no`：保证学号唯一

### 6.3 非空约束
- 所有业务必填字段设置NOT NULL约束
- 可选字段允许NULL值

### 6.4 检查约束（MySQL 5.7需要触发器实现）
- 年龄范围：1-150
- 性别枚举：男/女
- 状态枚举：根据业务定义的有效值

```sql
-- 示例：使用触发器实现年龄范围检查（可选）
DELIMITER $$

CREATE TRIGGER `trg_check_student_age` 
BEFORE INSERT ON `student` 
FOR EACH ROW 
BEGIN
    IF NEW.`age` IS NOT NULL AND (NEW.`age` < 1 OR NEW.`age` > 150) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Age must be between 1 and 150';
    END IF;
END$$

DELIMITER ;
```

---

## 7. 数据字典

### 7.1 状态字段枚举值

#### 7.1.1 班级状态（class.status）
| 值 | 说明 |
|----|------|
| 1 | 正常 |
| 0 | 已删除（逻辑删除） |

#### 7.1.2 学生状态（student.status）
| 值 | 说明 |
|----|------|
| 1 | 在读 |
| 2 | 休学 |
| 3 | 退学 |
| 0 | 已删除（逻辑删除） |

### 7.2 性别枚举值
| 值 | 说明 |
|----|------|
| 男 | 男性 |
| 女 | 女性 |

---

## 8. 数据库优化建议

### 8.1 表结构优化
1. **合理选择数据类型**：
   - 数值类型：年龄使用TINYINT，ID使用INT
   - 字符串类型：根据实际长度选择合适的VARCHAR长度
   - 时间类型：日期使用DATE，日期时间使用DATETIME

2. **字段设计**：
   - 预留扩展字段，如`email`、`address`等可选字段
   - 使用逻辑删除（status字段）而非物理删除

3. **字符集选择**：
   - 使用utf8mb4字符集，支持emoji等4字节字符

### 8.2 索引优化
1. **索引使用原则**：
   - 不要过度创建索引，索引会占用存储空间并影响写入性能
   - 为频繁查询和排序的字段创建索引
   - 外键字段自动创建索引，无需重复创建

2. **索引维护**：
   - 定期分析表，优化索引使用
   - 使用`EXPLAIN`分析查询计划，优化慢查询

### 8.3 查询优化
1. **避免全表扫描**：
   - 在WHERE条件中使用索引字段
   - 避免在索引字段上使用函数

2. **分页查询**：
   - 大数据量查询时使用LIMIT分页
   - 使用索引字段排序

3. **关联查询**：
   - 使用INNER JOIN替代WHERE子句关联
   - 确保关联字段有索引

### 8.4 连接池配置
建议使用Druid或HikariCP连接池，配置参数：
- `initial-size`：初始连接数 5
- `min-idle`：最小空闲连接数 5
- `max-active`：最大活跃连接数 20
- `max-wait`：最大等待时间 60000ms

---

## 9. 备份与恢复

### 9.1 备份策略
```bash
# 1. 全量备份
mysqldump -u root -p student_db > student_db_backup_$(date +%Y%m%d).sql

# 2. 只备份结构
mysqldump -u root -p --no-data student_db > student_db_structure.sql

# 3. 只备份数据
mysqldump -u root -p --no-create-info student_db > student_db_data.sql
```

### 9.2 恢复策略
```bash
# 恢复数据库
mysql -u root -p student_db < student_db_backup_20240101.sql
```

### 9.3 定时备份
建议使用cron定时任务，每天凌晨执行备份：
```bash
# 编辑crontab
crontab -e

# 添加定时任务（每天凌晨2点备份）
0 2 * * * /usr/bin/mysqldump -u root -p密码 student_db > /backup/student_db_$(date +\%Y\%m\%d).sql
```

---

## 10. 安全性设计

### 10.1 密码加密
- **推荐使用BCrypt**：比MD5更安全，自动加盐
- **不推荐MD5**：容易被破解，仅用于演示
- 密码存储长度：VARCHAR(255)，可容纳加密后的密码

### 10.2 敏感信息处理
- 密码字段不参与查询条件
- 密码字段不返回给前端
- 使用参数化查询，防止SQL注入

### 10.3 权限控制
- 创建专用的数据库用户，只授予必要的权限
- 禁止使用root用户连接应用数据库

```sql
-- 创建数据库用户示例
CREATE USER 'student_app'@'localhost' IDENTIFIED BY 'strong_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_db.* TO 'student_app'@'localhost';
FLUSH PRIVILEGES;
```

---

## 11. 扩展性设计

### 11.1 预留扩展字段
- 学生表预留了`email`、`address`等字段
- 班级表预留了`teacher`、`grade`、`major`等字段
- 所有表都有`status`字段，支持逻辑删除和状态管理

### 11.2 可扩展功能
1. **学生成绩表**：可创建成绩表，关联学生表和课程表
2. **课程表**：可创建课程表，关联班级表
3. **教师表**：可创建教师表，关联班级表
4. **考勤表**：可创建考勤表，关联学生表

### 11.3 未来扩展建议
```sql
-- 示例：未来可扩展的成绩表结构
CREATE TABLE IF NOT EXISTS `score` (
    `id` INT(11) NOT NULL AUTO_INCREMENT,
    `student_id` INT(11) NOT NULL,
    `course_id` INT(11) NOT NULL,
    `score` DECIMAL(5,2) DEFAULT NULL,
    `exam_date` DATE DEFAULT NULL,
    PRIMARY KEY (`id`),
    FOREIGN KEY (`student_id`) REFERENCES `student` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

## 12. 数据库维护

### 12.1 日常维护
1. **定期优化表**：
```sql
OPTIMIZE TABLE `student`;
OPTIMIZE TABLE `class`;
OPTIMIZE TABLE `admin`;
```

2. **分析表统计信息**：
```sql
ANALYZE TABLE `student`;
ANALYZE TABLE `class`;
```

3. **检查表**：
```sql
CHECK TABLE `student`;
CHECK TABLE `class`;
```

### 12.2 性能监控
```sql
-- 查看慢查询日志
SHOW VARIABLES LIKE 'slow_query%';

-- 查看当前连接数
SHOW STATUS LIKE 'Threads_connected';

-- 查看表大小
SELECT 
    TABLE_NAME,
    ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024, 2) AS 'Size (MB)'
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'student_db'
ORDER BY (DATA_LENGTH + INDEX_LENGTH) DESC;
```

---

## 13. 常见问题处理

### 13.1 外键约束错误
**问题**：删除班级时提示外键约束错误
**解决**：先删除或转移该班级下的所有学生，再删除班级

### 13.2 字符集问题
**问题**：插入中文数据乱码
**解决**：确保数据库、表、连接都使用utf8mb4字符集

### 13.3 索引失效
**问题**：查询性能慢，即使有索引
**解决**：检查WHERE条件是否使用了函数，避免在索引字段上使用函数

### 13.4 密码加密问题
**问题**：使用MD5加密，安全性不足
**解决**：在生产环境使用BCrypt加密，在应用层实现加密逻辑

---

## 14. 数据库版本管理

### 14.1 版本控制
建议使用数据库版本管理工具（如Flyway或Liquibase）管理数据库变更：
- 所有DDL变更通过版本脚本管理
- 保留完整的变更历史
- 支持回滚操作

### 14.2 变更流程
1. 在开发环境测试变更
2. 编写变更SQL脚本
3. 在测试环境验证
4. 在生产环境执行（建议在低峰期）

---

## 15. 附录

### 15.1 表结构汇总

| 表名 | 说明 | 记录数预估 | 主要字段 |
|------|------|-----------|---------|
| admin | 管理员表 | < 100 | username, password |
| class | 班级表 | < 1000 | class_no, class_name |
| student | 学生表 | < 100000 | student_no, name, class_id |

### 15.2 字段类型参考

| MySQL类型 | Java类型 | 说明 |
|-----------|---------|------|
| INT(11) | Integer/Long | 整数 |
| VARCHAR(n) | String | 可变长度字符串 |
| DATETIME | Date/DateTime | 日期时间 |
| DATE | Date | 日期 |
| TINYINT(1) | Boolean/Integer | 布尔值或小整数 |
| TEXT | String | 长文本 |

### 15.3 相关文档
- [需求详细文档.md](./需求详细文档.md) - 业务需求说明
- [技术架构文档.md](./技术架构文档.md) - 技术架构说明

---

**文档版本**：v1.0  
**最后更新**：2024年  
**维护人员**：开发团队  
**数据库版本**：MySQL 5.7

