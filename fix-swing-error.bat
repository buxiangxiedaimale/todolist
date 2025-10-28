@echo off
chcp 65001 > nul
echo ====================================
echo 🔧 修复 SwingFXUtils 错误
echo ====================================
echo.
echo 正在清理项目...
mvn clean
echo.
echo 正在下载新的依赖 (javafx-swing)...
mvn dependency:resolve
echo.
echo 正在重新编译...
mvn compile
echo.
echo ====================================
echo ✅ 修复完成！
echo ====================================
echo.
echo 现在可以运行应用了：
echo   mvn javafx:run
echo.
pause

