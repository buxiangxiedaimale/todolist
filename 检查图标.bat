@echo off
chcp 65001 > nul
echo ====================================
echo 🔍 检查图标文件
echo ====================================
echo.

echo 正在检查图标文件夹...
echo.

if exist "src\main\resources\icons\" (
    echo ✅ 图标文件夹存在
    echo.
    echo 文件夹内容：
    dir /B "src\main\resources\icons\"
    echo.
) else (
    echo ❌ 图标文件夹不存在！
    echo 正在创建文件夹...
    mkdir "src\main\resources\icons\"
    echo ✅ 文件夹已创建
    echo.
)

echo ====================================
echo 检查 Main.java 中的图标路径
echo ====================================
echo.

findstr /n "getResourceAsStream" "src\main\java\com\todo\Main.java" | findstr "icons"
echo.

echo ====================================
echo 💡 提示
echo ====================================
echo.
echo 请确保：
echo   1. 图标文件存在于 src\main\resources\icons\ 文件夹中
echo   2. Main.java 中的文件名与实际文件名一致
echo   3. 文件格式为 PNG
echo.

pause

