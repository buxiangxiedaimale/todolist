package com.todo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:todo.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            initializeTables();
            System.out.println("数据库连接成功！");
        } catch (SQLException e) {
            System.err.println("数据库连接失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeTables() {
        String createCategoriesTable = """
            CREATE TABLE IF NOT EXISTS categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                color TEXT
            );
        """;

        String createTodosTable = """
            CREATE TABLE IF NOT EXISTS todos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                create_time TEXT NOT NULL,
                due_date TEXT,
                priority TEXT NOT NULL,
                category_id INTEGER,
                completed INTEGER DEFAULT 0,
                completed_time TEXT,
                image_path TEXT,
                FOREIGN KEY (category_id) REFERENCES categories(id)
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createCategoriesTable);
            stmt.execute(createTodosTable);
            
            // 自动迁移：检查并添加缺失的列
            migrateDatabaseSchema(stmt);
            
            // 插入默认分类
            String checkCategories = "SELECT COUNT(*) as count FROM categories";
            var rs = stmt.executeQuery(checkCategories);
            if (rs.next() && rs.getInt("count") == 0) {
                stmt.execute("INSERT INTO categories (name, color) VALUES ('默认', '#2196F3')");
            }
            
            System.out.println("数据表初始化成功！");
        } catch (SQLException e) {
            System.err.println("表初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void migrateDatabaseSchema(Statement stmt) {
        try {
            // 检查 todos 表是否有 completed_time 列
            var rs = stmt.executeQuery("PRAGMA table_info(todos)");
            boolean hasCompletedTime = false;
            boolean hasImagePath = false;
            
            while (rs.next()) {
                String columnName = rs.getString("name");
                if ("completed_time".equals(columnName)) {
                    hasCompletedTime = true;
                }
                if ("image_path".equals(columnName)) {
                    hasImagePath = true;
                }
            }
            
            // 如果缺少 completed_time 列，添加它
            if (!hasCompletedTime) {
                System.out.println("检测到旧数据库，正在添加 completed_time 列...");
                stmt.execute("ALTER TABLE todos ADD COLUMN completed_time TEXT");
                System.out.println("✓ completed_time 列添加成功");
                
                // 为已完成的旧任务设置完成时间（使用创建时间作为估算）
                stmt.execute("UPDATE todos SET completed_time = create_time WHERE completed = 1 AND completed_time IS NULL");
                System.out.println("✓ 已为旧的已完成任务设置完成时间");
            }
            
            // 如果缺少 image_path 列，添加它
            if (!hasImagePath) {
                System.out.println("检测到旧数据库，正在添加 image_path 列...");
                stmt.execute("ALTER TABLE todos ADD COLUMN image_path TEXT");
                System.out.println("✓ image_path 列添加成功");
            }
            
        } catch (SQLException e) {
            System.err.println("数据库迁移失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("数据库连接已关闭。");
            }
        } catch (SQLException e) {
            System.err.println("关闭数据库连接失败: " + e.getMessage());
        }
    }
}

