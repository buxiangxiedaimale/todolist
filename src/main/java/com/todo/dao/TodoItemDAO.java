package com.todo.dao;

import com.todo.models.Priority;
import com.todo.models.TodoItem;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TodoItemDAO {
    private final Connection connection;

    public TodoItemDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public List<TodoItem> findAll() {
        List<TodoItem> items = new ArrayList<>();
        String sql = "SELECT * FROM todos ORDER BY create_time DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToTodoItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询待办事项失败: " + e.getMessage());
        }

        return items;
    }

    public List<TodoItem> findByCategory(int categoryId) {
        List<TodoItem> items = new ArrayList<>();
        String sql = "SELECT * FROM todos WHERE category_id = ? ORDER BY create_time DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, categoryId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                items.add(mapResultSetToTodoItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("按分类查询失败: " + e.getMessage());
        }

        return items;
    }

    public List<TodoItem> findByDateRange(LocalDate start, LocalDate end) {
        List<TodoItem> items = new ArrayList<>();
        String sql = "SELECT * FROM todos WHERE due_date BETWEEN ? AND ? ORDER BY due_date";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, start.toString());
            pstmt.setString(2, end.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                items.add(mapResultSetToTodoItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("按日期范围查询失败: " + e.getMessage());
        }

        return items;
    }

    public List<TodoItem> findCompleted() {
        List<TodoItem> items = new ArrayList<>();
        String sql = "SELECT * FROM todos WHERE completed = 1 ORDER BY create_time DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToTodoItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("查询已完成事项失败: " + e.getMessage());
        }

        return items;
    }

    public TodoItem findById(int id) {
        String sql = "SELECT * FROM todos WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTodoItem(rs);
            }
        } catch (SQLException e) {
            System.err.println("查询待办事项失败: " + e.getMessage());
        }

        return null;
    }

    public void insert(TodoItem item) {
        String sql = "INSERT INTO todos (title, description, create_time, due_date, priority, category_id, completed, completed_time, image_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getCreateTime().toString());
            pstmt.setString(4, item.getDueDate() != null ? item.getDueDate().toString() : null);
            pstmt.setString(5, item.getPriority().name());
            pstmt.setInt(6, item.getCategoryId());
            pstmt.setInt(7, item.isCompleted() ? 1 : 0);
            pstmt.setString(8, item.getCompletedTime() != null ? item.getCompletedTime().toString() : null);
            pstmt.setString(9, item.getImagePath());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                item.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            System.err.println("插入待办事项失败: " + e.getMessage());
        }
    }

    public void update(TodoItem item) {
        String sql = "UPDATE todos SET title = ?, description = ?, due_date = ?, priority = ?, " +
                     "category_id = ?, completed = ?, completed_time = ?, image_path = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getDueDate() != null ? item.getDueDate().toString() : null);
            pstmt.setString(4, item.getPriority().name());
            pstmt.setInt(5, item.getCategoryId());
            pstmt.setInt(6, item.isCompleted() ? 1 : 0);
            pstmt.setString(7, item.getCompletedTime() != null ? item.getCompletedTime().toString() : null);
            pstmt.setString(8, item.getImagePath());
            pstmt.setInt(9, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("更新待办事项失败: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM todos WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("删除待办事项失败: " + e.getMessage());
        }
    }

    public List<TodoItem> search(String keyword) {
        List<TodoItem> items = new ArrayList<>();
        String sql = "SELECT * FROM todos WHERE title LIKE ? OR description LIKE ? ORDER BY create_time DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                items.add(mapResultSetToTodoItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("搜索待办事项失败: " + e.getMessage());
        }

        return items;
    }

    private TodoItem mapResultSetToTodoItem(ResultSet rs) throws SQLException {
        LocalDate dueDate = null;
        String dueDateStr = rs.getString("due_date");
        if (dueDateStr != null && !dueDateStr.isEmpty()) {
            dueDate = LocalDate.parse(dueDateStr);
        }

        LocalDateTime completedTime = null;
        String completedTimeStr = rs.getString("completed_time");
        if (completedTimeStr != null && !completedTimeStr.isEmpty()) {
            completedTime = LocalDateTime.parse(completedTimeStr);
        }

        return new TodoItem(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            LocalDateTime.parse(rs.getString("create_time")),
            dueDate,
            Priority.valueOf(rs.getString("priority")),
            rs.getInt("category_id"),
            rs.getInt("completed") == 1,
            completedTime,
            rs.getString("image_path")
        );
    }
}

