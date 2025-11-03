package com.todo.components;

import com.todo.models.TodoItem;
import com.todo.utils.DateUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.layout.Region;

public class TodoItemCell extends ListCell<TodoItem> {
    private final HBox container;
    private final CheckBox checkBox;
    private final VBox contentBox;
    private final Label titleLabel;
    private final Label descLabel;
    private final HBox infoBox;
    private final Label dueDateLabel;
    private final Circle priorityCircle;
    private final HBox buttonBox;
    private final Button editButton;
    private final Button deleteButton;

    private TodoItem currentItem;

    public TodoItemCell(
        javafx.util.Callback<TodoItem, Void> onToggleComplete,
        javafx.util.Callback<TodoItem, Void> onEdit,
        javafx.util.Callback<TodoItem, Void> onDelete,
        javafx.util.Callback<TodoItem, Void> onDoubleClick
    ) {
        // 主容器 - 使用优先级控制布局
        container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(10));
        container.getStyleClass().add("todo-cell");
        container.setFillHeight(false); // 不填充高度
        
        // 固定Cell高度
        container.setPrefHeight(80);
        container.setMinHeight(80);
        container.setMaxHeight(80);
        
        // 关键：绑定Cell宽度到ListView宽度
        this.prefWidthProperty().bind(this.widthProperty());
        this.setMaxWidth(Double.MAX_VALUE);
        this.setPrefHeight(90); // Cell总高度（包括padding）
        this.setMinHeight(90);
        this.setMaxHeight(90);

        // 完成状态复选框
        checkBox = new CheckBox();
        checkBox.setOnAction(e -> {
            if (currentItem != null && onToggleComplete != null) {
                onToggleComplete.call(currentItem);
            }
        });

        // 优先级指示圆点
        priorityCircle = new Circle(6);

        // 内容区域（关键：允许扩展但为按钮留出空间）
        contentBox = new VBox(5);
        contentBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(contentBox, Priority.ALWAYS); // 内容区域可以扩展
        contentBox.setMinWidth(0); // 允许收缩
        contentBox.setPrefWidth(Region.USE_COMPUTED_SIZE);

        titleLabel = new Label();
        titleLabel.getStyleClass().add("todo-title");
        titleLabel.setWrapText(false); // 不换行
        titleLabel.setMinWidth(0); // 允许收缩
        titleLabel.setPrefWidth(Region.USE_COMPUTED_SIZE);
        titleLabel.setMaxWidth(Double.MAX_VALUE); // 允许扩展填充可用空间
        titleLabel.setMaxHeight(22); // 限制标题高度为单行
        titleLabel.setStyle("-fx-text-overrun: ellipsis; -fx-cursor: hand;"); // 超出显示省略号，鼠标手型
        VBox.setVgrow(titleLabel, Priority.NEVER);
        
        // 双击标题查看详情
        titleLabel.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && currentItem != null && onDoubleClick != null) {
                onDoubleClick.call(currentItem);
            }
        });

        descLabel = new Label();
        descLabel.getStyleClass().add("todo-description");
        descLabel.setWrapText(false); // 不换行，直接显示省略号
        descLabel.setMinWidth(0); // 允许收缩
        descLabel.setPrefWidth(Region.USE_COMPUTED_SIZE);
        descLabel.setMaxWidth(Double.MAX_VALUE); // 允许扩展填充可用空间
        descLabel.setMaxHeight(18); // 限制描述高度为单行
        descLabel.setStyle("-fx-text-overrun: ellipsis; -fx-font-size: 12px;"); // 超出显示省略号
        VBox.setVgrow(descLabel, Priority.NEVER);

        infoBox = new HBox(10);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        dueDateLabel = new Label();
        dueDateLabel.getStyleClass().add("todo-date");

        infoBox.getChildren().addAll(dueDateLabel);
        contentBox.getChildren().addAll(titleLabel, descLabel, infoBox);

        // 操作按钮（关键：固定宽度，永远显示在右边）
        buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPrefWidth(120); // 固定按钮区域宽度
        buttonBox.setMinWidth(120); // 最小宽度，保证不被压缩
        buttonBox.setMaxWidth(120); // 最大宽度
        HBox.setHgrow(buttonBox, Priority.NEVER); // 按钮区域绝对不扩展
        buttonBox.setFillHeight(false); // 按钮不填充高度

        editButton = new Button("编辑");
        editButton.getStyleClass().addAll("action-button", "edit-button");
        editButton.setPrefWidth(55); // 固定按钮宽度
        editButton.setMinWidth(55);
        editButton.setMaxWidth(55);
        editButton.setOnAction(e -> {
            if (currentItem != null && onEdit != null) {
                onEdit.call(currentItem);
            }
        });

        deleteButton = new Button("删除");
        deleteButton.getStyleClass().addAll("action-button", "delete-button");
        deleteButton.setPrefWidth(55); // 固定按钮宽度
        deleteButton.setMinWidth(55);
        deleteButton.setMaxWidth(55);
        deleteButton.setOnAction(e -> {
            if (currentItem != null && onDelete != null) {
                onDelete.call(currentItem);
            }
        });

        buttonBox.getChildren().addAll(editButton, deleteButton);

        container.getChildren().addAll(checkBox, priorityCircle, contentBox, buttonBox);
    }

    @Override
    protected void updateItem(TodoItem item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            currentItem = null;
            setGraphic(null);
            setText(null);
        } else {
            currentItem = item;
            
            // 确保容器填充整个Cell宽度
            container.prefWidthProperty().bind(this.widthProperty().subtract(20)); // 减去padding

            // 更新复选框
            checkBox.setSelected(item.isCompleted());

            // 更新优先级圆点颜色
            priorityCircle.setFill(Color.web(item.getPriority().getColor()));

            // 更新标题
            titleLabel.setText(item.getTitle());
            if (item.isCompleted()) {
                titleLabel.setStyle("-fx-strikethrough: true; -fx-text-fill: #999; -fx-text-overrun: ellipsis; -fx-cursor: hand;");
            } else {
                titleLabel.setStyle("-fx-strikethrough: false; -fx-text-fill: #333; -fx-text-overrun: ellipsis; -fx-cursor: hand;");
            }

            // 更新描述
            if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                descLabel.setText(item.getDescription());
                descLabel.setVisible(true);
                descLabel.setManaged(true);
            } else {
                descLabel.setVisible(false);
                descLabel.setManaged(false);
            }

            // 更新截止日期
            if (item.getDueDate() != null) {
                String dateText = DateUtils.getRelativeDateString(item.getDueDate(), item.isCompleted());
                dueDateLabel.setText("📅 " + dateText);
                dueDateLabel.setVisible(true);
                
                // 逾期标红（仅未完成任务）
                if (DateUtils.isOverdue(item.getDueDate()) && !item.isCompleted()) {
                    dueDateLabel.setStyle("-fx-text-fill: #F44336;");
                } else {
                    dueDateLabel.setStyle("-fx-text-fill: #666;");
                }
            } else {
                dueDateLabel.setVisible(false);
            }

            setGraphic(container);
        }
    }
}

