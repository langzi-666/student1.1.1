@echo off
chcp 65001 >nul
echo [调试] 脚本开始执行...
echo ========================================
echo   学生管理系统 - 停止服务工具
echo ========================================
echo.

echo [信息] 正在查找并停止相关服务...
echo.

REM 停止后端服务 (端口8082)
echo [后端] 正在停止后端服务 (端口8082)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8082') do (
    echo [后端] 发现进程 PID: %%a
    taskkill /PID %%a /F >nul 2>&1
    if %errorlevel% equ 0 (
        echo [后端] ✓ 已停止进程 %%a
    ) else (
        echo [后端] ✗ 停止进程 %%a 失败
    )
)

REM 停止前端服务 (端口5173)
echo [前端] 正在停止前端服务 (端口5173)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :5173') do (
    echo [前端] 发现进程 PID: %%a
    taskkill /PID %%a /F >nul 2>&1
    if %errorlevel% equ 0 (
        echo [前端] ✓ 已停止进程 %%a
    ) else (
        echo [前端] ✗ 停止进程 %%a 失败
    )
)

REM 停止可能的其他进程（注释掉，避免误杀其他重要进程）
echo [清理] 正在清理完成...
REM taskkill /IM node.exe /F >nul 2>&1
REM taskkill /IM java.exe /F >nul 2>&1
echo [调试] 清理步骤完成

echo.
echo ========================================
echo   服务停止完成！
echo ========================================
echo.
echo [提示] 如果仍有服务在运行，请手动关闭相应的命令行窗口
echo.
pause
