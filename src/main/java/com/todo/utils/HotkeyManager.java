package com.todo.utils;

import com.melloware.jintellitype.JIntellitype;
import com.melloware.jintellitype.HotkeyListener;
import javafx.application.Platform;

public class HotkeyManager {
    private static HotkeyManager instance;
    private JIntellitype jintellitype;
    
    public static final int HOTKEY_MAIN_WINDOW = 1;
    public static final int HOTKEY_FLOATING_WINDOW = 2;

    private Runnable mainWindowToggleAction;
    private Runnable floatingWindowToggleAction;

    private HotkeyManager() {
        try {
            // 检查是否在Windows系统
            String os = System.getProperty("os.name").toLowerCase();
            if (!os.contains("win")) {
                System.out.println("非Windows系统，跳过全局快捷键初始化");
                jintellitype = null;
                return;
            }
            
            System.out.println("正在初始化全局快捷键...");
            jintellitype = JIntellitype.getInstance();
            
            if (jintellitype != null) {
                initializeHotkeys();
                System.out.println("✓ 全局快捷键初始化成功！");
                System.out.println("  Ctrl+Alt+T - 显示/隐藏主窗口");
                System.out.println("  Ctrl+Alt+F - 显示/隐藏浮窗");
            } else {
                System.err.println("✗ JIntellitype实例为null");
            }
        } catch (UnsatisfiedLinkError e) {
            System.err.println("✗ 全局快捷键初始化失败: 缺少native库");
            System.err.println("  提示: JIntellitype需要JIntellitype.dll或JIntellitype64.dll");
            System.err.println("  错误: " + e.getMessage());
            jintellitype = null;
        } catch (Exception e) {
            System.err.println("✗ 全局快捷键初始化失败: " + e.getMessage());
            e.printStackTrace();
            jintellitype = null;
        }
    }

    public static HotkeyManager getInstance() {
        if (instance == null) {
            instance = new HotkeyManager();
        }
        return instance;
    }

    private void initializeHotkeys() {
        if (jintellitype == null) {
            System.err.println("无法初始化快捷键: jintellitype为null");
            return;
        }

        try {
            System.out.println("注册快捷键: Ctrl+Alt+T");
            jintellitype.registerHotKey(HOTKEY_MAIN_WINDOW, 
                JIntellitype.MOD_CONTROL + JIntellitype.MOD_ALT, 'T');

            System.out.println("注册快捷键: Ctrl+Alt+F");
            jintellitype.registerHotKey(HOTKEY_FLOATING_WINDOW, 
                JIntellitype.MOD_CONTROL + JIntellitype.MOD_ALT, 'F');

            jintellitype.addHotKeyListener(new HotkeyListener() {
                @Override
                public void onHotKey(int identifier) {
                    System.out.println("快捷键触发: " + identifier);
                    Platform.runLater(() -> {
                        if (identifier == HOTKEY_MAIN_WINDOW && mainWindowToggleAction != null) {
                            System.out.println("执行主窗口切换");
                            mainWindowToggleAction.run();
                        } else if (identifier == HOTKEY_FLOATING_WINDOW && floatingWindowToggleAction != null) {
                            System.out.println("执行浮窗切换");
                            floatingWindowToggleAction.run();
                        }
                    });
                }
            });
            
            System.out.println("快捷键监听器已添加");
        } catch (Exception e) {
            System.err.println("注册快捷键失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setMainWindowToggleAction(Runnable action) {
        this.mainWindowToggleAction = action;
    }

    public void setFloatingWindowToggleAction(Runnable action) {
        this.floatingWindowToggleAction = action;
    }

    public void cleanup() {
        if (jintellitype != null) {
            jintellitype.unregisterHotKey(HOTKEY_MAIN_WINDOW);
            jintellitype.unregisterHotKey(HOTKEY_FLOATING_WINDOW);
            jintellitype.cleanUp();
            System.out.println("全局快捷键已清理");
        }
    }

    public boolean isAvailable() {
        return jintellitype != null;
    }
}

