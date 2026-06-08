package com.dormitory;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.ui.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * 宿舍管理系统 - 主入口
 */
public class DormitoryApp {

    private static final Logger logger = LoggerFactory.getLogger(DormitoryApp.class);

    public static void main(String[] args) {
        // 全局未捕获异常处理：记录日志并向用户展示友好提示
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            logger.error("未捕获异常 [线程: {}]: {}", t.getName(), e.getMessage(), e);
            if (SwingUtilities.isEventDispatchThread()) {
                showErrorDialog(e);
            } else {
                SwingUtilities.invokeLater(() -> showErrorDialog(e));
            }
        });

        // 设置 FlatLaf 亮色主题
        FlatLightLaf.setup();

        // 设置默认字体（支持中文显示）
        Font defaultFont = new Font("Microsoft YaHei", Font.PLAIN, 14);
        UIManager.put("defaultFont", defaultFont);

        // FlatLaf 全局 UI 属性配置
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Button.innerFocusWidth", 0);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.cellMargins", new Insets(6, 10, 6, 10));

        // 在 EDT 线程中启动登录界面
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });

        // 关闭钩子：释放数据库连接池
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseConfig.close();
        }));
    }

    private static void showErrorDialog(Throwable e) {
        String message = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        JOptionPane.showMessageDialog(
                null,
                "发生错误，请稍后重试或联系管理员。\n详情：" + message,
                "系统提示",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
