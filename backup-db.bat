@echo off
REM 数据库备份脚本（Windows）
REM 使用方法：backup-db.bat [数据库名] [用户名] [密码] [备份目录]
REM 示例：backup-db.bat student_db root 123456 D:\backup

setlocal enabledelayedexpansion

REM 参数设置
set DB_NAME=%1
set DB_USER=%2
set DB_PASS=%3
set BACKUP_DIR=%4

if "%DB_NAME%"=="" set DB_NAME=student_db
if "%DB_USER%"=="" set DB_USER=root
if "%DB_PASS%"=="" set DB_PASS=123456
if "%BACKUP_DIR%"=="" set BACKUP_DIR=.\backup

echo ========================================
echo 学生管理系统 - 数据库备份脚本
echo ========================================

REM 检查mysqldump命令
where mysqldump >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到mysqldump命令，请先安装MySQL客户端
    exit /b 1
)

REM 创建备份目录
if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

REM 生成备份文件名
for /f "tokens=2-4 delims=/ " %%a in ('date /t') do set DATE=%%c%%a%%b
for /f "tokens=1-2 delims=: " %%a in ('time /t') do set TIME=%%a%%b
set TIMESTAMP=%DATE%_%TIME%
set BACKUP_FILE=%BACKUP_DIR%\%DB_NAME%_%TIMESTAMP%.sql

echo 数据库: %DB_NAME%
echo 备份文件: %BACKUP_FILE%

REM 执行备份
echo 正在备份数据库...
mysqldump -u"%DB_USER%" -p"%DB_PASS%" --single-transaction --routines --triggers "%DB_NAME%" > "%BACKUP_FILE%" 2>&1

if %errorlevel% equ 0 (
    echo 数据库备份成功！
    echo 备份文件: %BACKUP_FILE%
    
    REM 压缩备份文件（需要安装7-Zip或WinRAR）
    REM 如果有7-Zip，取消下面的注释
    REM "C:\Program Files\7-Zip\7z.exe" a "%BACKUP_FILE%.zip" "%BACKUP_FILE%" >nul 2>&1
    REM if %errorlevel% equ 0 del "%BACKUP_FILE%"
    
    echo 备份完成！
    exit /b 0
) else (
    echo 数据库备份失败！
    if exist "%BACKUP_FILE%" del "%BACKUP_FILE%"
    exit /b 1
)

endlocal

