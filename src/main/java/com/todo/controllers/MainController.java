package com.todo.controllers;

import com.todo.components.CollapsibleSection;
import com.todo.components.TodoItemCell;
import com.todo.dao.CategoryDAO;
import com.todo.dao.TodoItemDAO;
import com.todo.models.Category;
import com.todo.models.Priority;
import com.todo.models.TodoItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MainController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterComboBox;
    @FXML private ListView<String> categoryListView;
    @FXML private ListView<TodoItem> todoListView;
    
    // 已完成分组视图
    @FXML private javafx.scene.control.ScrollPane completedScrollPane;
    @FXML private VBox completedGroupsContainer;
    
    // 已完成分组
    private CollapsibleSection todayCompletedSection;
    private CollapsibleSection thisWeekCompletedSection;
    private CollapsibleSection lastWeekCompletedSection;
    private CollapsibleSection earlierThisMonthSection;
    private CollapsibleSection beforeSection;
    
    @FXML private VBox detailPanel;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private DatePicker dueDatePicker;
    @FXML private ComboBox<Priority> priorityComboBox;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button selectImageButton;
    @FXML private Button pasteImageButton;
    @FXML private Button viewImageButton;
    @FXML private Label imagePathLabel;
    @FXML private Button exportButton;

    private final TodoItemDAO todoItemDAO;
    private final CategoryDAO categoryDAO;
    private final ObservableList<TodoItem> todoItems;
    private final ObservableList<TodoItem> filteredItems;
    
    // 已完成分组数据
    private final ObservableList<TodoItem> todayCompletedItems;
    private final ObservableList<TodoItem> thisWeekCompletedItems;
    private final ObservableList<TodoItem> lastWeekCompletedItems;
    private final ObservableList<TodoItem> earlierThisMonthItems;
    private final ObservableList<TodoItem> beforeItems;
    
    private List<Category> categories;
    
    private TodoItem currentEditingItem;
    private String currentFilter = "全部";
    private String selectedImagePath = null;

    public MainController() {
        this.todoItemDAO = new TodoItemDAO();
        this.categoryDAO = new CategoryDAO();
        this.todoItems = FXCollections.observableArrayList();
        this.filteredItems = FXCollections.observableArrayList();
        
        // 初始化已完成分组数据
        this.todayCompletedItems = FXCollections.observableArrayList();
        this.thisWeekCompletedItems = FXCollections.observableArrayList();
        this.lastWeekCompletedItems = FXCollections.observableArrayList();
        this.earlierThisMonthItems = FXCollections.observableArrayList();
        this.beforeItems = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        // 初始化数据
        loadCategories();
        loadAllTodoItems();

        // 设置列表视图
        setupCategoryListView();
        setupTodoListView();
        setupCompletedGroupsView();
        setupDetailPanel();

        // 设置筛选器
        filterComboBox.setItems(FXCollections.observableArrayList("全部", "优先级-高", "优先级-中", "优先级-低"));
        filterComboBox.setValue("全部");
        filterComboBox.setOnAction(e -> applyFilters());

        // 设置搜索
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // 默认隐藏详情面板
        detailPanel.setVisible(false);
        detailPanel.setManaged(false);
    }

    private void setupCategoryListView() {
        ObservableList<String> categoryNames = FXCollections.observableArrayList();
        categoryNames.add("全部");
        categoryNames.add("今天");
        categoryNames.add("本周");
        categoryNames.add("已完成");

        categoryListView.setItems(categoryNames);
        categoryListView.getSelectionModel().select(0);
        categoryListView.setOnMouseClicked(e -> {
            String selected = categoryListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                currentFilter = selected;
                applyFilters();
            }
        });
    }

    private void setupTodoListView() {
        // 设置固定的Cell高度为90px（统一高度，整齐排列）
        todoListView.setFixedCellSize(90);
        
        todoListView.setCellFactory(lv -> {
            TodoItemCell cell = new TodoItemCell(
                this::toggleComplete,
                this::editTodoItem,
                this::deleteTodoItem,
                this::showTodoItemDetails // 双击查看详情
            );
            // 绑定Cell宽度到ListView宽度
            cell.prefWidthProperty().bind(lv.widthProperty().subtract(20));
            cell.setMaxWidth(Double.MAX_VALUE);
            return cell;
        });
        
        todoListView.setItems(filteredItems);
    }
    
    private void setupCompletedGroupsView() {
        // 创建折叠分组
        todayCompletedSection = new CollapsibleSection("今日", todayCompletedItems);
        thisWeekCompletedSection = new CollapsibleSection("本周", thisWeekCompletedItems);
        lastWeekCompletedSection = new CollapsibleSection("上周", lastWeekCompletedItems);
        earlierThisMonthSection = new CollapsibleSection("这个月早些时候", earlierThisMonthItems);
        beforeSection = new CollapsibleSection("之前", beforeItems);
        
        // 设置Cell工厂（包括双击查看详情）
        javafx.util.Callback<ListView<TodoItem>, javafx.scene.control.ListCell<TodoItem>> cellFactory = 
            lv -> new TodoItemCell(this::toggleComplete, this::editTodoItem, this::deleteTodoItem, this::showTodoItemDetails);
        
        todayCompletedSection.setCellFactory(cellFactory);
        thisWeekCompletedSection.setCellFactory(cellFactory);
        lastWeekCompletedSection.setCellFactory(cellFactory);
        earlierThisMonthSection.setCellFactory(cellFactory);
        beforeSection.setCellFactory(cellFactory);
        
        // 添加到容器
        completedGroupsContainer.getChildren().addAll(
            todayCompletedSection,
            thisWeekCompletedSection,
            lastWeekCompletedSection,
            earlierThisMonthSection,
            beforeSection
        );
    }

    private void setupDetailPanel() {
        priorityComboBox.setItems(FXCollections.observableArrayList(Priority.values()));
        priorityComboBox.setValue(Priority.MEDIUM);

        saveButton.setOnAction(e -> saveTodoItem());
        cancelButton.setOnAction(e -> hideDetailPanel());
        
        selectImageButton.setOnAction(e -> selectImage());
        pasteImageButton.setOnAction(e -> pasteImageFromClipboard());
        viewImageButton.setOnAction(e -> viewImage());
        viewImageButton.setDisable(true);
    }

    @FXML
    private void handleAddButton() {
        currentEditingItem = null;
        clearDetailPanel();
        showDetailPanel();
    }

    private void showDetailPanel() {
        detailPanel.setVisible(true);
        detailPanel.setManaged(true);
    }

    private void hideDetailPanel() {
        detailPanel.setVisible(false);
        detailPanel.setManaged(false);
    }

    private void clearDetailPanel() {
        titleField.clear();
        descriptionArea.clear();
        dueDatePicker.setValue(null);
        priorityComboBox.setValue(Priority.MEDIUM);
        selectedImagePath = null;
        imagePathLabel.setText("");
        viewImageButton.setDisable(true);
    }

    private Void editTodoItem(TodoItem item) {
        currentEditingItem = item;
        titleField.setText(item.getTitle());
        descriptionArea.setText(item.getDescription());
        dueDatePicker.setValue(item.getDueDate());
        priorityComboBox.setValue(item.getPriority());
        
        selectedImagePath = item.getImagePath();
        if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
            imagePathLabel.setText("📷 " + new File(selectedImagePath).getName());
            viewImageButton.setDisable(false);
        } else {
            imagePathLabel.setText("");
            viewImageButton.setDisable(true);
        }

        showDetailPanel();
        return null;
    }
    
    private Void showTodoItemDetails(TodoItem item) {
        // 双击标题查看详情，显示在右侧详情面板（只读模式）
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        setAlertIcon(alert);
        alert.setTitle("任务详情");
        alert.setHeaderText(item.getTitle());
        
        StringBuilder content = new StringBuilder();
        
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            content.append("描述：\n").append(item.getDescription()).append("\n\n");
        }
        
        if (item.getDueDate() != null) {
            content.append("截止日期：").append(item.getDueDate()).append("\n");
        }
        
        content.append("优先级：").append(item.getPriority().getDisplayName()).append("\n");
        content.append("状态：").append(item.isCompleted() ? "已完成" : "未完成").append("\n");
        
        if (item.getCompletedTime() != null) {
            content.append("完成时间：").append(item.getCompletedTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        }
        
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            content.append("\n附件：").append(new File(item.getImagePath()).getName());
        }
        
        alert.setContentText(content.toString());
        alert.getDialogPane().setMinWidth(450);
        alert.showAndWait();
        
        return null;
    }

    private void saveTodoItem() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showAlert("错误", "标题不能为空！");
            return;
        }

        if (currentEditingItem == null) {
            // 新建
            TodoItem newItem = new TodoItem();
            newItem.setTitle(title);
            newItem.setDescription(descriptionArea.getText());
            newItem.setCreateTime(LocalDateTime.now());
            newItem.setDueDate(dueDatePicker.getValue());
            newItem.setPriority(priorityComboBox.getValue());
            newItem.setCategoryId(categories.isEmpty() ? 0 : categories.get(0).getId());
            newItem.setCompleted(false);
            newItem.setImagePath(selectedImagePath);

            todoItemDAO.insert(newItem);
            todoItems.add(newItem);
        } else {
            // 更新
            currentEditingItem.setTitle(title);
            currentEditingItem.setDescription(descriptionArea.getText());
            currentEditingItem.setDueDate(dueDatePicker.getValue());
            currentEditingItem.setPriority(priorityComboBox.getValue());
            currentEditingItem.setImagePath(selectedImagePath);

            todoItemDAO.update(currentEditingItem);
        }

        applyFilters();
        hideDetailPanel();
        todoListView.refresh();
    }

    private Void deleteTodoItem(TodoItem item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        setAlertIcon(alert);
        alert.setTitle("确认删除");
        alert.setHeaderText("删除待办事项");
        alert.setContentText("确定要删除 \"" + item.getTitle() + "\" 吗？");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            todoItemDAO.delete(item.getId());
            todoItems.remove(item);
            applyFilters();
        }
        return null;
    }

    private Void toggleComplete(TodoItem item) {
        boolean newCompletedStatus = !item.isCompleted();
        item.setCompleted(newCompletedStatus);
        
        // 设置完成时间
        if (newCompletedStatus) {
            // 标记为已完成：记录完成时间
            item.setCompletedTime(LocalDateTime.now());
        } else {
            // 取消完成：清除完成时间
            item.setCompletedTime(null);
        }
        
        todoItemDAO.update(item);
        
        // 刷新视图
        todoListView.refresh();
        
        // 重新应用筛选
        applyFilters();
        return null;
    }
    
    private void groupCompletedItems() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        // 计算本周范围（周一到周日）
        LocalDate thisWeekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate thisWeekEnd = thisWeekStart.plusDays(6);
        
        // 计算上周范围
        LocalDate lastWeekStart = thisWeekStart.minusDays(7);
        LocalDate lastWeekEnd = thisWeekStart.minusDays(1);
        
        // 计算本月开始
        LocalDate monthStart = today.withDayOfMonth(1);
        
        // 清空所有分组
        todayCompletedItems.clear();
        thisWeekCompletedItems.clear();
        lastWeekCompletedItems.clear();
        earlierThisMonthItems.clear();
        beforeItems.clear();
        
        // 获取所有已完成的任务
        List<TodoItem> completed = todoItems.stream()
            .filter(TodoItem::isCompleted)
            .toList();
        
        // 应用搜索过滤
        String searchText = searchField.getText().trim().toLowerCase();
        if (!searchText.isEmpty()) {
            completed = completed.stream()
                .filter(item -> item.getTitle().toLowerCase().contains(searchText) ||
                              (item.getDescription() != null && item.getDescription().toLowerCase().contains(searchText)))
                .toList();
        }
        
        // 分组逻辑：按完成时间分组
        for (TodoItem item : completed) {
            LocalDateTime completedTime = item.getCompletedTime();
            
            // 没有完成时间的任务归入"之前"
            if (completedTime == null) {
                beforeItems.add(item);
                continue;
            }
            
            // 获取完成日期（只取日期部分）
            LocalDate completedDate = completedTime.toLocalDate();
            
            // 1. 今日：完成日期 = 今天
            if (completedDate.equals(today)) {
                todayCompletedItems.add(item);
            }
            // 2. 本周：本周一 <= 完成日期 <= 昨天
            else if (!completedDate.isBefore(thisWeekStart) && !completedDate.isAfter(yesterday)) {
                thisWeekCompletedItems.add(item);
            }
            // 3. 上周：上周一 <= 完成日期 <= 上周日
            else if (!completedDate.isBefore(lastWeekStart) && !completedDate.isAfter(lastWeekEnd)) {
                lastWeekCompletedItems.add(item);
            }
            // 4. 这个月早些时候：本月1号 <= 完成日期 < 上周一
            else if (!completedDate.isBefore(monthStart) && completedDate.isBefore(lastWeekStart)) {
                earlierThisMonthItems.add(item);
            }
            // 5. 之前：完成日期 < 本月1号
            else {
                beforeItems.add(item);
            }
        }
        
        // 自动隐藏空的分组
        updateSectionVisibility(todayCompletedSection, todayCompletedItems);
        updateSectionVisibility(thisWeekCompletedSection, thisWeekCompletedItems);
        updateSectionVisibility(lastWeekCompletedSection, lastWeekCompletedItems);
        updateSectionVisibility(earlierThisMonthSection, earlierThisMonthItems);
        updateSectionVisibility(beforeSection, beforeItems);
    }
    
    private void updateSectionVisibility(CollapsibleSection section, ObservableList<TodoItem> items) {
        if (items.isEmpty()) {
            section.setManaged(false);
            section.setVisible(false);
        } else {
            section.setManaged(true);
            section.setVisible(true);
            section.setExpanded(true); // 默认展开
        }
    }

    private void applyFilters() {
        // 切换视图显示
        boolean showCompletedGroups = currentFilter.equals("已完成");
        
        todoListView.setManaged(!showCompletedGroups);
        todoListView.setVisible(!showCompletedGroups);
        completedScrollPane.setManaged(showCompletedGroups);
        completedScrollPane.setVisible(showCompletedGroups);
        
        filteredItems.clear();
        
        List<TodoItem> sourceList;
        LocalDate today = LocalDate.now();
        
        // 按分类筛选
        switch (currentFilter) {
            case "今天":
                // 今天：只显示未完成
                sourceList = todoItems.stream()
                    .filter(item -> !item.isCompleted() && 
                           item.getDueDate() != null && 
                           item.getDueDate().equals(today))
                    .toList();
                break;
                
            case "本周":
                // 本周：只显示未完成
                LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
                LocalDate weekEnd = weekStart.plusDays(6);
                sourceList = todoItems.stream()
                    .filter(item -> !item.isCompleted() && 
                           item.getDueDate() != null && 
                           !item.getDueDate().isBefore(weekStart) && 
                           !item.getDueDate().isAfter(weekEnd))
                    .toList();
                break;
                
            case "已完成":
                // 已完成：分组显示
                groupCompletedItems();
                return;
                
            case "全部":
            default:
                // 全部：只显示未完成
                sourceList = todoItems.stream()
                    .filter(item -> !item.isCompleted())
                    .toList();
                break;
        }

        // 按优先级筛选
        String priorityFilter = filterComboBox.getValue();
        if (priorityFilter != null && !priorityFilter.equals("全部")) {
            String priorityName = priorityFilter.replace("优先级-", "");
            Priority priority = switch (priorityName) {
                case "高" -> Priority.HIGH;
                case "中" -> Priority.MEDIUM;
                case "低" -> Priority.LOW;
                default -> null;
            };
            
            if (priority != null) {
                final Priority finalPriority = priority;
                sourceList = sourceList.stream()
                    .filter(item -> item.getPriority() == finalPriority)
                    .toList();
            }
        }

        // 按搜索关键词筛选
        String searchText = searchField.getText().trim().toLowerCase();
        if (!searchText.isEmpty()) {
            sourceList = sourceList.stream()
                .filter(item -> item.getTitle().toLowerCase().contains(searchText) ||
                              (item.getDescription() != null && item.getDescription().toLowerCase().contains(searchText)))
                .toList();
        }

        // 排序：截止日期靠前的在上面，日期相同时优先级高的在前
        sourceList = sourceList.stream()
            .sorted(Comparator
                .comparing((TodoItem item) -> item.getDueDate() == null ? LocalDate.MAX : item.getDueDate())
                .thenComparing(item -> item.getPriority().ordinal()))
            .toList();

        filteredItems.addAll(sourceList);
    }

    private void loadCategories() {
        categories = categoryDAO.findAll();
    }

    private void loadAllTodoItems() {
        todoItems.clear();
        todoItems.addAll(todoItemDAO.findAll());
        applyFilters();
    }

    private void selectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择图片");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        
        Stage stage = (Stage) titleField.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        
        if (file != null) {
            selectedImagePath = file.getAbsolutePath();
            imagePathLabel.setText("📷 " + file.getName());
            viewImageButton.setDisable(false);
        }
    }
    
    private void pasteImageFromClipboard() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        
        // 检查剪贴板是否有图片
        if (clipboard.hasImage()) {
            Image image = clipboard.getImage();
            
            try {
                // 创建存储目录
                Path imagesDir = Paths.get("todo_images");
                if (!Files.exists(imagesDir)) {
                    Files.createDirectory(imagesDir);
                }
                
                // 生成文件名（使用时间戳）
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String fileName = "pasted_" + timestamp + ".png";
                File outputFile = imagesDir.resolve(fileName).toFile();
                
                // 将JavaFX Image转换为BufferedImage并保存
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);
                ImageIO.write(bufferedImage, "png", outputFile);
                
                // 设置路径
                selectedImagePath = outputFile.getAbsolutePath();
                imagePathLabel.setText("📷 " + fileName + " (已粘贴)");
                viewImageButton.setDisable(false);
                
                System.out.println("图片已从剪贴板粘贴: " + selectedImagePath);
                
            } catch (IOException e) {
                showAlert("错误", "保存剪贴板图片失败: " + e.getMessage());
                e.printStackTrace();
            }
        } else if (clipboard.hasFiles()) {
            // 检查剪贴板是否有文件
            List<File> files = clipboard.getFiles();
            if (!files.isEmpty()) {
                File file = files.get(0);
                String fileName = file.getName().toLowerCase();
                
                // 检查是否是图片文件
                if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || 
                    fileName.endsWith(".jpeg") || fileName.endsWith(".gif") || 
                    fileName.endsWith(".bmp")) {
                    
                    selectedImagePath = file.getAbsolutePath();
                    imagePathLabel.setText("📷 " + file.getName() + " (已粘贴)");
                    viewImageButton.setDisable(false);
                } else {
                    showAlert("提示", "剪贴板中的文件不是图片格式！");
                }
            }
        } else {
            showAlert("提示", "剪贴板中没有图片！\n\n请先复制图片（如截图、复制图片文件等）再粘贴。");
        }
    }
    
    private void viewImage() {
        if (selectedImagePath == null || selectedImagePath.isEmpty()) {
            return;
        }
        
        File imageFile = new File(selectedImagePath);
        if (!imageFile.exists()) {
            showAlert("错误", "图片文件不存在！");
            return;
        }
        
        try {
            Image image = new Image(imageFile.toURI().toString());
            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(600);
            imageView.setFitHeight(600);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            setAlertIcon(alert);
            alert.setTitle("图片预览");
            alert.setHeaderText(imageFile.getName());
            alert.getDialogPane().setContent(imageView);
            alert.getDialogPane().setPrefSize(650, 700);
            alert.showAndWait();
        } catch (Exception e) {
            showAlert("错误", "无法加载图片: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        setAlertIcon(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void setAlertIcon(Alert alert) {
        // 为Alert对话框设置应用图标
        try {
            // 直接尝试从DialogPane获取Window
            javafx.stage.Window window = alert.getDialogPane().getScene() != null ? 
                alert.getDialogPane().getScene().getWindow() : null;
            
            if (window instanceof Stage) {
                Stage stage = (Stage) window;
                var iconStream = getClass().getResourceAsStream("/icons/1111.png");
                if (iconStream != null) {
                    stage.getIcons().add(new javafx.scene.image.Image(iconStream));
                }
            } else {
                // 如果Window还不存在，监听Scene属性
                alert.getDialogPane().sceneProperty().addListener((obs, oldScene, newScene) -> {
                    if (newScene != null && newScene.getWindow() instanceof Stage) {
                        Stage stage = (Stage) newScene.getWindow();
                        try {
                            var iconStream = getClass().getResourceAsStream("/icons/1111.png");
                            if (iconStream != null) {
                                stage.getIcons().add(new javafx.scene.image.Image(iconStream));
                            }
                        } catch (Exception e) {
                            System.err.println("设置Alert图标失败: " + e.getMessage());
                        }
                    }
                });
            }
        } catch (Exception e) {
            System.err.println("设置Alert图标失败: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("导出到Excel");
        fileChooser.setInitialFileName("待办事项_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Excel文件", "*.xlsx")
        );
        
        Stage stage = (Stage) exportButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        
        if (file != null) {
            try {
                exportToExcel(file);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                setAlertIcon(alert);
                alert.setTitle("导出成功");
                alert.setHeaderText(null);
                alert.setContentText("数据已成功导出到:\n" + file.getAbsolutePath());
                alert.showAndWait();
            } catch (Exception e) {
                showAlert("导出失败", "导出Excel时发生错误: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void exportToExcel(File file) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        
        // 导出未完成任务
        Sheet uncompletedSheet = workbook.createSheet("未完成任务");
        createUncompletedTasksSheet(uncompletedSheet);
        
        // 导出已完成任务
        Sheet completedSheet = workbook.createSheet("已完成任务");
        createCompletedTasksSheet(completedSheet);
        
        // 写入文件
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            workbook.write(outputStream);
        }
        workbook.close();
    }
    
    private void createUncompletedTasksSheet(Sheet sheet) {
        // 创建标题样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"标题", "描述", "截止日期", "优先级", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        List<TodoItem> uncompleted = todoItems.stream()
            .filter(item -> !item.isCompleted())
            .sorted((a, b) -> {
                if (a.getDueDate() == null && b.getDueDate() == null) return 0;
                if (a.getDueDate() == null) return 1;
                if (b.getDueDate() == null) return -1;
                return a.getDueDate().compareTo(b.getDueDate());
            })
            .toList();
        
        int rowNum = 1;
        for (TodoItem item : uncompleted) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(item.getTitle());
            row.createCell(1).setCellValue(item.getDescription() != null ? item.getDescription() : "");
            row.createCell(2).setCellValue(item.getDueDate() != null ? item.getDueDate().toString() : "");
            row.createCell(3).setCellValue(item.getPriority().name());
            row.createCell(4).setCellValue(item.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void createCompletedTasksSheet(Sheet sheet) {
        // 创建标题样式
        CellStyle headerStyle = sheet.getWorkbook().createCellStyle();
        Font headerFont = sheet.getWorkbook().createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"标题", "描述", "截止日期", "完成时间", "优先级", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        List<TodoItem> completed = todoItems.stream()
            .filter(TodoItem::isCompleted)
            .sorted((a, b) -> {
                LocalDateTime timeA = a.getCompletedTime();
                LocalDateTime timeB = b.getCompletedTime();
                if (timeA == null && timeB == null) return 0;
                if (timeA == null) return 1;
                if (timeB == null) return -1;
                return timeB.compareTo(timeA); // 降序，最新的在前
            })
            .toList();
        
        int rowNum = 1;
        for (TodoItem item : completed) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(item.getTitle());
            row.createCell(1).setCellValue(item.getDescription() != null ? item.getDescription() : "");
            row.createCell(2).setCellValue(item.getDueDate() != null ? item.getDueDate().toString() : "");
            row.createCell(3).setCellValue(item.getCompletedTime() != null ? 
                item.getCompletedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
            row.createCell(4).setCellValue(item.getPriority().name());
            row.createCell(5).setCellValue(item.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    public void refreshData() {
        loadAllTodoItems();
    }
}

