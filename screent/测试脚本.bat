@echo off
chcp 65001 >nul
echo ========================================
echo   批处理文件测试工具
echo ========================================
echo.

echo [测试] 这是一个测试脚本
echo [测试] 用于验证批处理文件是否正常工作
echo.

echo [环境检查] 正在检查环境...
echo [Java] 检查Java安装:
where java >nul 2>&1
if %errorlevel% equ 0 (
    echo [✓] Java 已安装
    java -version 2>&1 | findstr "version"
) else (
    echo [✗] Java 未安装
)

echo.
echo [Maven] 检查Maven安装:
where mvn >nul 2>&1
if %errorlevel% equ 0 (
    echo [✓] Maven 已安装
    mvn -version 2>&1 | findstr "Apache Maven"
) else (
    echo [✗] Maven 未安装
)

echo.
echo [Node.js] 检查Node.js安装:
where node >nul 2>&1
if %errorlevel% equ 0 (
    echo [✓] Node.js 已安装
    node --version
) else (
    echo [✗] Node.js 未安装
)

echo.
echo [目录检查] 当前工作目录: %cd%
echo [目录检查] 脚本所在目录: %~dp0
echo [目录检查] 后端目录: %~dp0..\backend
echo [目录检查] 前端目录: %~dp0..\frontend

echo.
if exist "%~dp0..\backend\pom.xml" (
    echo [✓] 后端项目文件存在
) else (
    echo [✗] 后端项目文件不存在
)

if exist "%~dp0..\frontend\package.json" (
    echo [✓] 前端项目文件存在
) else (
    echo [✗] 前端项目文件不存在
)

echo.
echo ========================================
echo   测试完成！
echo ========================================
echo.
echo [说明] 如果看到这个消息，说明批处理文件可以正常运行
echo [说明] 如果之前的脚本闪退，可能是环境或路径问题
echo.
pause
