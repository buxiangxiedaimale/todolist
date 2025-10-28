@echo off
chcp 65001 > nul
echo ========================================
echo    检查运行环境
echo ========================================
echo.

echo [1] Java版本:
java -version
echo.

echo [2] Java架构 (32位/64位):
java -XshowSettings:properties -version 2>&1 | findstr "os.arch"
echo.

echo [3] 当前目录:
cd
echo.

echo [4] 检查JIntellitype DLL:
echo 正在检查target/classes目录...
if exist "target\classes\JIntellitype.dll" (
    echo ✓ 找到 32位 DLL: target\classes\JIntellitype.dll
) else (
    echo ✗ 未找到 32位 DLL
)

if exist "target\classes\JIntellitype64.dll" (
    echo ✓ 找到 64位 DLL: target\classes\JIntellitype64.dll
) else (
    echo ✗ 未找到 64位 DLL
)
echo.

echo [5] 检查Maven依赖:
echo 正在检查JIntellitype JAR...
dir /s /b target\*.jar 2>nul | findstr "jintellitype"
if errorlevel 1 (
    echo ✗ 未找到JIntellitype JAR文件
) else (
    echo ✓ 找到JIntellitype JAR文件
)
echo.

echo [6] 系统信息:
systeminfo | findstr /B /C:"OS Name" /C:"OS Version" /C:"System Type"
echo.

echo ========================================
echo 检查完成！
echo ========================================
pause

