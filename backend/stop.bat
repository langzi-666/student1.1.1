@echo off
REM 后端停止脚本（Windows）
REM 使用方法：stop.bat

setlocal enabledelayedexpansion

set SCRIPT_DIR=%~dp0
set BACKEND_DIR=%SCRIPT_DIR%
set PID_FILE=%BACKEND_DIR%student-management.pid

echo ========================================
echo 学生管理系统 - 后端停止脚本
echo ========================================

REM 查找Java进程
for /f "tokens=2" %%i in ('jps -l ^| findstr "student-management"') do (
    set PID=%%i
    echo 找到进程: %%i
    taskkill /F /PID %%i >nul 2>&1
    if !errorlevel! equ 0 (
        echo 应用已停止
    ) else (
        echo 停止失败
    )
)

REM 如果没有找到进程，尝试通过端口查找
netstat -ano | findstr :8082 >nul 2>&1
if %errorlevel% equ 0 (
    echo 检测到8082端口被占用，尝试停止...
    for /f "tokens=5" %%i in ('netstat -ano ^| findstr :8082') do (
        taskkill /F /PID %%i >nul 2>&1
        echo 已停止进程: %%i
    )
) else (
    echo 未找到运行中的应用
)

if exist "%PID_FILE%" del "%PID_FILE%"

endlocal

