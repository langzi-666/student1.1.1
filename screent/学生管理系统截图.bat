@echo off
chcp 65001 >nul
echo [调试] 截图脚本开始执行...
echo ========================================
echo   学生管理系统 - 页面截图工具
echo ========================================
echo.

REM 检查Node.js是否安装
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

REM 检查puppeteer是否安装
if not exist "node_modules\puppeteer" (
    echo [信息] 正在安装 Puppeteer（最新版本）...
    echo [提示] 如果网络较慢，可能需要几分钟时间...
    echo [提示] 如果下载浏览器失败，将跳过浏览器下载，使用系统已安装的 Chrome
    echo.
    
    REM 尝试使用默认源安装
    call npm install puppeteer --registry=https://registry.npmjs.org/
    if %errorlevel% neq 0 (
        echo.
        echo [警告] 使用默认源安装失败，尝试使用淘宝镜像...
        call npm install puppeteer --registry=https://registry.npmmirror.com/
        if %errorlevel% neq 0 (
            echo.
            echo [警告] 安装过程中下载浏览器失败，尝试跳过浏览器下载...
            cmd /c "set PUPPETEER_SKIP_DOWNLOAD=true && npm install puppeteer --registry=https://registry.npmmirror.com/"
            if %errorlevel% neq 0 (
                echo.
                echo [错误] Puppeteer 安装失败
                echo [提示] 可能的原因：
                echo   1. 网络连接问题，请检查网络设置
                echo   2. 防火墙阻止了连接
                echo   3. 可以尝试手动安装: npm install puppeteer
                echo.
                pause
                exit /b 1
            ) else (
                echo.
                echo [成功] Puppeteer 安装完成（已跳过浏览器下载）
                echo [提示] 脚本将自动使用系统已安装的 Chrome 浏览器
                echo.
            )
        ) else (
            echo.
            echo [成功] Puppeteer 安装完成！
            echo.
        )
    ) else (
        echo.
        echo [成功] Puppeteer 安装完成！
        echo.
    )
)

echo [提示] 请确保学生管理系统已启动：
echo   1. 后端服务运行在 http://localhost:8082
echo   2. 前端服务运行在 http://localhost:5173
echo   3. 数据库已启动并包含测试数据
echo.
echo [提示] 如果系统未启动，请先运行"启动项目.bat"
echo.

REM 检查服务是否运行
echo [检查] 正在检查服务状态...
netstat -ano | findstr :8082 >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 后端服务 (8082) 未运行
) else (
    echo [✓] 后端服务 (8082) 正在运行
)

netstat -ano | findstr :5173 >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 前端服务 (5173) 未运行
) else (
    echo [✓] 前端服务 (5173) 正在运行
)

echo.
echo [注意] 请确认测试账号信息：
echo   管理员: admin / 123456
echo   教师: teacher1 / 123456  
echo   学生: student1 / 123456
echo.
echo [提示] 如果账号信息不正确，请修改 学生管理系统截图.js 文件中的 TEST_ACCOUNTS 配置
echo.
pause

echo.
echo [信息] 开始截图...
echo [调试] 当前工作目录: %cd%
echo [调试] 脚本目录: %~dp0
echo.

echo [调试] 执行截图脚本...
node 学生管理系统截图.js
echo [调试] 截图脚本执行完成，返回码: %errorlevel%

echo.
echo ========================================
echo   截图完成！
echo ========================================
echo.
echo 截图保存在: screenshots\
echo.
pause
