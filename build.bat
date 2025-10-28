@echo off
chcp 65001 > nul
echo ====================================
echo 📦 构建 Todo 应用
echo ====================================
echo.
echo 正在编译项目...
mvn clean compile
if %errorlevel% neq 0 (
    echo ❌ 编译失败！
    pause
    exit /b 1
)
echo ✅ 编译成功！
echo.
echo 正在打包为可执行JAR...
mvn package
if %errorlevel% neq 0 (
    echo ❌ 打包失败！
    pause
    exit /b 1
)
echo.
echo ====================================
echo ✅ 构建完成！
echo ====================================
echo.
echo 生成的文件：
echo   target\todo-app-1.0.0.jar
echo.
echo 运行方式：
echo   1. 开发模式： mvn javafx:run
echo   2. JAR模式：  java -jar target\todo-app-1.0.0.jar
echo.
pause

