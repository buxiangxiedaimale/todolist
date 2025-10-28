@echo off
chcp 65001 >nul
echo ========================================
echo    打包 Todo 应用为可执行 JAR
echo ========================================
echo.

echo [1] 检查Maven...
where mvn >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到Maven！
    echo 请确保Maven已安装并添加到系统PATH
    echo 或者设置MAVEN_HOME环境变量
    pause
    exit /b 1
)
echo ✓ Maven已找到

echo.
echo [2] 清理旧的构建...
call mvn clean
if errorlevel 1 (
    echo [错误] 清理失败！
    pause
    exit /b 1
)
echo ✓ 清理完成

echo.
echo [3] 编译并打包项目...
echo 这可能需要几分钟...
call mvn package -DskipTests
if errorlevel 1 (
    echo [错误] 打包失败！
    pause
    exit /b 1
)
echo ✓ 打包完成

echo.
echo ========================================
echo          打包成功！
echo ========================================
echo.
echo 可执行JAR文件位置：
echo   target\TodoApp.jar
echo.
echo 运行方式：
echo   java -jar target\TodoApp.jar
echo.
echo 或者双击运行（需要配置.jar文件关联）
echo ========================================
echo.

pause

