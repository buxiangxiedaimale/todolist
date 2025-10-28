@echo off
chcp 65001 > nul
echo ====================================
echo 🔄 快速重启 Todo 应用
echo ====================================
echo.

REM 关闭可能运行的 Java 进程
echo 正在关闭旧的应用进程...
taskkill /F /IM java.exe 2>NUL
timeout /t 1 /nobreak >NUL

echo.
echo 正在启动应用...
echo.
mvn javafx:run

