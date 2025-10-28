@echo off
chcp 65001 > nul
echo ====================================
echo 🔧 清理并重新编译 Todo 应用
echo ====================================
echo.
echo 正在检查并关闭可能运行的 Java 进程...
echo.

REM 查找并关闭可能的 Java 进程
tasklist /FI "IMAGENAME eq java.exe" 2>NUL | find /I /N "java.exe">NUL
if "%ERRORLEVEL%"=="0" (
    echo 发现正在运行的 Java 进程...
    echo 建议：请手动关闭 Todo 应用窗口
    echo.
    set /p killprocess="是否强制关闭所有 Java 进程？(Y/N): "
    if /i "%killprocess%"=="Y" (
        taskkill /F /IM java.exe 2>NUL
        echo Java 进程已关闭
        timeout /t 2 /nobreak >NUL
    ) else (
        echo 请先关闭 Todo 应用窗口，然后按任意键继续...
        pause >NUL
    )
)

echo.
echo 正在清理 target 目录...
if exist target (
    rmdir /s /q target 2>NUL
    if exist target (
        echo 警告: target 目录可能仍被占用
        echo 请手动删除 target 文件夹后重试
        pause
        exit /b 1
    )
    echo target 目录已清理
)

echo.
echo 正在重新编译项目...
mvn clean compile

if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！
    echo.
    echo 可能的原因：
    echo   1. 应用仍在运行，请完全关闭后重试
    echo   2. 文件被其他程序占用
    echo.
    pause
    exit /b 1
)

echo.
echo ====================================
echo ✅ 清理和编译完成！
echo ====================================
echo.
echo 现在可以运行应用了：
echo   mvn javafx:run
echo.
pause

