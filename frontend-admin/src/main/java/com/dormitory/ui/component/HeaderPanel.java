package com.dormitory.ui.component;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;

/**
 * 顶部标题栏面板
 * 显示当前页面标题、用户头像+用户名（点击弹出退出登录）
 */
public class HeaderPanel extends JPanel {

    /**
     * 登出监听器接口
     */
    public interface OnLogoutListener {
        void onLogout();
    }

    private OnLogoutListener logoutListener;
    private JLabel titleLabel;

    public HeaderPanel() {
        setPreferredSize(new Dimension(0, AppConstants.HEADER_HEIGHT));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER));
        setLayout(new BorderLayout());

        // 左侧：页面标题
        titleLabel = new JLabel("  系统首页");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SUBTITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, AppConstants.PADDING, 0, 0));
        add(titleLabel, BorderLayout.WEST);

        // 右侧：头像 + 用户名（点击弹出退出菜单）
        User user = SessionManager.getInstance().getCurrentUser();
        String realName = user != null ? user.getRealName() : "";

        // 圆形头像（取用户名首字）
        int avatarSize = 32;
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // 圆形背景
                g2.setColor(AppConstants.PRIMARY);
                g2.fill(new Ellipse2D.Double(0, 0, avatarSize, avatarSize));
                // 首字
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
                String initial = realName.isEmpty() ? "?" : realName.substring(0, 1);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (avatarSize - fm.stringWidth(initial)) / 2;
                int ty = (avatarSize - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(initial, tx, ty);
                g2.dispose();
            }
        };
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(avatarSize, avatarSize));

        JLabel nameLabel = new JLabel(realName);
        nameLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        nameLabel.setForeground(AppConstants.TEXT_PRIMARY);

        // 下拉箭头（自绘三角形，避免字体不支持）
        JPanel arrowPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppConstants.TEXT_SECONDARY);
                int w = getWidth(), h = getHeight();
                int[] xPoints = {w / 2 - 4, w / 2 + 4, w / 2};
                int[] yPoints = {h / 2 - 2, h / 2 - 2, h / 2 + 3};
                g2.fillPolygon(xPoints, yPoints, 3);
                g2.dispose();
            }
        };
        arrowPanel.setOpaque(false);
        arrowPanel.setPreferredSize(new Dimension(14, 14));

        // 组合头像+用户名+箭头为一个可点击区域
        JPanel userBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        userBtn.setOpaque(false);
        userBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        userBtn.add(avatarPanel);
        userBtn.add(nameLabel);
        userBtn.add(arrowPanel);

        // 弹出菜单
        JPopupMenu popupMenu = new JPopupMenu();
        popupMenu.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER));

        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        logoutItem.setIcon(null);
        logoutItem.addActionListener(e -> {
            if (logoutListener != null) {
                logoutListener.onLogout();
            }
        });
        popupMenu.add(logoutItem);

        userBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                popupMenu.show(userBtn, userBtn.getWidth() - popupMenu.getPreferredSize().width, userBtn.getHeight());
            }
        });

        // 垂直居中包装
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, AppConstants.PADDING));
        rightWrapper.add(userBtn);
        add(rightWrapper, BorderLayout.EAST);
    }

    /**
     * 更新页面标题
     */
    public void setTitle(String title) {
        titleLabel.setText("  " + title);
    }

    /**
     * 设置登出监听器
     */
    public void setOnLogoutListener(OnLogoutListener listener) {
        this.logoutListener = listener;
    }
}
