# 学生管理系统后端

## 项目简介

学生管理系统后端，基于Spring Boot 2.7.18开发。提供RESTful API接口，支持学生管理、班级管理、用户认证等功能。

## 技术栈

- **Spring Boot 2.7.18** - Java开发框架
- **MyBatis Plus 3.5.3** - ORM框架
- **MySQL 8.0** - 关系型数据库
- **Druid** - 数据库连接池
- **JWT** - 身份认证
- **BCrypt** - 密码加密
- **Knife4j (Swagger)** - API文档生成工具

## 环境要求

- **JDK 1.8+**
- **Maven 3.6+**
- **MySQL 5.7+** (推荐MySQL 8.0)

## 快速开始

### 1. 数据库初始化

执行数据库初始化脚本：

```bash
mysql -u root -p123456 < ../student_db_init.sql
```

或者在MySQL客户端中执行：

```sql
source student_db_init.sql;
```

### 2. 配置数据库

修改 `src/main/resources/application.yml` 中的数据库连接信息（如需要）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

### 3. 启动项目

#### 方式一：Maven命令
```bash
mvn spring-boot:run
```

#### 方式二：IDE运行
直接在IDE中运行 `StudentManagementApplication.java` 主类

#### 方式三：打包运行
```bash
mvn clean package
java -jar target/student-management-0.0.1-SNAPSHOT.jar
```

### 4. 访问API文档

启动成功后，访问：
- Knife4j文档：http://localhost:8082/doc.html
- Swagger UI：http://localhost:8082/swagger-ui.html

## 项目结构

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/student/management/
│   │   │   ├── StudentManagementApplication.java  # 主启动类
│   │   │   ├── controller/      # 控制器层
│   │   │   │   ├── AdminController.java      # 管理员控制器
│   │   │   │   ├── StudentController.java    # 学生控制器
│   │   │   │   ├── ClassController.java      # 班级控制器
│   │   │   │   └── AuthController.java       # 认证控制器
│   │   │   ├── service/         # 服务层
│   │   │   │   ├── StudentService.java
│   │   │   │   ├── ClassService.java
│   │   │   │   ├── AuthService.java
│   │   │   │   └── impl/        # 服务实现类
│   │   │   ├── mapper/          # 数据访问层
│   │   │   │   ├── StudentMapper.java
│   │   │   │   ├── ClassMapper.java
│   │   │   │   └── AdminMapper.java
│   │   │   ├── entity/          # 实体类
│   │   │   │   ├── Student.java
│   │   │   │   ├── ClassEntity.java
│   │   │   │   └── Admin.java
│   │   │   ├── dto/             # 数据传输对象
│   │   │   │   ├── StudentAddDTO.java
│   │   │   │   ├── StudentUpdateDTO.java
│   │   │   │   ├── ClassAddDTO.java
│   │   │   │   └── ...
│   │   │   ├── vo/              # 视图对象
│   │   │   │   ├── ResultVO.java        # 统一响应格式
│   │   │   │   ├── LoginVO.java         # 登录响应
│   │   │   │   └── PageResponse.java    # 分页响应
│   │   │   ├── utils/           # 工具类
│   │   │   │   ├── JwtUtil.java         # JWT工具
│   │   │   │   ├── PasswordUtil.java    # 密码工具
│   │   │   │   └── UserContext.java     # 用户上下文
│   │   │   ├── config/          # 配置类
│   │   │   │   ├── SwaggerConfig.java       # Swagger配置
│   │   │   │   ├── MyBatisPlusConfig.java   # MyBatis Plus配置
│   │   │   │   ├── WebMvcConfig.java        # Web配置
│   │   │   │   └── JacksonConfig.java       # Jackson配置
│   │   │   ├── exception/       # 异常处理
│   │   │   │   ├── BusinessException.java       # 业务异常
│   │   │   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   │   │   ├── filter/          # 过滤器
│   │   │   │   └── RequestLoggingFilter.java
│   │   │   └── interceptor/     # 拦截器
│   │   │       ├── JwtAuthenticationInterceptor.java  # JWT认证拦截器
│   │   │       └── RoleAuthorizationInterceptor.java  # 角色权限拦截器
│   │   └── resources/
│   │       ├── application.yml       # 配置文件
│   │       └── mapper/               # MyBatis映射文件（可选）
│   └── test/                      # 测试代码
└── pom.xml                        # Maven依赖配置
```

## API接口说明

### 认证接口
- `POST /api/auth/admin/login` - 管理员登录
- `POST /api/auth/student/login` - 学生登录

### 管理员接口（需要管理员权限）
- `GET /api/admin/students` - 查询学生列表
- `GET /api/admin/students/{id}` - 查询学生详情
- `POST /api/admin/students` - 添加学生
- `PUT /api/admin/students/{id}` - 修改学生信息
- `DELETE /api/admin/students/{id}` - 删除学生
- `GET /api/admin/classes` - 查询班级列表
- `GET /api/admin/classes/{id}` - 查询班级详情
- `POST /api/admin/classes` - 添加班级
- `PUT /api/admin/classes/{id}` - 修改班级信息
- `DELETE /api/admin/classes/{id}` - 删除班级
- `GET /api/admin/classes/{id}/students` - 查询班级学生列表

### 学生接口（需要学生权限）
- `GET /api/student/profile/{id}` - 查看个人信息
- `PUT /api/student/password/{id}` - 修改密码

详细API文档请访问：http://localhost:8082/doc.html

## 配置说明

### application.yml配置

```yaml
server:
  port: 8082  # 服务端口

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/student_db
    username: root
    password: 123456
    driver-class-name: com.mysql.cj.jdbc.Driver

jwt:
  secret: your-secret-key  # JWT密钥（生产环境请修改）
  expiration: 86400000     # Token过期时间（24小时）
```

## 开发说明

### 代码规范
- 遵循Java编码规范
- 使用Lombok简化代码
- 统一的异常处理
- 统一的响应格式

### 数据库设计
- 使用MyBatis Plus进行数据库操作
- 支持逻辑删除（status字段）
- 自动填充创建时间和更新时间

### 安全特性
- JWT Token认证
- BCrypt密码加密
- 角色权限控制
- 请求参数验证

## 测试

### 运行测试
```bash
mvn test
```

### 测试覆盖率
```bash
mvn test jacoco:report
```

## 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 检查数据库配置是否正确
- 检查数据库用户权限

### 2. 端口被占用
- 修改 `application.yml` 中的端口号
- 或者关闭占用端口的进程

### 3. JWT Token无效
- 检查Token是否过期
- 检查JWT密钥配置是否正确
- 检查请求头中的Authorization格式

## 更新日志

### v1.0.0 (2024年)
- ✅ 完成基础框架搭建
- ✅ 完成数据库设计和初始化
- ✅ 完成实体类和Mapper
- ✅ 完成业务逻辑开发
- ✅ 完成API接口开发
- ✅ 完成权限认证功能
- ✅ 完成异常处理

## 相关文档

- [项目README](../README.md)
- [技术架构文档](../技术架构文档.md)
- [数据库设计文档](../MySQL数据库设计文档.md)
- [部署文档](../部署文档.md)

