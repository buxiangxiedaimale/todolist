package com.todo;

import com.formdev.flatlaf.FlatLightLaf;
import com.todo.controllers.FloatingController;
import com.todo.controllers.MainController;
import com.todo.dao.DatabaseManager;
import com.todo.utils.HotkeyManager;
import com.todo.utils.MouseHotkeyManager;
import com.todo.utils.SystemTrayManager;
import com.todo.utils.PlatformTest;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.geometry.Rectangle2D;

import javax.swing.*;
import java.awt.*;

public class Main extends Application {
    private Stage primaryStage;
    private Stage floatingStage;
    private Stage hiddenOwnerStage; // 隐藏的辅助窗口，作为浮窗的父窗口
    private MainController mainController;
    private FloatingController floatingController;

    @Override
    public void init() {
        // Set encoding for console output
        try {
            System.setOut(new java.io.PrintStream(System.out, true, "UTF-8"));
            System.setErr(new java.io.PrintStream(System.err, true, "UTF-8"));
        } catch (Exception e) {
            // Fallback if UTF-8 not available
        }
        
        // 关键：设置隐式退出为false，这样即使所有窗口都隐藏，JavaFX线程也不会停止
        Platform.setImplicitExit(false);
        System.out.println("✓ Platform.setImplicitExit(false) - JavaFX线程将保持活动");
        
        // Initialize FlatLaf theme
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            System.out.println("FlatLaf主题初始化成功");
        } catch (Exception e) {
            System.err.println("FlatLaf主题初始化失败: " + e.getMessage());
        }

        // Initialize database
        DatabaseManager.getInstance();
        System.out.println("数据库初始化完成");
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            this.primaryStage = primaryStage;

            // 加载主窗口
            FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/views/MainView.fxml"));
            Parent mainRoot = mainLoader.load();
            mainController = mainLoader.getController();

            Scene mainScene = new Scene(mainRoot);
            mainScene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

            primaryStage.setTitle("Todo - 待办事项管理");
            primaryStage.setScene(mainScene);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            
            // 设置应用图标
            try {
                var iconStream = getClass().getResourceAsStream("/icons/1111.png");
                if (iconStream != null) {
                    primaryStage.getIcons().add(new javafx.scene.image.Image(iconStream));
                } else {
                    System.err.println("图标文件未找到: /icons/1111.png");
                }
            } catch (Exception e) {
                System.err.println("加载图标失败: " + e.getMessage());
                e.printStackTrace();
            }
            
            primaryStage.show();

            // 创建隐藏的辅助窗口（用作浮窗的父窗口）
            createHiddenOwnerStage();

            // 初始化浮窗
            initFloatingWindow();

            // 设置全局鼠标快捷键（侧键）
            setupMouseHotkeys();
            
            // 初始化系统托盘（必须在show之后，在AWT事件线程中初始化）
            SwingUtilities.invokeLater(() -> {
                initSystemTray();
            });

            // 设置关闭事件（最小化到托盘而不是退出）
            primaryStage.setOnCloseRequest(e -> {
                e.consume(); // 阻止默认关闭行为
                primaryStage.hide(); // 隐藏窗口
                SystemTrayManager.getInstance().showNotification("Minimized to tray");
            });

            System.out.println("应用启动成功！");
            System.out.println("鼠标快捷键:");
            System.out.println("  鼠标侧上键 - 显示/隐藏主窗口");
            System.out.println("  鼠标侧下键 - 显示/隐藏浮窗");
            
            // 测试Platform.runLater()
            System.out.println("========================================");
            PlatformTest.testPlatformRunLater();
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("应用启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createHiddenOwnerStage() {
        // 创建一个永久隐藏的Stage作为浮窗的父窗口
        // 这样即使主窗口隐藏，浮窗也不会在任务栏显示
        hiddenOwnerStage = new Stage();
        hiddenOwnerStage.initStyle(StageStyle.UTILITY);
        hiddenOwnerStage.setWidth(1);
        hiddenOwnerStage.setHeight(1);
        hiddenOwnerStage.setOpacity(0);
        hiddenOwnerStage.setX(-10000); // 移到屏幕外
        hiddenOwnerStage.setY(-10000);
        hiddenOwnerStage.show(); // 必须show才能作为Owner
        System.out.println("✓ 隐藏辅助窗口已创建（用于浮窗父窗口）");
    }
    
