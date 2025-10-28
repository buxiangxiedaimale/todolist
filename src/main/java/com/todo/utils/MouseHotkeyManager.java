package com.todo.utils;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.mouse.NativeMouseEvent;
import com.github.kwhat.jnativehook.mouse.NativeMouseInputListener;
import javafx.application.Platform;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MouseHotkeyManager implements NativeMouseInputListener {
    private static MouseHotkeyManager instance;
    private Runnable mainWindowToggleAction;
    private Runnable floatingWindowToggleAction;
    private boolean isRegistered = false;

    // 鼠标侧键按钮常量
    private static final int MOUSE_BUTTON_4 = 4; // 侧上键（后退键）
    private static final int MOUSE_BUTTON_5 = 5; // 侧下键（前进键）

    private MouseHotkeyManager() {
        try {
            // 禁用JNativeHook的日志输出（避免控制台刷屏）
            Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
            logger.setLevel(Level.OFF);
            logger.setUseParentHandlers(false);
            
            System.out.println("正在初始化全局鼠标监听...");
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeMouseListener(this);
            isRegistered = true;
            System.out.println("✓ 全局鼠标监听初始化成功！");
            System.out.println("  鼠标侧上键 - 显示/隐藏主窗口");
            System.out.println("  鼠标侧下键 - 显示/隐藏浮窗");
        } catch (NativeHookException e) {
            System.err.println("✗ 全局鼠标监听初始化失败: " + e.getMessage());
            isRegistered = false;
        }
    }

    public static MouseHotkeyManager getInstance() {
        if (instance == null) {
            instance = new MouseHotkeyManager();
        }
        return instance;
    }

    @Override
    public void nativeMouseClicked(NativeMouseEvent e) {
        int button = e.getButton();
        
        if (button == MOUSE_BUTTON_4) {
            // 侧上键 - 主窗口
            System.out.println("检测到鼠标侧上键点击");
            if (mainWindowToggleAction != null) {
                Platform.runLater(() -> {
                    System.out.println("执行主窗口切换");
                    mainWindowToggleAction.run();
                });
            }
        } else if (button == MOUSE_BUTTON_5) {
            // 侧下键 - 浮窗
            System.out.println("检测到鼠标侧下键点击");
            if (floatingWindowToggleAction != null) {
                Platform.runLater(() -> {
                    System.out.println("执行浮窗切换");
                    floatingWindowToggleAction.run();
                });
            }
        }
    }

    @Override
    public void nativeMousePressed(NativeMouseEvent e) {
        // 不处理按下事件，避免重复触发
    }

    @Override
    public void nativeMouseReleased(NativeMouseEvent e) {
        // 不处理释放事件
    }

    public void setMainWindowToggleAction(Runnable action) {
        this.mainWindowToggleAction = action;
    }

    public void setFloatingWindowToggleAction(Runnable action) {
        this.floatingWindowToggleAction = action;
    }

    public void cleanup() {
        if (isRegistered) {
            try {
                GlobalScreen.removeNativeMouseListener(this);
                GlobalScreen.unregisterNativeHook();
                System.out.println("全局鼠标监听已清理");
            } catch (NativeHookException e) {
                System.err.println("清理鼠标监听失败: " + e.getMessage());
            }
        }
    }

    public boolean isAvailable() {
        return isRegistered;
    }
}

