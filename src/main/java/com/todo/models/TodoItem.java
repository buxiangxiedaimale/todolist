package com.todo.models;

import javafx.beans.property.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TodoItem {
    private final IntegerProperty id;
    private final StringProperty title;
    private final StringProperty description;
    private final ObjectProperty<LocalDateTime> createTime;
    private final ObjectProperty<LocalDate> dueDate;
    private final ObjectProperty<Priority> priority;
    private final IntegerProperty categoryId;
    private final BooleanProperty completed;
    private final ObjectProperty<LocalDateTime> completedTime;
    private final StringProperty imagePath;

    public TodoItem() {
        this(0, "", "", LocalDateTime.now(), null, Priority.MEDIUM, 0, false, null, null);
    }

    public TodoItem(int id, String title, String description, LocalDateTime createTime,
                    LocalDate dueDate, Priority priority, int categoryId, boolean completed, 
                    LocalDateTime completedTime, String imagePath) {
        this.id = new SimpleIntegerProperty(id);
        this.title = new SimpleStringProperty(title);
        this.description = new SimpleStringProperty(description);
        this.createTime = new SimpleObjectProperty<>(createTime);
        this.dueDate = new SimpleObjectProperty<>(dueDate);
        this.priority = new SimpleObjectProperty<>(priority);
        this.categoryId = new SimpleIntegerProperty(categoryId);
        this.completed = new SimpleBooleanProperty(completed);
        this.completedTime = new SimpleObjectProperty<>(completedTime);
        this.imagePath = new SimpleStringProperty(imagePath);
    }

    // ID
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // Title
    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public StringProperty titleProperty() { return title; }

    // Description
    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public StringProperty descriptionProperty() { return description; }

    // Create Time
    public LocalDateTime getCreateTime() { return createTime.get(); }
    public void setCreateTime(LocalDateTime createTime) { this.createTime.set(createTime); }
    public ObjectProperty<LocalDateTime> createTimeProperty() { return createTime; }

    // Due Date
    public LocalDate getDueDate() { return dueDate.get(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate.set(dueDate); }
    public ObjectProperty<LocalDate> dueDateProperty() { return dueDate; }

    // Priority
    public Priority getPriority() { return priority.get(); }
    public void setPriority(Priority priority) { this.priority.set(priority); }
    public ObjectProperty<Priority> priorityProperty() { return priority; }

    // Category ID
    public int getCategoryId() { return categoryId.get(); }
    public void setCategoryId(int categoryId) { this.categoryId.set(categoryId); }
    public IntegerProperty categoryIdProperty() { return categoryId; }

    // Completed
    public boolean isCompleted() { return completed.get(); }
    public void setCompleted(boolean completed) { this.completed.set(completed); }
    public BooleanProperty completedProperty() { return completed; }

    // Completed Time
    public LocalDateTime getCompletedTime() { return completedTime.get(); }
    public void setCompletedTime(LocalDateTime completedTime) { this.completedTime.set(completedTime); }
    public ObjectProperty<LocalDateTime> completedTimeProperty() { return completedTime; }

    // Image Path
    public String getImagePath() { return imagePath.get(); }
    public void setImagePath(String imagePath) { this.imagePath.set(imagePath); }
    public StringProperty imagePathProperty() { return imagePath; }
}

