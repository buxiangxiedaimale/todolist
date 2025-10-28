@echo off
chcp 65001 > nul
echo ====================================
echo 🎨 Todo 应用图标替换工具
echo ====================================
echo.
echo 当前图标位置：
echo   src\main\resources\icons\app-icon.png
echo.
echo ====================================
echo 替换步骤：
echo ====================================
echo.
echo 1. 准备您的图标文件（PNG格式，建议128x128像素）
echo.
echo 2. 重命名为: app-icon.png
echo.
echo 3. 替换到: src\main\resources\icons\app-icon.png
echo.
echo 4. 运行此脚本重新编译
echo.
echo ====================================
echo.
set /p choice="是否现在打开图标文件夹？(Y/N): "
if /i "%choice%"=="Y" (
    explorer src\main\resources\icons
    echo.
    echo 图标文件夹已打开！
    echo 请替换 app-icon.png 文件后按任意键继续编译...
    pause > nul
    echo.
    echo 正在重新编译...
    mvn clean compile
    echo.
    echo ====================================
    echo ✅ 编译完成！
    echo ====================================
    echo.
    echo 运行以下命令查看新图标：
    echo   mvn javafx:run
    echo.
) else (
    echo.
    echo 操作已取消。
    echo 您可以手动替换图标后运行: mvn clean compile
    echo.
)
pause

