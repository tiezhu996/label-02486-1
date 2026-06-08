package com.dormitory.ui.component;

import com.dormitory.config.AppConstants;

import javax.swing.*;
import java.awt.*;

/**
 * 统计卡片组件
 * 用于仪表盘展示关键数据指标
 */
public class StatsCard extends RoundedPanel {

    private JLabel valueLabel;
    private JLabel titleLabel;
    private Color accentColor;

    /**
     * 创建统计卡片
     *
     * @param title       卡片标题（指标名称）
     * @param value       卡片数值
     * @param accentColor 左侧强调色条颜色
     */
    public StatsCard(String title, String value, Color accentColor) {
        super(AppConstants.RADIUS, AppConstants.BG_CARD, true);
        this.accentColor = accentColor;
        setLayout(new BorderLayout());

        // 左侧彩色强调条
        JPanel accentBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        accentBar.setOpaque(false);
        accentBar.setPreferredSize(new Dimension(4, 0));

        // 内容面板
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(
                AppConstants.PADDING, AppConstants.PADDING + 4,
                AppConstants.PADDING, AppConstants.PADDING));

        // 标题标签
        titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
        titleLabel.setForeground(AppConstants.TEXT_SECONDARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 数值标签
        valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        valueLabel.setForeground(AppConstants.TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(valueLabel);

        add(accentBar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * 动态更新数值
     */
    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /**
     * 获取当前数值
     */
    public String getValue() {
        return valueLabel.getText();
    }

    /**
     * 更新标题
     */
    public void setTitle(String title) {
        titleLabel.setText(title);
    }
}
