package com.todo.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AutoStartManager {
    private static final String APP_NAME = "TodoApp";
    private static final String STARTUP_FOLDER = System.getenv("APPDATA") + "\\Microsoft\\Windows\\Start Menu\\Programs\\Startup";
    
    public boolean isAutoStartEnabled() {
        File shortcutFile = new File(STARTUP_FOLDER, APP_NAME + ".vbs");
        return shortcutFile.exists();
    }
    
    public boolean enableAutoStart() {
        try {
            // 获取当前jar路径
            String jarPath = getJarPath();
            if (jarPath == null) {
                System.err.println("无法获取JAR路径");
                return false;
            }
            
            // 创建VBS脚本来启动应用（隐藏命令行窗口）
            String vbsContent = createVBSScript(jarPath);
            
            Path vbsPath = Paths.get(STARTUP_FOLDER, APP_NAME + ".vbs");
            Files.writeString(vbsPath, vbsContent);
            
            System.out.println("开机自启已启用: " + vbsPath);
            return true;
        } catch (IOException e) {
            System.err.println("启用开机自启失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean disableAutoStart() {
        try {
            File vbsFile = new File(STARTUP_FOLDER, APP_NAME + ".vbs");
            if (vbsFile.exists()) {
                boolean deleted = vbsFile.delete();
                if (deleted) {
                    System.out.println("开机自启已禁用");
                }
                return deleted;
            }
            return true;
        } catch (Exception e) {
            System.err.println("禁用开机自启失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private String getJarPath() {
        try {
            // 获取当前运行的JAR文件路径
            String path = AutoStartManager.class.getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI()
                .getPath();
            
            // 处理路径（移除开头的/，处理Windows路径）
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            
            // 如果是在IDE中运行（class文件），返回null
            if (path.contains("/target/classes/")) {
                System.out.println("检测到在IDE中运行，使用java命令");
                return getIDERunCommand();
            }
            
            return path;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private String getIDERunCommand() {
        // 在开发环境中，使用mvn命令
        String projectPath = System.getProperty("user.dir");
        return projectPath;
    }
    
    private String createVBSScript(String jarPath) {
        if (jarPath.contains("/target/classes/")) {
            // IDE运行模式
            String projectPath = System.getProperty("user.dir");
            return String.format(
                "Set WshShell = CreateObject(\"WScript.Shell\")\r\n" +
                "WshShell.CurrentDirectory = \"%s\"\r\n" +
                "WshShell.Run \"cmd /c mvn javafx:run\", 0, False\r\n" +
                "Set WshShell = Nothing",
                projectPath.replace("\\", "\\\\")
            );
        } else {
            // JAR运行模式
            return String.format(
                "Set WshShell = CreateObject(\"WScript.Shell\")\r\n" +
                "WshShell.Run \"javaw -jar \"\"\"\" & \"%s\" & \"\"\"\"\", 0, False\r\n" +
                "Set WshShell = Nothing",
                jarPath.replace("\\", "\\\\")
            );
        }
    }
}

