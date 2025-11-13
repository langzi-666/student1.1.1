# 学生管理系统前端

## 项目简介

学生管理系统前端，基于Vue 3 + Vite + Ant Design Vue开发。提供管理员和学生两种角色的界面，支持学生信息管理、班级管理、个人信息查看和密码修改等功能。

## 技术栈

- **Vue 3.3.4** - 渐进式JavaScript框架
- **Vite 5.0** - 下一代前端构建工具
- **Vue Router 4.2.5** - 官方路由管理器
- **Vuex 4.1.0** - 状态管理模式
- **Ant Design Vue 4.0.0** - 企业级UI组件库
- **Axios 1.6.0** - 基于Promise的HTTP客户端

## 环境要求

- **Node.js 16+**
- **npm 8+** (或yarn)

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist` 目录。

### 4. 预览生产构建

```bash
npm run preview
```

## 项目结构

```
frontend/
├── public/              # 静态资源
├── src/
│   ├── api/            # API接口定义
│   │   ├── auth.js     # 认证相关接口
│   │   ├── student.js   # 学生管理接口
│   │   └── class.js     # 班级管理接口
│   ├── assets/         # 资源文件
│   │   └── styles/     # 全局样式
│   │       └── global.css
│   ├── components/     # 公共组件
│   │   ├── Header.vue
│   │   ├── Layout.vue
│   │   └── Sidebar.vue
│   ├── router/         # 路由配置
│   │   └── index.js
│   ├── store/          # 状态管理
│   │   └── index.js
│   ├── utils/          # 工具函数
│   │   ├── auth.js     # 认证工具
│   │   └── request.js  # HTTP请求封装
│   ├── views/          # 页面组件
│   │   ├── admin/      # 管理员页面
│   │   │   ├── StudentManagement.vue
│   │   │   └── ClassManagement.vue
│   │   ├── student/    # 学生页面
│   │   │   ├── Profile.vue
│   │   │   └── ChangePassword.vue
│   │   ├── Admin.vue   # 管理员布局
│   │   ├── Student.vue # 学生布局
│   │   ├── Login.vue   # 登录页面
│   │   └── NotFound.vue # 404页面
│   ├── App.vue         # 根组件
│   └── main.js         # 入口文件
├── index.html
├── vite.config.js      # Vite配置
└── package.json        # 依赖配置
```

## 开发说明

### API代理配置

开发环境下，前端通过Vite代理访问后端API。配置文件：`vite.config.js`

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8082',
      changeOrigin: true
    }
  }
}
```

### 环境变量

可以在项目根目录创建 `.env` 文件配置环境变量：

```bash
# API基础地址
VITE_API_BASE_URL=http://localhost:8082
```

### 代码规范

- 使用ES6+语法
- 使用Vue 3 Composition API
- 遵循Vue.js编码规范
- 统一使用驼峰命名法

### 样式规范

- 使用Ant Design Vue组件库
- 自定义样式使用CSS变量（定义在 `assets/styles/global.css`）
- 响应式设计支持移动端

## 功能特性

### 管理员功能
- ✅ 登录/退出登录
- ✅ 学生管理（增删改查）
  - 支持分页查询
  - 支持按学号/姓名/班级筛选
  - 添加/修改/删除学生
- ✅ 班级管理（增删改查）
  - 支持分页查询
  - 支持按班级编号/名称/年级筛选
  - 添加/修改/删除班级
  - 查看班级学生列表

### 学生功能
- ✅ 登录/退出登录
- ✅ 查看个人信息
- ✅ 修改密码

## 浏览器支持

- Chrome (最新版本)
- Firefox (最新版本)
- Safari (最新版本)
- Edge (最新版本)

## 开发脚本

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run preview

# 代码检查
npm run lint
```

## 常见问题

### 1. 无法连接后端API
- 检查后端服务是否启动（默认端口：8082）
- 检查 `vite.config.js` 中的代理配置
- 检查CORS配置（后端）

### 2. 登录后Token丢失
- 检查浏览器localStorage是否被清除
- 检查Token过期时间（默认24小时）

### 3. 页面样式异常
- 检查 `main.js` 中是否正确引入全局样式
- 检查CSS变量是否正确定义

## 更新日志

### v1.0.0 (2024年)
- ✅ 完成基础框架搭建
- ✅ 完成登录功能
- ✅ 完成学生管理功能
- ✅ 完成班级管理功能
- ✅ 完成学生个人信息功能
- ✅ 完成界面优化和交互优化

## 相关文档

- [项目README](../README.md)
- [技术架构文档](../技术架构文档.md)
- [部署文档](../部署文档.md)

