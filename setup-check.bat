@echo off
chcp 65001 > nul
echo ====================================
echo 📋 Todo应用环境检查
echo ====================================
echo.

echo [1/3] 检查 Java 版本...
java -version
if %errorlevel% neq 0 (
    echo ❌ Java未安装或未配置到PATH
    echo 请安装 JDK 21: https://adoptium.net/
    pause
    exit /b 1
)
echo ✅ Java 已安装
echo.

echo [2/3] 检查 Maven 版本...
mvn -version
if %errorlevel% neq 0 (
    echo ❌ Maven未安装或未配置到PATH
    echo 请安装 Maven: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)
echo ✅ Maven 已安装
echo.

echo [3/3] 检查项目文件...
if exist "pom.xml" (
    echo ✅ pom.xml 存在
) else (
    echo ❌ pom.xml 不存在
    pause
    exit /b 1
)

if exist "src\main\java\com\todo\Main.java" (
    echo ✅ Main.java 存在
) else (
    echo ❌ Main.java 不存在
    pause
    exit /b 1
)
echo.

echo ====================================
echo ✨ 环境检查完成！
echo ====================================
echo.
echo 接下来运行以下命令启动应用：
echo.
echo   1. mvn clean compile    （编译项目）
echo   2. mvn javafx:run       （运行应用）
echo.
pause

