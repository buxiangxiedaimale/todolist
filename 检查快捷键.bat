@echo off
chcp 65001 > nul
echo ========================================
echo    检查全局快捷键支持
echo ========================================
echo.

echo 检查系统信息...
echo 操作系统: %OS%
echo.

echo 检查Java位数...
java -version 2>&1 | findstr /i "64-Bit"
if %errorlevel% == 0 (
    echo [√] 检测到64位Java
    set ARCH=64
) else (
    echo [√] 检测到32位Java
    set ARCH=32
)
echo.

echo ========================================
echo JIntellitype 需要native DLL文件
echo ========================================
echo.
echo 对于Maven项目，DLL文件应该自动包含在依赖中
echo 如果快捷键不工作，可能的原因：
echo.
echo 1. 其他程序已占用相同的快捷键
echo 2. 需要以管理员权限运行
echo 3. Maven依赖未正确下载
echo.
echo ========================================
echo 测试步骤
echo ========================================
echo.
echo 1. 运行应用: mvn javafx:run
echo 2. 查看控制台输出，确认快捷键注册成功
echo 3. 尝试按 Ctrl+Alt+T 和 Ctrl+Alt+F
echo 4. 如果不工作，请查看控制台错误信息
echo.

pause

