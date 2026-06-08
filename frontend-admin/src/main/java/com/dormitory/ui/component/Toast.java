package com.dormitory.ui.component;

import com.dormitory.config.AppConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;

/**
 * Toast 消息提示组件
 * 支持 success / error / warning / info 四种类型
 */
public class Toast {

    private static final int DISPLAY_DURATION = 2000; // 显示时长（毫秒）
    private static final int FADE_INTERVAL = 30;      // 淡出间隔
    private static final int PADDING_H = 24;
    private static final int PADDING_V = 12;
    private static final int ARC = 10;

    /**
     * 显示 Toast 消息
     *
     * @param parent  父组件
     * @param message 消息内容
     * @param type    消息类型：success / error / warning / info
     */
    public static void show(Component parent, String message, String type) {
        // 获取父窗口
        Window window = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        if (window == null) {
            window = new JFrame();
        }

        // 根据类型选择颜色
        Color bgColor;
        switch (type.toLowerCase()) {
            case "success":
                bgColor = AppConstants.SUCCESS;
                break;
            case "error":
                bgColor = AppConstants.DANGER;
                break;
            case "warning":
                bgColor = AppConstants.WARNING;
                break;
            case "info":
            default:
                bgColor = AppConstants.PRIMARY;
                break;
        }

        final Color toastColor = bgColor;

        // 创建无装饰对话框
        JDialog dialog = new JDialog(window);
        dialog.setUndecorated(true);
        dialog.setAlwaysOnTop(true);
        dialog.setFocusableWindowState(false);

        // 设置透明背景
        dialog.setBackground(new Color(0, 0, 0, 0));

        // 自定义面板绘制圆角背景
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(toastColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), ARC, ARC));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING_V, PADDING_H, PADDING_V, PADDING_H));
        panel.setLayout(new BorderLayout());

        // 消息标签
        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);

        dialog.setContentPane(panel);
        dialog.pack();

        // 定位到父窗口顶部居中
        int dialogX = window.getX() + (window.getWidth() - dialog.getWidth()) / 2;
        int dialogY = window.getY() + 30;
        dialog.setLocation(dialogX, dialogY);

        dialog.setVisible(true);

        // 定时器：显示一段时间后淡出
        Timer fadeTimer = new Timer(DISPLAY_DURATION, new ActionListener() {
            private float opacity = 1.0f;

            @Override
            public void actionPerformed(ActionEvent e) {
                // 切换为淡出定时器
                ((Timer) e.getSource()).stop();

                Timer fadeOut = new Timer(FADE_INTERVAL, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent evt) {
                        opacity -= 0.1f;
                        if (opacity <= 0) {
                            ((Timer) evt.getSource()).stop();
                            dialog.dispose();
                        } else {
                            dialog.setOpacity(opacity);
                        }
                    }
                });
                fadeOut.start();
            }
        });
        fadeTimer.setRepeats(false);
        fadeTimer.start();
    }
}
