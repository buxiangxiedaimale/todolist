@echo off
chcp 65001 >nul
echo ========================================
echo    测试 Maven 打包配置
echo ========================================
echo.

echo [1] 配置Maven路径...
set "MAVEN_HOME=D:\dev_tool\apache-maven-3.8.9"
set "PATH=%MAVEN_HOME%\bin;%PATH%"
echo ✓ Maven路径已设置: %MAVEN_HOME%
echo.

echo [2] 检查Maven版本...
call mvn -version
if errorlevel 1 (
    echo [错误] Maven命令执行失败！
    pause
    exit /b 1
)
echo.

echo [3] 检查Java版本...
java -version
if errorlevel 1 (
    echo [错误] Java未安装或未配置！
    pause
    exit /b 1
)
echo.

echo [4] 验证pom.xml...
if not exist "pom.xml" (
    echo [错误] 未找到pom.xml文件！
    pause
    exit /b 1
)
echo ✓ pom.xml 存在
echo.

echo [5] 检查Launcher类...
if not exist "src\main\java\com\todo\Launcher.java" (
    echo [错误] 未找到Launcher.java！
    pause
    exit /b 1
)
echo ✓ Launcher.java 存在
echo.

echo ========================================
echo   所有检查通过！可以开始打包
echo ========================================
echo.
echo 运行 "打包JAR.bat" 进行打包
echo.

pause