    private void initFloatingWindow() {
        try {
            FXMLLoader floatingLoader = new FXMLLoader(getClass().getResource("/views/FloatingView.fxml"));
            Parent floatingRoot = floatingLoader.load();
            floatingController = floatingLoader.getController();

            // 创建透明场景
            Scene floatingScene = new Scene(floatingRoot);
            floatingScene.setFill(javafx.scene.paint.Color.TRANSPARENT); // 场景背景透明
            floatingScene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

            floatingStage = new Stage();
            
            // 关键设置：使用隐藏的辅助窗口作为父窗口
            // 这样无论主窗口是否显示，浮窗都不会在任务栏显示
            floatingStage.initOwner(hiddenOwnerStage); // 使用隐藏窗口作为父窗口
            floatingStage.initStyle(StageStyle.TRANSPARENT); // 透明样式（无边框）
            floatingStage.setScene(floatingScene);
            floatingStage.setAlwaysOnTop(false); // 不置顶，放在桌面最底层
            floatingStage.setResizable(false); // 不可调整大小
            
            // 设置初始大小和位置（固定大小，缩小一半）
            floatingStage.setWidth(140);
            floatingStage.setHeight(175);
            positionFloatingWindowTopRight();

            // 默认不显示浮窗
            floatingStage.hide();

            System.out.println("✓ 浮窗初始化成功 (右上角, 透明无边框, 桌面底层, 固定大小)");
        } catch (Exception e) {
            System.err.println("浮窗初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void positionFloatingWindowTopRight() {
        if (floatingStage != null) {
            // 获取屏幕尺寸
            javafx.stage.Screen screen = javafx.stage.Screen.getPrimary();
            javafx.geometry.Rectangle2D bounds = screen.getVisualBounds();
            
            // 设置到右上角，留出一点边距
            double x = bounds.getMaxX() - 140 - 20; // 固定宽度140
            double y = bounds.getMinY() + 20;
            
            floatingStage.setX(x);
            floatingStage.setY(y);
            
            // 将窗口发送到最底层（桌面级别）
            if (floatingStage.isShowing()) {
                floatingStage.toBack();
            }
        }
    }

    private void setupMouseHotkeys() {
        MouseHotkeyManager mouseManager = MouseHotkeyManager.getInstance();
        
        if (mouseManager.isAvailable()) {
            // 主窗口切换 - 鼠标侧上键
            mouseManager.setMainWindowToggleAction(() -> {
                if (primaryStage.isShowing()) {
                    primaryStage.hide();
                } else {
                    primaryStage.show();
                    primaryStage.toFront();
                    mainController.refreshData();
                }
            });

            // 浮窗切换 - 鼠标侧下键
            mouseManager.setFloatingWindowToggleAction(() -> {
                if (floatingStage != null) {
                    if (floatingStage.isShowing()) {
                        floatingStage.hide();
                    } else {
                        floatingController.refresh();
                        positionFloatingWindowTopRight(); // 确保位置正确
                        floatingStage.show();
                        floatingStage.toBack(); // 发送到底层
                    }
                }
            });
        } else {
            System.out.println("全局鼠标快捷键不可用");
        }
    }
    
    private void initSystemTray() {
        SystemTrayManager trayManager = SystemTrayManager.getInstance();
        trayManager.initialize(primaryStage, this::cleanup);
    }

    private void cleanup() {
        System.out.println("========================================");
        System.out.println("正在关闭应用...");
        System.out.println("========================================");
        
        try {
            System.out.println("1. 清理系统托盘...");
            SystemTrayManager.getInstance().cleanup();
            System.out.println("   ✓ 系统托盘已清理");
        } catch (Exception e) {
            System.err.println("   ✗ 清理托盘失败: " + e.getMessage());
        }
        
        try {
            System.out.println("2. 清理全局鼠标监听...");
            MouseHotkeyManager.getInstance().cleanup();
            System.out.println("   ✓ 鼠标监听已清理");
        } catch (Exception e) {
            System.err.println("   ✗ 清理鼠标监听失败: " + e.getMessage());
        }
        
        try {
            System.out.println("3. 关闭数据库连接...");
            DatabaseManager.getInstance().close();
            System.out.println("   ✓ 数据库已关闭");
        } catch (Exception e) {
            System.err.println("   ✗ 关闭数据库失败: " + e.getMessage());
        }
        
        try {
            System.out.println("4. 关闭隐藏窗口...");
            if (hiddenOwnerStage != null) {
                hiddenOwnerStage.close();
            }
            System.out.println("   ✓ 隐藏窗口已关闭");
        } catch (Exception e) {
            System.err.println("   ✗ 关闭隐藏窗口失败: " + e.getMessage());
        }
        
        System.out.println("5. 退出应用...");
        Platform.exit();
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

