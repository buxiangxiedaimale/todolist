@echo off
chcp 65001 > nul

echo ========================================
echo    修复并运行 Todo 应用
echo ========================================
echo.

REM 设置Maven路径
set MAVEN_HOME=D:\dev_tool\apache-maven-3.8.9
set PATH=%MAVEN_HOME%\bin;%PATH%

echo [1] 清理旧的编译文件...
if exist target (
    rmdir /s /q target
    echo ✓ target目录已删除
) else (
    echo ✓ target目录不存在，跳过
)
echo.

echo [2] 重新编译项目...
call mvn clean compile
if errorlevel 1 (
    echo ✗ 编译失败！
    pause
    exit /b 1
)
echo ✓ 编译成功
echo.

echo [3] 检查JIntellitype DLL...
echo 检查Maven本地仓库中的JIntellitype...
set M2_REPO=%USERPROFILE%\.m2\repository
if exist "%M2_REPO%\com\melloware\jintellitype" (
    echo ✓ 找到JIntellitype依赖
    dir /s /b "%M2_REPO%\com\melloware\jintellitype\*.dll" 2>nul
) else (
    echo ✗ 未找到JIntellitype依赖
)
echo.

echo [4] 设置Java编码...
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Djava.library.path=.
set MAVEN_OPTS=-Dfile.encoding=UTF-8 -Dconsole.encoding=UTF-8
echo ✓ UTF-8编码已设置
echo.

echo [5] 启动应用...
echo ----------------------------------------
call mvn javafx:run

if errorlevel 1 (
    echo.
    echo ========================================
    echo [错误] 应用启动失败！
    echo ========================================
    pause
) else (
    echo.
    echo ========================================
    echo [成功] 应用正常关闭
    echo ========================================
)

pause

