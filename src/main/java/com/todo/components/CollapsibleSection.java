package com.todo.components;

import com.todo.models.TodoItem;
import javafx.animation.RotateTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

public class CollapsibleSection extends VBox {
    private final Label titleLabel;
    private final Label countLabel;
    private final Polygon arrow;
    private final ListView<TodoItem> listView;
    private final HBox headerBox;
    private boolean isExpanded = true;

    public CollapsibleSection(String title, ObservableList<TodoItem> items) {
        this.getStyleClass().add("collapsible-section");
        
        // 创建标题栏
        headerBox = new HBox(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(8, 10, 8, 10));
        headerBox.getStyleClass().add("section-header");
        headerBox.setCursor(javafx.scene.Cursor.HAND);
        
        // 箭头图标
        arrow = new Polygon();
        arrow.getPoints().addAll(
            0.0, 0.0,
            8.0, 0.0,
            4.0, 6.0
        );
        arrow.getStyleClass().add("arrow-icon");
        
        // 标题
        titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-header-title");
        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        
        // 计数标签
        countLabel = new Label("(" + items.size() + ")");
        countLabel.getStyleClass().add("section-count");
        
        headerBox.getChildren().addAll(arrow, titleLabel, countLabel);
        
        // 列表视图 - 固定Cell高度，无滚动条
        listView = new ListView<>(items);
        listView.getStyleClass().add("section-list");
        listView.setFixedCellSize(90); // 固定每个Cell高度为90px
        VBox.setVgrow(listView, Priority.NEVER); // 不自动扩展，使用计算的高度
        
        // 监听列表大小变化
        items.addListener((javafx.collections.ListChangeListener.Change<? extends TodoItem> c) -> {
            updateCount(items.size());
            updateHeight();
        });
        
        this.getChildren().addAll(headerBox, listView);
        
        // 点击标题栏切换折叠状态
        headerBox.setOnMouseClicked(e -> toggleExpanded());
        
        // 初始化高度
        updateHeight();
    }
    
    public void setCellFactory(javafx.util.Callback<ListView<TodoItem>, javafx.scene.control.ListCell<TodoItem>> factory) {
        listView.setCellFactory(factory);
    }
    
    public void toggleExpanded() {
        isExpanded = !isExpanded;
        
        // 旋转箭头动画
        RotateTransition rotate = new RotateTransition(Duration.millis(200), arrow);
        rotate.setToAngle(isExpanded ? 0 : -90);
        rotate.play();
        
        // 显示/隐藏列表
        listView.setVisible(isExpanded);
        listView.setManaged(isExpanded);
        
        updateHeight();
    }
    
    public void updateCount(int count) {
        countLabel.setText("(" + count + ")");
    }
    
    private void updateHeight() {
        if (!isExpanded || listView.getItems().isEmpty()) {
            listView.setPrefHeight(0);
            listView.setMinHeight(0);
            listView.setMaxHeight(0);
        } else {
            // 动态计算高度：每项90px（固定高度），显示所有项，不设置滚动
            int itemCount = listView.getItems().size();
            double calculatedHeight = itemCount * 90; // 每项90px，显示全部
            listView.setPrefHeight(calculatedHeight);
            listView.setMinHeight(calculatedHeight);
            listView.setMaxHeight(calculatedHeight);
        }
    }
    
    public boolean isExpanded() {
        return isExpanded;
    }
    
    public void setExpanded(boolean expanded) {
        if (this.isExpanded != expanded) {
            toggleExpanded();
        }
    }
    
    public ListView<TodoItem> getListView() {
        return listView;
    }
    
    public int getItemCount() {
        return listView.getItems().size();
    }
}

