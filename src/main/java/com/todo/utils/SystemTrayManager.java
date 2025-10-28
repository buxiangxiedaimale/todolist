package com.todo.utils;

import javafx.application.Platform;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class SystemTrayManager {
    private static SystemTrayManager instance;
    private SystemTray systemTray;
    private TrayIcon trayIcon;
    private Stage primaryStage;
    private Runnable onExitCallback;
    private AutoStartManager autoStartManager;

    private SystemTrayManager() {
        this.autoStartManager = new AutoStartManager();
        // 设置系统默认编码为UTF-8
        System.setProperty("file.encoding", "UTF-8");
        // 设置AWT字体以支持中文
        setupChineseFont();
    }
    
    private void setupChineseFont() {
        try {
            // 设置默认字体为支持中文的字体
            Font font = new Font("微软雅黑", Font.PLAIN, 12);
            UIManager.put("MenuItem.font", font);
            UIManager.put("Menu.font", font);
            UIManager.put("CheckBoxMenuItem.font", font);
        } catch (Exception e) {
            System.err.println("设置字体失败: " + e.getMessage());
        }
    }

    public static SystemTrayManager getInstance() {
        if (instance == null) {
            instance = new SystemTrayManager();
        }
        return instance;
    }

    public void initialize(Stage primaryStage, Runnable onExitCallback) {
        System.out.println("初始化系统托盘...");
        
        if (!SystemTray.isSupported()) {
            System.err.println("✗ 系统不支持托盘");
            return;
        }

        this.primaryStage = primaryStage;
        this.onExitCallback = onExitCallback;
        
        System.out.println("  primaryStage: " + (primaryStage != null ? "已设置" : "null"));
        System.out.println("  onExitCallback: " + (onExitCallback != null ? "已设置" : "null"));
        
        this.systemTray = SystemTray.getSystemTray();

        try {
            // 加载托盘图标
            Image image = loadTrayIcon();
            
            // 创建弹出菜单
            PopupMenu popupMenu = createPopupMenu();
            
            // 创建托盘图标
            trayIcon = new TrayIcon(image, "Todo App", popupMenu);
            trayIcon.setImageAutoSize(true);
            
            // 双击托盘图标显示主窗口
            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                        System.out.println("[托盘图标] 双击检测");
                        Platform.runLater(() -> {
                            System.out.println(">> Platform.runLater 响应双击");
                            showMainWindow();
                        });
                    }
                }
            });
            System.out.println("  已添加鼠标监听器");
            
            // 添加到系统托盘
            systemTray.add(trayIcon);
            
            System.out.println("✓ 系统托盘初始化成功！");
            System.out.println("  托盘图标已添加");
            System.out.println("  右键菜单: Show Window, Auto Start, Exit");
            System.out.println("  双击托盘图标可显示主窗口");
        } catch (Exception e) {
            System.err.println("系统托盘初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Image loadTrayIcon() throws IOException {
        // 尝试加载图标
        InputStream iconStream = getClass().getResourceAsStream("/icons/1111.png");
        if (iconStream != null) {
            return ImageIO.read(iconStream);
        }
        
        // 如果没有图标，创建一个简单的默认图标
        return createDefaultIcon();
    }

    private Image createDefaultIcon() {
        int size = 16;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        
        // 绘制简单的图标（蓝色圆圈）
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(33, 150, 243));
        g.fillOval(0, 0, size, size);
        
        g.dispose();
        return image;
    }

    private PopupMenu createPopupMenu() {
        PopupMenu popupMenu = new PopupMenu();
        
        // Show window
        MenuItem showItem = new MenuItem("Show Window");
        showItem.addActionListener(e -> {
            System.out.println("[托盘菜单] Show Window 被点击");
            System.out.println("  当前线程: " + Thread.currentThread().getName());
            System.out.println("  Platform.isFxApplicationThread: " + Platform.isFxApplicationThread());
            
            // 直接调用，不用新线程
            System.out.println(">> 即将调用 Platform.runLater");
            Platform.runLater(() -> {
                System.out.println(">> Platform.runLater 内部开始执行");
                showMainWindow();
                System.out.println(">> Platform.runLater 内部执行完毕");
            });
            System.out.println(">> Platform.runLater 已提交");
        });
        popupMenu.add(showItem);
        System.out.println("  已添加菜单项: Show Window");
        
        popupMenu.addSeparator();
        
        // Auto start
        CheckboxMenuItem autoStartItem = new CheckboxMenuItem("Auto Start", autoStartManager.isAutoStartEnabled());
        autoStartItem.addItemListener(e -> {
            System.out.println("[AWT线程] 托盘菜单: 切换开机自启");
            boolean enabled = autoStartItem.getState();
            if (enabled) {
                if (autoStartManager.enableAutoStart()) {
                    showNotification("Auto start enabled");
                } else {
                    autoStartItem.setState(false);
                    showNotification("Failed to enable auto start");
                }
            } else {
                if (autoStartManager.disableAutoStart()) {
                    showNotification("Auto start disabled");
                } else {
                    autoStartItem.setState(true);
                    showNotification("Failed to disable auto start");
                }
            }
        });
        popupMenu.add(autoStartItem);
        System.out.println("  已添加菜单项: Auto Start");
        
        popupMenu.addSeparator();
        
        // Exit
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            System.out.println("[托盘菜单] Exit 被点击");
            if (onExitCallback != null) {
                Platform.runLater(() -> {
                    System.out.println(">> Platform.runLater 执行退出");
                    onExitCallback.run();
                });
            } else {
                System.err.println("✗ 退出回调为null!");
            }
        });
        popupMenu.add(exitItem);
        System.out.println("  已添加菜单项: Exit");
        System.out.println("  菜单创建完成，共3项");
        
        return popupMenu;
    }

    private void showMainWindow() {
        System.out.println(">>> showMainWindow() 开始执行 <<<");
        System.out.println("  线程: " + Thread.currentThread().getName());
        System.out.println("  是否JavaFX线程: " + Platform.isFxApplicationThread());
        
        if (primaryStage == null) {
            System.err.println("[错误] primaryStage为NULL!");
            return;
        }
        
        System.out.println("  primaryStage 不为null");
        System.out.println("  当前状态: showing=" + primaryStage.isShowing() + ", iconified=" + primaryStage.isIconified());
        
        try {
            // 强制显示窗口
            System.out.println("  调用 show()...");
            primaryStage.show();
            
            System.out.println("  调用 setIconified(false)...");
            primaryStage.setIconified(false);
            
            System.out.println("  调用 toFront()...");
            primaryStage.toFront();
            
            System.out.println("  调用 requestFocus()...");
            primaryStage.requestFocus();
            
            // 强制窗口可见并置顶
            System.out.println("  调用 setAlwaysOnTop(true)...");
            primaryStage.setAlwaysOnTop(true);
            System.out.println("  调用 setAlwaysOnTop(false)...");
            primaryStage.setAlwaysOnTop(false);
            
            System.out.println("  新状态: showing=" + primaryStage.isShowing() + ", iconified=" + primaryStage.isIconified());
            System.out.println("✓✓✓ 窗口已显示 ✓✓✓");
        } catch (Exception e) {
            System.err.println("✗ 显示窗口异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void showNotification(String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage("Todo App", message, TrayIcon.MessageType.INFO);
        }
    }

    public void cleanup() {
        if (systemTray != null && trayIcon != null) {
            systemTray.remove(trayIcon);
        }
    }
}

