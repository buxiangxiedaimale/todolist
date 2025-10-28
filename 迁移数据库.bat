@echo off
chcp 65001 > nul
echo ========================================
echo    数据库结构迁移工具
echo ========================================
echo.

echo 检查数据库文件...
if exist todo.db (
    echo [√] 找到数据库文件 todo.db
    echo.
    
    echo 您有两个选择：
    echo.
    echo 1. 删除旧数据库，重新开始（数据会丢失）
    echo 2. 手动迁移数据库（保留数据，需要额外工具）
    echo.
    
    choice /C 12 /N /M "请选择 [1/2]: "
    
    if errorlevel 2 (
        echo.
        echo ========================================
        echo 手动迁移步骤：
        echo ========================================
        echo.
        echo 1. 下载 SQLite Browser: https://sqlitebrowser.org/
        echo 2. 打开 todo.db 文件
        echo 3. 执行以下 SQL 命令：
        echo.
        echo    ALTER TABLE todos ADD COLUMN completed_time TEXT;
        echo.
        echo 4. 保存并关闭
        echo 5. 重新运行应用
        echo.
        echo ========================================
        pause
        exit /b 0
    )
    
    if errorlevel 1 (
        echo.
        echo [!] 警告：即将删除数据库，所有数据将丢失！
        echo.
        choice /C YN /N /M "确定要继续吗？[Y/N]: "
        
        if errorlevel 2 (
            echo.
            echo [×] 已取消操作
            pause
            exit /b 0
        )
        
        if errorlevel 1 (
            echo.
            echo [→] 备份旧数据库为 todo.db.backup...
            copy todo.db todo.db.backup > nul 2>&1
            if exist todo.db.backup (
                echo [√] 备份成功
            )
            
            echo [→] 删除旧数据库...
            del todo.db
            if not exist todo.db (
                echo [√] 删除成功
            )
            
            echo.
            echo ========================================
            echo [√] 数据库迁移准备完成！
            echo ========================================
            echo.
            echo 下一步：运行 run.bat 启动应用
            echo 应用将自动创建新的数据库结构
            echo.
            echo 备份文件：todo.db.backup
            echo ========================================
        )
    )
) else (
    echo [√] 未找到旧数据库，无需迁移
    echo.
    echo 直接运行 run.bat 即可启动应用
)

echo.
pause

