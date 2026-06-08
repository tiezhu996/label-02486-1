package com.dormitory.ui;

import com.dormitory.config.AppConstants;
import com.dormitory.ui.component.HeaderPanel;
import com.dormitory.ui.component.Refreshable;
import com.dormitory.ui.component.SidebarPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 主窗口框架
 * 包含侧边栏、顶部栏和内容区域（CardLayout）
 */
public class MainFrame extends JFrame {

    private static MainFrame instance;

    private SidebarPanel sidebarPanel;
    private HeaderPanel headerPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    /** 已创建的面板缓存 */
    private final Map<String, JPanel> panelCache = new HashMap<>();

    /** 菜单Key -> 页面标题 映射 */
    private final Map<String, String> menuTitleMap = new HashMap<>();

    /** 菜单Key -> 面板全限定类名 映射 */
    private final Map<String, String> menuPanelClassMap = new HashMap<>();

    public MainFrame() {
        instance = this;
        setTitle(AppConstants.APP_NAME + " v" + AppConstants.APP_VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 700));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        initMappings();
        initComponents();
        initListeners();

        // 加载默认面板
        String defaultKey = getDefaultMenuKey();
        if (defaultKey != null) {
            showPanel(defaultKey);
        }
    }

    /**
     * 获取主窗口实例
     */
    public static MainFrame getInstance() {
        return instance;
    }

    /**
     * 刷新指定菜单的面板数据（如果面板已创建且实现了Refreshable接口）
     *
     * @param menuKey 菜单标识
     */
    public void refreshPanel(String menuKey) {
        JPanel panel = panelCache.get(menuKey);
        if (panel instanceof Refreshable) {
            SwingUtilities.invokeLater(() -> ((Refreshable) panel).refreshData());
        }
    }

    /**
     * 初始化菜单映射
     */
    private void initMappings() {
        // 菜单Key -> 页面标题
        menuTitleMap.put("dashboard", "系统首页");
        menuTitleMap.put("student", "学生管理");
        menuTitleMap.put("building", "楼栋管理");
        menuTitleMap.put("room", "宿舍管理");
        menuTitleMap.put("fee", "费用管理");
        menuTitleMap.put("repair", "报修管理");
        menuTitleMap.put("nightcheck", "查寝管理");
        menuTitleMap.put("hygiene", "卫生检查");
        menuTitleMap.put("log", "操作日志");
        menuTitleMap.put("myinfo", "个人信息");
        menuTitleMap.put("myfee", "费用查询");
        menuTitleMap.put("myrepair", "在线报修");
        menuTitleMap.put("maintenance", "维修任务");

        // 菜单Key -> 面板全限定类名
        menuPanelClassMap.put("dashboard", "com.dormitory.ui.panel.DashboardPanel");
        menuPanelClassMap.put("student", "com.dormitory.ui.panel.StudentManagePanel");
        menuPanelClassMap.put("building", "com.dormitory.ui.panel.BuildingManagePanel");
        menuPanelClassMap.put("room", "com.dormitory.ui.panel.RoomManagePanel");
        menuPanelClassMap.put("fee", "com.dormitory.ui.panel.FeeManagePanel");
        menuPanelClassMap.put("repair", "com.dormitory.ui.panel.RepairManagePanel");
        menuPanelClassMap.put("nightcheck", "com.dormitory.ui.panel.NightCheckPanel");
        menuPanelClassMap.put("hygiene", "com.dormitory.ui.panel.HygienePanel");
        menuPanelClassMap.put("log", "com.dormitory.ui.panel.OperationLogPanel");
        menuPanelClassMap.put("myinfo", "com.dormitory.ui.panel.MyInfoPanel");
        menuPanelClassMap.put("myfee", "com.dormitory.ui.panel.MyFeePanel");
        menuPanelClassMap.put("myrepair", "com.dormitory.ui.panel.MyRepairPanel");
        menuPanelClassMap.put("maintenance", "com.dormitory.ui.panel.MaintenanceTaskPanel");
    }

    /**
     * 初始化界面组件
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppConstants.BG_MAIN);

        // 侧边栏
        sidebarPanel = new SidebarPanel();
        add(sidebarPanel, BorderLayout.WEST);

        // 顶部栏
        headerPanel = new HeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // 内容区域（CardLayout），最小宽高为 0 避免收起侧边栏时出现横向滚动条
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppConstants.BG_MAIN);
        contentPanel.setMinimumSize(new Dimension(0, 0));
        add(contentPanel, BorderLayout.CENTER);

        // 窗口宽度变小时自动收起侧边栏，避免内容挤在一起并减少横向滚动
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = getWidth();
                if (w > 0 && w < 900 && !sidebarPanel.isCollapsed()) {
                    sidebarPanel.setCollapsed(true);
                } else if (w >= 900 && sidebarPanel.isCollapsed()) {
                    sidebarPanel.setCollapsed(false);
                }
            }
        });
    }

    /**
     * 初始化事件监听
     */
    private void initListeners() {
        // 侧边栏菜单选中事件
        sidebarPanel.setOnMenuSelectedListener(menuKey -> showPanel(menuKey));

        // 顶部栏退出事件
        headerPanel.setOnLogoutListener(() -> {
            int result = JOptionPane.showConfirmDialog(
                    MainFrame.this,
                    "确定要退出登录吗？",
                    "确认退出",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                SessionManager.getInstance().logout();
                dispose();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }

    /**
     * 显示指定菜单对应的面板
     *
     * @param menuKey 菜单标识
     */
    private void showPanel(String menuKey) {
        // 更新标题
        String title = menuTitleMap.getOrDefault(menuKey, "未知页面");
        headerPanel.setTitle(title);

        // 懒加载面板
        if (!panelCache.containsKey(menuKey)) {
            JPanel panel = createPanel(menuKey);
            if (panel != null) {
                panelCache.put(menuKey, panel);
                contentPanel.add(panel, menuKey);
            } else {
                // 创建失败时显示占位面板
                JPanel placeholder = createPlaceholderPanel(title);
                panelCache.put(menuKey, placeholder);
                contentPanel.add(placeholder, menuKey);
            }
        }

        // 切换到目标面板
        cardLayout.show(contentPanel, menuKey);

        // 如果面板实现了Refreshable接口，自动刷新数据
        JPanel panel = panelCache.get(menuKey);
        if (panel instanceof Refreshable) {
            SwingUtilities.invokeLater(() -> ((Refreshable) panel).refreshData());
        }
    }

    /**
     * 通过反射创建面板实例
     */
    private JPanel createPanel(String menuKey) {
        String className = menuPanelClassMap.get(menuKey);
        if (className == null) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            if (instance instanceof JPanel) {
                return (JPanel) instance;
            }
        } catch (Exception e) {
            System.err.println("创建面板失败 [" + menuKey + "]: " + e.getMessage());
            Toast.show(this, "加载页面失败: " + menuKey, "error");
        }
        return null;
    }

    /**
     * 创建占位面板（当目标面板无法加载时）
     */
    private JPanel createPlaceholderPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AppConstants.BG_MAIN);

        JLabel label = new JLabel(title + " - 页面加载中...");
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SUBTITLE));
        label.setForeground(AppConstants.TEXT_SECONDARY);
        panel.add(label);

        return panel;
    }

    /**
     * 根据角色获取默认菜单Key
     */
    private String getDefaultMenuKey() {
        String role = SessionManager.getInstance().getCurrentRole();
        if (AppConstants.ROLE_ADMIN.equals(role)) {
            return "dashboard";
        } else if (AppConstants.ROLE_STUDENT.equals(role)) {
            return "myinfo";
        } else if (AppConstants.ROLE_MAINTENANCE.equals(role)) {
            return "maintenance";
        }
        // 回退到侧边栏默认
        return sidebarPanel.getDefaultMenuKey();
    }
}
