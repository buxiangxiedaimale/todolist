@echo off
chcp 65001 > nul
echo ====================================
echo 🚀 启动 Todo 应用
echo ====================================
echo.
echo 正在编译和运行应用...
echo 首次运行会下载依赖，请耐心等待...
echo.
echo 提示：请使用以下命令运行：
echo   mvn javafx:run
echo.
mvn clean javafx:run
if %errorlevel% neq 0 (
    echo.
    echo ❌ 启动失败！
    echo.
    echo 常见解决方案：
    echo 1. 确保安装了 JDK 21
    echo 2. 运行: mvn clean compile
    echo 3. 再次运行: mvn javafx:run
    echo.
    pause
)

