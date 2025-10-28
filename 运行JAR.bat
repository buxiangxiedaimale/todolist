@echo off
chcp 65001 >nul
echo ========================================
echo       运行 Todo 应用
echo ========================================
echo.

if not exist "target\TodoApp.jar" (
    echo [错误] 未找到 TodoApp.jar
    echo 请先运行"打包JAR.bat"进行打包
    pause
    exit /b 1
)

echo 正在启动应用...
echo.
java -jar target\TodoApp.jar

if errorlevel 1 (
    echo.
    echo [错误] 应用启动失败！
    echo 请确保已安装Java 21或更高版本
    pause
)

