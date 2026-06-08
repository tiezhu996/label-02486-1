package com.dormitory.ui.component;

import com.dormitory.config.AppConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * 圆角面板组件
 * 支持圆角、自定义背景色和阴影效果
 */
public class RoundedPanel extends JPanel {

    private int radius;
    private Color backgroundColor;
    private boolean showShadow;

    public RoundedPanel() {
        this(AppConstants.RADIUS, AppConstants.BG_CARD, true);
    }

    public RoundedPanel(int radius) {
        this(radius, AppConstants.BG_CARD, true);
    }

    public RoundedPanel(int radius, Color backgroundColor) {
        this(radius, backgroundColor, true);
    }

    public RoundedPanel(int radius, Color backgroundColor, boolean showShadow) {
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        this.showShadow = showShadow;
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int shadowOffset = showShadow ? 3 : 0;
        int width = getWidth() - shadowOffset;
        int height = getHeight() - shadowOffset;

        // 绘制阴影
        if (showShadow) {
            g2.setColor(new Color(0, 0, 0, 20));
            g2.fill(new RoundRectangle2D.Double(shadowOffset, shadowOffset, width, height, radius, radius));
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fill(new RoundRectangle2D.Double(shadowOffset - 1, shadowOffset - 1, width + 1, height + 1, radius + 2, radius + 2));
        }

        // 绘制背景
        g2.setColor(backgroundColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, radius, radius));

        g2.dispose();
        super.paintComponent(g);
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public int getRadius() {
        return radius;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setShowShadow(boolean showShadow) {
        this.showShadow = showShadow;
        repaint();
    }
}
