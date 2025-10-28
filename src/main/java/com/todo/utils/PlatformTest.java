package com.todo.utils;

import javafx.application.Platform;

public class PlatformTest {
    
    public static void testPlatformRunLater() {
        System.out.println("[测试] 开始测试 Platform.runLater()");
        System.out.println("  当前线程: " + Thread.currentThread().getName());
        
        new Thread(() -> {
            System.out.println("[测试线程] 调用 Platform.runLater()");
            try {
                Platform.runLater(() -> {
                    System.out.println("[JavaFX线程] ✓✓✓ Platform.runLater() 执行成功! ✓✓✓");
                    System.out.println("  当前线程: " + Thread.currentThread().getName());
                });
                System.out.println("[测试线程] Platform.runLater() 已提交");
                
                // 等待2秒看结果
                Thread.sleep(2000);
                System.out.println("[测试线程] 等待2秒完成");
            } catch (Exception e) {
                System.err.println("[测试线程] 异常: " + e.getMessage());
                e.printStackTrace();
            }
        }, "Platform-Test-Thread").start();
    }
}

