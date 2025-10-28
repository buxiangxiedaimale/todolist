@echo off
chcp 65001 > nul
echo ========================================
echo    快速修复数据库
echo ========================================
echo.

echo [!] 此操作会删除现有数据库并创建新的空数据库
echo [!] 所有数据将丢失！
echo.
pause

if exist todo.db (
    echo [→] 备份旧数据库...
    copy todo.db todo.db.backup_%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%.db > nul 2>&1
    echo [√] 备份完成
    
    echo [→] 删除旧数据库...
    del todo.db
    echo [√] 删除完成
)

echo.
echo ========================================
echo [√] 修复完成！
echo ========================================
echo.
echo 现在可以运行 run.bat 启动应用
echo 应用将自动创建新的数据库
echo.
pause

