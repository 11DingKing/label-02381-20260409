package com.welfare.util;

import java.util.Scanner;

/**
 * 控制台工具类
 */
public class ConsoleUtil {
    
    private static final Scanner scanner = new Scanner(System.in);
    
    /**
     * 打印分隔线
     */
    public static void printLine() {
        System.out.println("════════════════════════════════════════════════════════════");
    }
    
    /**
     * 打印标题
     */
    public static void printTitle(String title) {
        printLine();
        System.out.println("  " + title);
        printLine();
    }
    
    /**
     * 打印菜单项
     */
    public static void printMenuItem(String key, String description) {
        System.out.println("  [" + key + "] " + description);
    }
    
    /**
     * 打印提示信息
     */
    public static void printInfo(String message) {
        System.out.println("  ℹ " + message);
    }
    
    /**
     * 打印成功信息
     */
    public static void printSuccess(String message) {
        System.out.println("  ✓ " + message);
    }
    
    /**
     * 打印错误信息
     */
    public static void printError(String message) {
        System.out.println("  ✗ " + message);
    }
    
    /**
     * 打印警告信息
     */
    public static void printWarning(String message) {
        System.out.println("  ⚠ " + message);
    }
    
    /**
     * 读取用户输入
     */
    public static String readInput(String prompt) {
        System.out.print("  " + prompt + ": ");
        return scanner.nextLine().trim();
    }
    
    /**
     * 读取整数输入
     */
    public static Integer readInteger(String prompt) {
        String input = readInput(prompt);
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 读取长整数输入
     */
    public static Long readLong(String prompt) {
        String input = readInput(prompt);
        try {
            return Long.parseLong(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 读取双精度浮点数输入
     */
    public static Double readDouble(String prompt) {
        String input = readInput(prompt);
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 确认操作
     */
    public static boolean confirm(String message) {
        String input = readInput(message + " (y/n)");
        return "y".equalsIgnoreCase(input) || "yes".equalsIgnoreCase(input);
    }
    
    /**
     * 暂停等待用户按键
     */
    public static void pause() {
        System.out.print("  按回车键继续...");
        scanner.nextLine();
    }
    
    /**
     * 清屏（通过打印空行模拟）
     */
    public static void clearScreen() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }
}
