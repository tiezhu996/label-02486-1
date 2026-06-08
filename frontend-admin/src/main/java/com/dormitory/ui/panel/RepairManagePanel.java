package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.RepairRequest;
import com.dormitory.entity.User;
import com.dormitory.service.RepairService;
import com.dormitory.service.UserService;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 报修管理面板
 */
public class RepairManagePanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RepairService repairService = new RepairService();
    private final UserService userService = new UserService();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<RepairRequest> dataList = new ArrayList<>();

    public RepairManagePanel() {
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

        JLabel titleLabel = new JLabel("报修管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("状态筛选：");
        filterLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        filterLabel.setForeground(AppConstants.TEXT_SECONDARY);

        statusFilter = new JComboBox<>(new String[]{"全部", "待处理", "已分配", "进行中", "已完成", "已拒绝"});
        statusFilter.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        statusFilter.setPreferredSize(new Dimension(120, 32));
        statusFilter.addActionListener(e -> onFilterChanged());

        filterPanel.add(filterLabel);
        filterPanel.add(statusFilter);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);

        // ==================== 表格区域 ====================
        String[] columns = {"报修标题", "学生姓名", "房间号", "优先级", "状态", "维修人员", "报修时间", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 只有操作列可编辑（按钮点击）
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.setRowHeight(44);
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        table.getTableHeader().setBackground(AppConstants.BG_MAIN);
        table.getTableHeader().setForeground(AppConstants.TEXT_PRIMARY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setSelectionBackground(new Color(0x4A90D9, true).brighter());
        table.setGridColor(AppConstants.BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // 优先级渲染器
        table.getColumnModel().getColumn(3).setCellRenderer(new PriorityCellRenderer());
        // 状态渲染器
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        // 操作列
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(7).setMinWidth(200);

        // 设置列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(70);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(130);
        table.getColumnModel().getColumn(7).setPreferredWidth(200);

        TableTooltipUtil.install(table);

        JScrollPane scrollPane = new JScrollPane(table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);

        RoundedPanel tablePanel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
    }

    /**
     * 状态筛选变化（表格查询 loading 最少 300ms）
     */
    private void onFilterChanged() {
        String selected = (String) statusFilter.getSelectedItem();
        String statusCode = mapStatusToCode(selected);

        TableLoadingUtil.executeWithLoading(this,
                () -> statusCode == null ? repairService.findAll() : repairService.findByStatus(statusCode),
                result -> {
                    dataList = result;
                    loadTableData();
                },
                e -> Toast.show(RepairManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> repairService.findAll(),
                result -> {
                    dataList = result;
                    loadTableData();
                },
                e -> Toast.show(RepairManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (RepairRequest r : dataList) {
            tableModel.addRow(new Object[]{
                    r.getTitle(),
                    r.getStudentName() != null ? r.getStudentName() : "-",
                    r.getRoomNumber() != null ? r.getRoomNumber() : "-",
                    r.getPriority(),
                    r.getStatus(),
                    r.getMaintenanceName() != null ? r.getMaintenanceName() : "未分配",
                    r.getCreatedAt() != null ? r.getCreatedAt().format(DATE_FMT) : "-",
                    r.getStatus() // 用于操作按钮判断
            });
        }
    }

    private String mapStatusToCode(String displayName) {
        if (displayName == null) return null;
        switch (displayName) {
            case "待处理": return AppConstants.REPAIR_PENDING;
            case "已分配": return AppConstants.REPAIR_ASSIGNED;
            case "进行中": return AppConstants.REPAIR_IN_PROGRESS;
            case "已完成": return AppConstants.REPAIR_COMPLETED;
            case "已拒绝": return AppConstants.REPAIR_REJECTED;
            default: return null;
        }
    }

    // ==================== 分配维修人员对话框 ====================
    private void showAssignDialog(int row) {
        RepairRequest repair = dataList.get(row);
        List<User> maintenanceUsers = userService.findByRole(AppConstants.ROLE_MAINTENANCE);

        if (maintenanceUsers.isEmpty()) {
            Toast.show(this, "暂无可用的维修人员", "warning");
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "分配维修人员", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        contentPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel("选择维修人员：");
        lbl.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(lbl, gbc);

        JComboBox<String> userCombo = new JComboBox<>();
        for (User u : maintenanceUsers) {
            userCombo.addItem(u.getRealName() + " (" + u.getUsername() + ")");
        }
        userCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        userCombo.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1;
        contentPanel.add(userCombo, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton confirmBtn = new JButton("确认分配");
        confirmBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        confirmBtn.setBackground(AppConstants.PRIMARY);
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setPreferredSize(new Dimension(100, 34));
        confirmBtn.setFocusPainted(false);
        confirmBtn.addActionListener(e -> {
            int idx = userCombo.getSelectedIndex();
            if (idx >= 0) {
                try {
                    User selected = maintenanceUsers.get(idx);
                    repairService.assign(repair.getId(), selected.getId());
                    Toast.show(RepairManagePanel.this, "分配成功", "success");
                    dialog.dispose();
                    refreshData();
                } catch (Exception ex) {
                    Toast.show(RepairManagePanel.this, "分配失败: " + ex.getMessage(), "error");
                }
            }
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        cancelBtn.setPreferredSize(new Dimension(80, 34));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==================== 完成维修 ====================
    private void doComplete(int row) {
        RepairRequest repair = dataList.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确认将报修「" + repair.getTitle() + "」标记为已完成？",
                "确认操作", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                repairService.complete(repair.getId());
                Toast.show(this, "操作成功", "success");
                refreshData();
            } catch (Exception e) {
                Toast.show(this, "操作失败: " + e.getMessage(), "error");
            }
        }
    }

    // ==================== 查看详情对话框 ====================
    private void showDetailDialog(int row) {
        RepairRequest r = dataList.get(row);

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "报修详情", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(600, 560);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row2 = 0;
        addDetailRow(panel, gbc, row2++, "报修标题", r.getTitle());
        addDetailRow(panel, gbc, row2++, "学生姓名", r.getStudentName());
        addDetailRow(panel, gbc, row2++, "房间号", r.getRoomNumber());
        addDetailRow(panel, gbc, row2++, "优先级", getPriorityText(r.getPriority()));
        addDetailRow(panel, gbc, row2++, "状态", getStatusText(r.getStatus()));
        addDetailRow(panel, gbc, row2++, "维修人员", r.getMaintenanceName() != null ? r.getMaintenanceName() : "未分配");
        addDetailRow(panel, gbc, row2++, "报修时间", r.getCreatedAt() != null ? r.getCreatedAt().format(DATE_FMT) : "-");
        addDetailRow(panel, gbc, row2++, "分配时间", r.getAssignedAt() != null ? r.getAssignedAt().format(DATE_FMT) : "-");
        addDetailRow(panel, gbc, row2++, "完成时间", r.getCompletedAt() != null ? r.getCompletedAt().format(DATE_FMT) : "-");

        // 描述信息（多行）
        gbc.gridx = 0;
        gbc.gridy = row2;
        JLabel descLabel = new JLabel("问题描述：");
        descLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        descLabel.setForeground(AppConstants.TEXT_SECONDARY);
        panel.add(descLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JTextArea descArea = new JTextArea(r.getDescription() != null ? r.getDescription() : "-");
        descArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setRows(3);
        descArea.setBackground(new Color(0xF8F9FA));
        descArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        panel.add(new JScrollPane(descArea), gbc);
        row2++;

        addDetailRow(panel, gbc, row2++, "反馈", r.getFeedback() != null ? r.getFeedback() : "-");
        addDetailRow(panel, gbc, row2++, "评分", r.getRating() != null ? r.getRating() + " 分" : "-");

        // 填充
        gbc.gridy = row2;
        gbc.weighty = 1.0;
        panel.add(new JLabel(), gbc);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        closeBtn.setPreferredSize(new Dimension(80, 34));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(closeBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label + "：");
        lbl.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        lbl.setForeground(AppConstants.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JLabel val = new JLabel(value != null ? value : "-");
        val.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        val.setForeground(AppConstants.TEXT_PRIMARY);
        panel.add(val, gbc);
    }

    private String getPriorityText(String priority) {
        if (priority == null) return "-";
        switch (priority) {
            case "URGENT": return "紧急";
            case "HIGH": return "高";
            case "NORMAL": return "普通";
            case "LOW": return "低";
            default: return priority;
        }
    }

    private String getStatusText(String status) {
        if (status == null) return "-";
        switch (status) {
            case "PENDING": return "待处理";
            case "ASSIGNED": return "已分配";
            case "IN_PROGRESS": return "进行中";
            case "COMPLETED": return "已完成";
            case "REJECTED": return "已拒绝";
            default: return status;
        }
    }

    // ==================== 优先级渲染器 ====================
    private class PriorityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));

            String priority = value != null ? value.toString() : "";
            switch (priority) {
                case "URGENT":
                    setText("紧急");
                    if (!isSelected) setForeground(AppConstants.DANGER);
                    break;
                case "HIGH":
                    setText("高");
                    if (!isSelected) setForeground(new Color(0xE67E22));
                    break;
                case "NORMAL":
                    setText("普通");
                    if (!isSelected) setForeground(AppConstants.PRIMARY);
                    break;
                case "LOW":
                    setText("低");
                    if (!isSelected) setForeground(AppConstants.TEXT_SECONDARY);
                    break;
                default:
                    setText(priority);
                    if (!isSelected) setForeground(AppConstants.TEXT_PRIMARY);
            }
            return this;
        }
    }

    // ==================== 状态渲染器 ====================
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            String status = value != null ? value.toString() : "";
            JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));
            label.setOpaque(true);

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
            } else {
                label.setBackground(Color.WHITE);
                switch (status) {
                    case "PENDING":
                        label.setText("待处理");
                        label.setForeground(new Color(0xE67E22));
                        break;
                    case "ASSIGNED":
                        label.setText("已分配");
                        label.setForeground(AppConstants.PRIMARY);
                        break;
                    case "IN_PROGRESS":
                        label.setText("进行中");
                        label.setForeground(AppConstants.SECONDARY);
                        break;
                    case "COMPLETED":
                        label.setText("已完成");
                        label.setForeground(AppConstants.SUCCESS);
                        break;
                    case "REJECTED":
                        label.setText("已拒绝");
                        label.setForeground(AppConstants.DANGER);
                        break;
                    default:
                        label.setText(status);
                        label.setForeground(AppConstants.TEXT_PRIMARY);
                }
            }
            return label;
        }
    }

    // ==================== 操作列渲染器 ====================
    private class ActionCellRenderer extends JPanel implements TableCellRenderer {

        public ActionCellRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            removeAll();
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            String status = value != null ? value.toString() : "";

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            if (AppConstants.REPAIR_PENDING.equals(status)) {
                JButton assignBtn = createSmallButton("分配", AppConstants.PRIMARY);
                inner.add(assignBtn);
            }
            if (AppConstants.REPAIR_ASSIGNED.equals(status) || AppConstants.REPAIR_IN_PROGRESS.equals(status)) {
                JButton completeBtn = createSmallButton("完成", AppConstants.SUCCESS);
                inner.add(completeBtn);
            }
            JButton detailBtn = createSmallButton("查看详情", AppConstants.TEXT_SECONDARY);
            inner.add(detailBtn);
            add(inner);

            return this;
        }
    }

    // ==================== 操作列编辑器 ====================
    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private int currentRow;
        private Object currentValue;

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            currentValue = value;
            panel.removeAll();
            panel.setBackground(Color.WHITE);

            String status = value != null ? value.toString() : "";

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            if (AppConstants.REPAIR_PENDING.equals(status)) {
                JButton assignBtn = createSmallButton("分配", AppConstants.PRIMARY);
                assignBtn.addActionListener(e -> {
                    fireEditingStopped();
                    SwingUtilities.invokeLater(() -> showAssignDialog(currentRow));
                });
                inner.add(assignBtn);
            }
            if (AppConstants.REPAIR_ASSIGNED.equals(status) || AppConstants.REPAIR_IN_PROGRESS.equals(status)) {
                JButton completeBtn = createSmallButton("完成", AppConstants.SUCCESS);
                completeBtn.addActionListener(e -> {
                    fireEditingStopped();
                    SwingUtilities.invokeLater(() -> doComplete(currentRow));
                });
                inner.add(completeBtn);
            }
            JButton detailBtn = createSmallButton("查看详情", AppConstants.TEXT_SECONDARY);
            detailBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> showDetailDialog(currentRow));
            });
            inner.add(detailBtn);
            panel.add(inner);

            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return currentValue;
        }
    }

    private static JButton createSmallButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
        btn.setForeground(color);
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
