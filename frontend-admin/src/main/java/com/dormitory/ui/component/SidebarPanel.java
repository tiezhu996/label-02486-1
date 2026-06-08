package com.dormitory.ui.component;

import com.dormitory.config.AppConstants;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 侧边栏导航面板
 * 根据用户角色动态显示菜单项
 */
public class SidebarPanel extends JPanel {

    /**
     * 菜单选中监听器接口
     */
    public interface OnMenuSelectedListener {
        void onMenuSelected(String menuKey);
    }

    private OnMenuSelectedListener listener;
    private final List<MenuItemPanel> menuItems = new ArrayList<>();
    private MenuItemPanel activeItem;
    private boolean collapsed = false;
    private JPanel titlePanel;
    private JLabel titleLabel;
    private JPanel menuPanel;
    private JButton toggleBtn;

    public SidebarPanel() {
        setBackground(AppConstants.SIDEBAR_BG);
        setLayout(new BorderLayout());
        updatePreferredSize();

        // 顶部标题区域（带 LOGO）
        titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setPreferredSize(new Dimension(AppConstants.SIDEBAR_WIDTH, 80));
        titlePanel.setLayout(new GridBagLayout());

        // LOGO 图标（自绘小房子）
        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                int cx = getWidth() / 2, cy = getHeight() / 2;
                // 屋顶三角形
                g2.setColor(new Color(0x4A90D9));
                int[] rx = {cx - s / 2, cx, cx + s / 2};
                int[] ry = {cy - 1, cy - s / 2 + 1, cy - 1};
                g2.fillPolygon(rx, ry, 3);
                // 房体
                g2.setColor(new Color(0x5DADE2));
                g2.fillRoundRect(cx - s / 3, cy - 2, s * 2 / 3, s / 2 - 1, 3, 3);
                // 门
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(cx - s / 10, cy + s / 10, s / 5, s / 3 - 2, 2, 2);
                g2.dispose();
            }
        };
        logoIcon.setOpaque(false);
        logoIcon.setPreferredSize(new Dimension(28, 28));

        titleLabel = new JLabel(" 宿舍管理系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JPanel titleContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        titleContent.setOpaque(false);
        titleContent.add(logoIcon);
        titleContent.add(titleLabel);
        titlePanel.add(titleContent);
        add(titlePanel, BorderLayout.NORTH);

        // 菜单列表区域
        menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        String role = SessionManager.getInstance().getCurrentRole();
        String[][] menus = getMenusByRole(role);

        for (String[] menu : menus) {
            MenuItemPanel item = new MenuItemPanel(menu[0], menu[1]);
            menuItems.add(item);
            menuPanel.add(item);
        }

        if (!menuItems.isEmpty()) {
            setActive(menuItems.get(0));
        }
        add(menuPanel, BorderLayout.CENTER);

        // 底部收起/展开按钮
        toggleBtn = new JButton("<<");
        toggleBtn.setToolTipText("收起/展开菜单");
        toggleBtn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
        toggleBtn.setForeground(Color.WHITE);
        toggleBtn.setBackground(AppConstants.SIDEBAR_ACTIVE);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setContentAreaFilled(true);
        toggleBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.addActionListener(e -> setCollapsed(!collapsed));
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(toggleBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updatePreferredSize() {
        int w = collapsed ? AppConstants.SIDEBAR_COLLAPSED_WIDTH : AppConstants.SIDEBAR_WIDTH;
        setPreferredSize(new Dimension(w, 0));
        setMinimumSize(new Dimension(w, 0));
        setMaximumSize(new Dimension(w, Integer.MAX_VALUE));
    }

    /**
     * 设置收起状态；宽度缩小时可调用此方法收起菜单，避免横向滚动条
     */
    public void setCollapsed(boolean collapsed) {
        if (this.collapsed == collapsed) return;
        this.collapsed = collapsed;
        toggleBtn.setText(collapsed ? ">>" : "<<");
        titleLabel.setVisible(!collapsed);
        titlePanel.setPreferredSize(new Dimension(collapsed ? AppConstants.SIDEBAR_COLLAPSED_WIDTH : AppConstants.SIDEBAR_WIDTH, 60));
        for (MenuItemPanel item : menuItems) {
            item.setCollapsed(collapsed);
        }
        updatePreferredSize();
        revalidate();
        repaint();
    }

    public boolean isCollapsed() {
        return collapsed;
    }

    /**
     * 根据角色获取菜单项 [menuKey, displayName]
     */
    private String[][] getMenusByRole(String role) {
        if (AppConstants.ROLE_ADMIN.equals(role)) {
            return new String[][]{
                    {"dashboard", "系统首页"},
                    {"student", "学生管理"},
                    {"building", "楼栋管理"},
                    {"room", "宿舍管理"},
                    {"fee", "费用管理"},
                    {"repair", "报修管理"},
                    {"nightcheck", "查寝管理"},
                    {"hygiene", "卫生检查"},
                    {"log", "操作日志"}
            };
        } else if (AppConstants.ROLE_STUDENT.equals(role)) {
            return new String[][]{
                    {"myinfo", "个人信息"},
                    {"myfee", "费用查询"},
                    {"myrepair", "在线报修"}
            };
        } else if (AppConstants.ROLE_MAINTENANCE.equals(role)) {
            return new String[][]{
                    {"maintenance", "维修任务"}
            };
        }
        return new String[0][];
    }

    /**
     * 设置活动菜单项
     */
    private void setActive(MenuItemPanel item) {
        if (activeItem != null) {
            activeItem.setActive(false);
        }
        activeItem = item;
        activeItem.setActive(true);
    }

    /**
     * 设置菜单选中监听器
     */
    public void setOnMenuSelectedListener(OnMenuSelectedListener listener) {
        this.listener = listener;
    }

    /**
     * 获取默认菜单Key
     */
    public String getDefaultMenuKey() {
        if (!menuItems.isEmpty()) {
            return menuItems.get(0).getMenuKey();
        }
        return null;
    }

    /**
     * 菜单项面板（支持收起时仅显示图标并居中）
     */
    private class MenuItemPanel extends JPanel {

        private final String menuKey;
        private final String displayName;
        private final String iconChar;
        private boolean isActive = false;
        private boolean isHovered = false;
        private boolean collapsed = false;
        private final JLabel label;

        public MenuItemPanel(String menuKey, String displayName) {
            this.menuKey = menuKey;
            this.displayName = displayName;
            this.iconChar = getIconChar(menuKey);

            setOpaque(false);
            setMaximumSize(new Dimension(AppConstants.SIDEBAR_WIDTH, 44));
            setPreferredSize(new Dimension(AppConstants.SIDEBAR_WIDTH, 44));
            setMinimumSize(new Dimension(AppConstants.SIDEBAR_WIDTH, 44));
            setLayout(new BorderLayout());
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            label = new JLabel("    " + displayName);
            label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
            label.setForeground(new Color(0xBDC3C7));
            label.setHorizontalAlignment(SwingConstants.LEFT);
            add(label, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    SidebarPanel.this.setActive(MenuItemPanel.this);
                    if (listener != null) {
                        listener.onMenuSelected(menuKey);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        private String getIconChar(String key) {
            switch (key) {
                case "dashboard": return "首";
                case "student": return "生";
                case "building": return "楼";
                case "room": return "舍";
                case "fee": return "费";
                case "repair": return "修";
                case "nightcheck": return "查";
                case "hygiene": return "卫";
                case "log": return "志";
                case "myinfo": return "个";
                case "myfee": return "费";
                case "myrepair": return "报";
                case "maintenance": return "维";
                default: return "·";
            }
        }

        void setCollapsed(boolean c) {
            if (collapsed == c) return;
            collapsed = c;
            int w = c ? AppConstants.SIDEBAR_COLLAPSED_WIDTH : AppConstants.SIDEBAR_WIDTH;
            setMaximumSize(new Dimension(w, 44));
            setPreferredSize(new Dimension(w, 44));
            setMinimumSize(new Dimension(w, 44));
            label.setText(c ? iconChar : "    " + displayName);
            label.setHorizontalAlignment(c ? SwingConstants.CENTER : SwingConstants.LEFT);
        }

        public String getMenuKey() {
            return menuKey;
        }

        public void setActive(boolean active) {
            this.isActive = active;
            if (active) {
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
            } else {
                label.setForeground(new Color(0xBDC3C7));
                label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isActive) {
                g2.setColor(AppConstants.SIDEBAR_ACTIVE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // 左侧高亮条
                g2.setColor(AppConstants.PRIMARY);
                g2.fillRect(0, 0, 3, getHeight());
            } else if (isHovered) {
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
