@echo off
REM 后端启动脚本（Windows）
REM 使用方法：start.bat [prod|dev]
REM 默认使用dev环境

setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
set BACKEND_DIR=%SCRIPT_DIR%backend
set JAR_FILE=%BACKEND_DIR%\target\student-management-1.0.0.jar
set PID_FILE=%BACKEND_DIR%\student-management.pid
set LOG_FILE=%BACKEND_DIR%\logs\application.log

REM 环境参数（默认dev）
set ENV=%1
if "%ENV%"=="" set ENV=dev

echo ========================================
echo 学生管理系统 - 后端启动脚本
echo ========================================

REM 检查Java环境
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请先安装JDK 1.8+
    exit /b 1
)

REM 检查JAR文件是否存在
if not exist "%JAR_FILE%" (
    echo JAR文件不存在，开始构建项目...
    cd /d "%BACKEND_DIR%"
    
    where mvn >nul 2>&1
    if %errorlevel% neq 0 (
        echo 错误: 未找到Maven，请先安装Maven 3.6+
        exit /b 1
    )
    
    echo 正在编译和打包项目...
    call mvn clean package -DskipTests
    
    if %errorlevel% neq 0 (
        echo 错误: 项目构建失败
        exit /b 1
    )
    
    echo 项目构建成功
)

REM 创建日志目录
if not exist "%BACKEND_DIR%\logs" mkdir "%BACKEND_DIR%\logs"

REM 设置JVM参数
set JVM_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200

REM 根据环境设置Spring Profile
if "%ENV%"=="prod" (
    set SPRING_PROFILE=prod
    echo 启动环境: 生产环境 (prod)
) else (
    set SPRING_PROFILE=
    echo 启动环境: 开发环境 (dev)
)

REM 启动应用
echo 正在启动应用...
cd /d "%BACKEND_DIR%"

if not "%SPRING_PROFILE%"=="" (
    start /b java %JVM_OPTS% -jar "%JAR_FILE%" --spring.profiles.active=%SPRING_PROFILE% > "%LOG_FILE%" 2>&1
) else (
    start /b java %JVM_OPTS% -jar "%JAR_FILE%" > "%LOG_FILE%" 2>&1
)

REM 等待启动
timeout /t 3 /nobreak >nul

echo 应用启动完成！
echo 日志文件: %LOG_FILE%
echo 查看日志: type %LOG_FILE%
echo.
echo 提示: Windows下可以使用任务管理器查看Java进程

endlocal

