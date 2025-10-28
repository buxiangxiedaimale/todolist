package com.todo;

/**
 * Launcher类 - 用于启动JavaFX应用
 * 
 * 这个类是必需的，因为当打包成JAR时，
 * 直接运行继承Application的类会导致"缺少JavaFX运行时组件"错误。
 * 通过这个不继承Application的启动器类可以解决这个问题。
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}

