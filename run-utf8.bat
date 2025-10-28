@echo off
REM 设置控制台为UTF-8编码
chcp 65001 > nul

echo ========================================
echo    Todo 应用 - 运行 (UTF-8)
echo ========================================
echo.

REM 设置Maven路径
set MAVEN_HOME=D:\dev_tool\apache-maven-3.8.9
set PATH=%MAVEN_HOME%\bin;%PATH%

echo 检查Maven...
call mvn -version > nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到Maven！
    echo Maven路径: %MAVEN_HOME%
    echo 请检查Maven是否正确安装在该路径
    pause
    exit /b 1
)

echo [成功] Maven已找到
echo.

echo 正在启动应用...
echo 注意：控制台编码已设置为UTF-8，中文将正常显示
echo.

REM 设置Java和Maven编码为UTF-8
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
set MAVEN_OPTS=-Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8

call mvn javafx:run

if errorlevel 1 (
    echo.
    echo ========================================
    echo [错误] 应用启动失败！
    echo ========================================
    echo.
    echo 常见问题：
    echo 1. 检查是否安装了Java 21
    echo 2. 检查是否下载了所有依赖
    echo 3. 检查上面的错误信息
    echo.
    pause
) else (
    echo.
    echo ========================================
    echo [成功] 应用正常关闭
    echo ========================================
)

pause

