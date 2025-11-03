package com.todo.controllers;

import com.todo.dao.TodoItemDAO;
import com.todo.models.TodoItem;
import com.todo.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.CheckBox;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class FloatingController {
    @FXML private Label titleLabel;
    @FXML private ListView<TodoItem> floatingListView;
    
    private double xOffset = 0;
    private double yOffset = 0;

    private final TodoItemDAO todoItemDAO;
    private final ObservableList<TodoItem> todoItems;

    public FloatingController() {
        this.todoItemDAO = new TodoItemDAO();
        this.todoItems = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        titleLabel.setText("📌 今日");
        setupListView();
        loadTodayTasks();
    }
    
    @FXML
    private void handleDrag(MouseEvent event) {
        // 虽然浮窗固定在右上角，但提供一个视觉反馈
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        if (stage != null) {
            // 可以添加一些视觉效果，比如改变透明度
            stage.setOpacity(0.8);
            stage.opacityProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.doubleValue() < 1.0) {
                    // 释放鼠标后恢复
                    javafx.application.Platform.runLater(() -> stage.setOpacity(1.0));
                }
            });
        }
    }

    private void setupListView() {
        floatingListView.setCellFactory(lv -> new ListCell<>() {
            private final CheckBox checkBox = new CheckBox();
            private final Label titleLabel = new Label();
            private final Label dateLabel = new Label();
            private final HBox container = new HBox(4);
            private final VBox contentBox = new VBox(1);

            {
                HBox.setHgrow(contentBox, Priority.ALWAYS);
                titleLabel.getStyleClass().add("floating-todo-title");
                titleLabel.setStyle("-fx-font-size: 9px;");
                titleLabel.setWrapText(false); // 不换行
                titleLabel.setMaxWidth(90); // 限制最大宽度，防止重叠
                titleLabel.setMinWidth(0); // 允许收缩
                
                dateLabel.getStyleClass().add("floating-todo-date");
                dateLabel.setStyle("-fx-font-size: 7px; -fx-text-fill: #999;");
                
                // 缩小复选框并固定大小
                checkBox.setStyle("-fx-pref-width: 12; -fx-pref-height: 12; -fx-min-width: 12; -fx-min-height: 12; -fx-max-width: 12; -fx-max-height: 12;");
                checkBox.setMinSize(12, 12);
                checkBox.setMaxSize(12, 12);
                checkBox.setPrefSize(12, 12);
                
                contentBox.setMinWidth(0); // 允许收缩
                contentBox.getChildren().addAll(titleLabel, dateLabel);
                container.getChildren().addAll(checkBox, contentBox);
                container.setPadding(new Insets(2));
                container.setStyle("-fx-background-color: transparent;");

                checkBox.setOnAction(e -> {
                    TodoItem item = getItem();
                    if (item != null) {
                        item.setCompleted(checkBox.isSelected());
                        todoItemDAO.update(item);
                        updateItem(item, false);
                    }
                });
            }

            @Override
            protected void updateItem(TodoItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(item.isCompleted());
                    titleLabel.setText(item.getTitle());
                    
                    if (item.isCompleted()) {
                        titleLabel.setStyle("-fx-strikethrough: true; -fx-text-fill: #aaa; -fx-font-size: 9px;");
                    } else {
                        titleLabel.setStyle("-fx-strikethrough: false; -fx-text-fill: #333; -fx-font-size: 9px;");
                    }

                    if (item.getDueDate() != null) {
                        dateLabel.setText("📅 " + DateUtils.getRelativeDateString(item.getDueDate(), item.isCompleted()));
                        dateLabel.setVisible(true);
                    } else {
                        dateLabel.setVisible(false);
                    }

                    setGraphic(container);
                }
            }
        });

        floatingListView.setItems(todoItems);
    }

    public void loadTodayTasks() {
        LocalDate today = LocalDate.now();
        List<TodoItem> items = todoItemDAO.findByDateRange(today, today);
        
        // 排序：未完成的在前，按优先级排序
        items.sort(Comparator
            .comparing(TodoItem::isCompleted)
            .thenComparing((TodoItem t) -> t.getPriority().ordinal())
        );

        todoItems.clear();
        todoItems.addAll(items);
    }

    public void loadWeekTasks() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate weekEnd = weekStart.plusDays(6);
        
        List<TodoItem> items = todoItemDAO.findByDateRange(weekStart, weekEnd);
        items.sort(Comparator
            .comparing(TodoItem::isCompleted)
            .thenComparing((TodoItem t) -> t.getPriority().ordinal())
        );

        todoItems.clear();
        todoItems.addAll(items);
        titleLabel.setText("本周待办");
    }

    public void refresh() {
        loadTodayTasks();
    }
}

