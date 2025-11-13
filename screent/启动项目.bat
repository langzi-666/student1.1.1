@echo off
chcp 65001 >nul
echo [调试] 脚本开始执行...
echo ========================================
echo   学生管理系统 - 快速启动工具
echo ========================================
echo.

REM 检查Java是否安装
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Java，请先安装 Java JDK 8+
    pause
    exit /b 1
)

REM 检查Maven是否安装
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Maven，请先安装 Maven
    pause
    exit /b 1
)

REM 检查Node.js是否安装
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

echo [信息] 环境检查通过！
echo.

REM 检查端口占用
echo [检查] 正在检查端口占用情况...
netstat -ano | findstr :8082 >nul 2>&1
if %errorlevel% equ 0 (
    echo [警告] 端口 8082 已被占用，后端可能无法启动
    echo [提示] 可以手动停止占用进程或修改后端配置文件中的端口
    echo.
)

netstat -ano | findstr :5173 >nul 2>&1
if %errorlevel% equ 0 (
    echo [警告] 端口 5173 已被占用，前端可能无法启动
    echo [提示] 可以手动停止占用进程或Vite会自动选择其他端口
    echo.
)

echo [启动] 正在启动学生管理系统...
echo.

REM 启动后端服务
echo [后端] 正在启动 Spring Boot 后端服务...
echo [后端] 端口: 8082
echo [后端] 工作目录: ..\backend
echo.
echo [调试] 启动后端服务，工作目录: %~dp0..\backend
start "学生管理系统-后端" cmd /k "cd /d %~dp0..\backend && echo [后端] 当前目录: %cd% && mvn spring-boot:run"

REM 等待后端启动
echo [等待] 等待后端服务启动 (15秒)...
timeout /t 15 /nobreak >nul

REM 启动前端服务
echo.
echo [前端] 正在启动 Vue.js 前端服务...
echo [前端] 端口: 5173 (或自动分配)
echo [前端] 工作目录: ..\frontend
echo.

REM 检查前端依赖
if not exist "..\frontend\node_modules" (
    echo [前端] 检测到缺少依赖，正在安装...
    cd /d "%~dp0..\frontend"
    call npm install
    if %errorlevel% neq 0 (
        echo [错误] 前端依赖安装失败
        pause
        exit /b 1
    )
    cd /d "%~dp0"
)

echo [调试] 启动前端服务，工作目录: %~dp0..\frontend
start "学生管理系统-前端" cmd /k "cd /d %~dp0..\frontend && echo [前端] 当前目录: %cd% && npm run dev"

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo [后端] http://localhost:8082
echo [前端] http://localhost:5173 (请查看前端窗口确认端口)
echo [API文档] http://localhost:8082/doc.html
echo.
echo [提示] 请等待服务完全启动后再进行操作
echo [提示] 关闭此窗口不会停止服务，需要手动关闭各服务窗口
echo.
pause
