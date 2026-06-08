package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.OperationLog;
import com.dormitory.service.LogService;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;
import com.dormitory.ui.component.Toast;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志面板
 */
public class OperationLogPanel extends JPanel {

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String[] MODULES = {
            "全部", "用户管理", "学生管理", "楼栋管理", "房间管理", "费用管理", "报修管理", "查寝管理", "卫生检查"
    };

    private final LogService logService = new LogService();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> moduleFilter;
    private List<OperationLog> dataList = new ArrayList<>();

    public OperationLogPanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(AppConstants.PADDING, AppConstants.PADDING,
                AppConstants.PADDING, AppConstants.PADDING));

        // ==================== 顶部区域 ====================
        RoundedPanel topPanel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        topPanel.setLayout(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("操作日志");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        // 搜索框
        searchField = new JTextField();
        searchField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        searchField.setPreferredSize(new Dimension(180, 32));
        searchField.setToolTipText("输入关键字搜索");

        JButton searchBtn = new JButton("搜索");
        searchBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        searchBtn.setBackground(AppConstants.PRIMARY);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setPreferredSize(new Dimension(70, 32));
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> doSearch());

        // 回车搜索
        searchField.addActionListener(e -> doSearch());

        // 模块筛选
        JLabel moduleLabel = new JLabel("模块：");
        moduleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        moduleLabel.setForeground(AppConstants.TEXT_SECONDARY);

        moduleFilter = new JComboBox<>(MODULES);
        moduleFilter.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        moduleFilter.setPreferredSize(new Dimension(120, 32));
        moduleFilter.addActionListener(e -> onModuleFilterChanged());

        filterPanel.add(searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(Box.createHorizontalStrut(12));
        filterPanel.add(moduleLabel);
        filterPanel.add(moduleFilter);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);

        // ==================== 表格区域 ====================
        String[] columns = {"操作人", "操作类型", "功能模块", "操作详情", "操作时间"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        table.getTableHeader().setBackground(AppConstants.BG_MAIN);
        table.getTableHeader().setForeground(AppConstants.TEXT_PRIMARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setSelectionBackground(new Color(0x4A90D9, true).brighter());
        table.setGridColor(AppConstants.BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // 模块列渲染器
        table.getColumnModel().getColumn(2).setCellRenderer(new ModuleCellRenderer());

        // 时间列居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(300);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);

        TableTooltipUtil.install(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        RoundedPanel tablePanel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> logService.findAll(),
                result -> {
                    dataList = result;
                    loadTableData();
                },
                e -> Toast.show(OperationLogPanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (OperationLog log : dataList) {
            tableModel.addRow(new Object[]{
                    log.getUsername() != null ? log.getUsername() : "-",
                    log.getOperation() != null ? log.getOperation() : "-",
                    log.getModule() != null ? log.getModule() : "-",
                    log.getDetail() != null ? log.getDetail() : "-",
                    log.getCreatedAt() != null ? log.getCreatedAt().format(DATETIME_FMT) : "-"
            });
        }
    }

    /**
     * 关键字搜索（表格查询 loading 最少 300ms）
     */
    private void doSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshData();
            return;
        }

        TableLoadingUtil.executeWithLoading(this,
                () -> logService.search(keyword),
                result -> {
                    dataList = result;
                    loadTableData();
                    // 重置模块筛选
                    moduleFilter.setSelectedIndex(0);
                },
                e -> Toast.show(OperationLogPanel.this, "搜索失败: " + e.getMessage(), "error")
        );
    }

    /**
     * 模块筛选变化（表格查询 loading 最少 300ms）
     */
    private void onModuleFilterChanged() {
        String selected = (String) moduleFilter.getSelectedItem();
        if ("全部".equals(selected) || selected == null) {
            refreshData();
            return;
        }

        TableLoadingUtil.executeWithLoading(this,
                () -> logService.findByModule(selected),
                result -> {
                    dataList = result;
                    loadTableData();
                    // 清空搜索框
                    searchField.setText("");
                },
                e -> Toast.show(OperationLogPanel.this, "筛选失败: " + e.getMessage(), "error")
        );
    }

    // ==================== 模块列渲染器 ====================
    private static class ModuleCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));

            String module = value != null ? value.toString() : "";
            if (!isSelected) {
                switch (module) {
                    case "用户管理":
                        setForeground(AppConstants.PRIMARY);
                        break;
                    case "学生管理":
                        setForeground(new Color(0x6C5CE7));
                        break;
                    case "楼栋管理":
                    case "房间管理":
                        setForeground(new Color(0x00B894));
                        break;
                    case "费用管理":
                        setForeground(new Color(0xE67E22));
                        break;
                    case "报修管理":
                        setForeground(new Color(0xE17055));
                        break;
                    case "查寝管理":
                        setForeground(new Color(0x0984E3));
                        break;
                    case "卫生检查":
                        setForeground(new Color(0x00CEC9));
                        break;
                    default:
                        setForeground(AppConstants.TEXT_PRIMARY);
                }
            }
            return this;
        }
    }
}
