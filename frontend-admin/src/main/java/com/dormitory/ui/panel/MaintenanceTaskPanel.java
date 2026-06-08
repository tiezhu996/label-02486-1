package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.RepairRequest;
import com.dormitory.service.RepairService;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;
import com.dormitory.util.DateUtil;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 维修任务面板
 * 维修人员查看和管理分配给自己的维修任务
 */
public class MaintenanceTaskPanel extends JPanel {

    private final RepairService repairService = new RepairService();

    private JTable taskTable;
    private DefaultTableModel tableModel;
    private List<RepairRequest> taskList = new ArrayList<>();

    public MaintenanceTaskPanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 标题
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titleLabel = new JLabel("维修任务");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"报修标题", "学生姓名", "房间号", "优先级", "状态", "报修时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 只有操作列可交互
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        taskTable.setRowHeight(44);
        taskTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        taskTable.setSelectionBackground(new Color(AppConstants.PRIMARY.getRed(), AppConstants.PRIMARY.getGreen(), AppConstants.PRIMARY.getBlue(), 40));
        taskTable.setSelectionForeground(AppConstants.TEXT_PRIMARY);
        taskTable.setGridColor(AppConstants.BORDER);
        taskTable.setShowGrid(true);
        taskTable.setIntercellSpacing(new Dimension(0, 1));

        // 表头样式
        JTableHeader header = taskTable.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 44));
        header.setReorderingAllowed(false);

        // 状态列自定义渲染
        taskTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        // 优先级列自定义渲染
        taskTable.getColumnModel().getColumn(3).setCellRenderer(new PriorityCellRenderer());
        // 操作列渲染与编辑
        taskTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        taskTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor());

        // 设置列宽
        TableColumnModel columnModel = taskTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(160);
        columnModel.getColumn(1).setPreferredWidth(90);
        columnModel.getColumn(2).setPreferredWidth(80);
        columnModel.getColumn(3).setPreferredWidth(70);
        columnModel.getColumn(4).setPreferredWidth(80);
        columnModel.getColumn(5).setPreferredWidth(150);
        columnModel.getColumn(6).setPreferredWidth(190);
        columnModel.getColumn(6).setMinWidth(190);

        // 默认居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            if (i != 3 && i != 4 && i != 6) {
                taskTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        RoundedPanel tableCard = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        TableTooltipUtil.install(taskTable);

        JScrollPane scrollPane = new JScrollPane(taskTable,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> {
                    Long userId = SessionManager.getInstance().getCurrentUserId();
                    if (userId == null) {
                        return new ArrayList<RepairRequest>();
                    }

                    List<RepairRequest> myTasks = repairService.findByMaintenanceUserId(userId);

                    // 如果没有专属任务，加载所有待处理任务（PENDING）和分配给自己的任务
                    if (myTasks == null || myTasks.isEmpty()) {
                        List<RepairRequest> allTasks = repairService.findAll();
                        List<RepairRequest> result = new ArrayList<>();
                        if (allTasks != null) {
                            for (RepairRequest r : allTasks) {
                                if (AppConstants.REPAIR_PENDING.equals(r.getStatus())) {
                                    result.add(r);
                                } else if (AppConstants.REPAIR_ASSIGNED.equals(r.getStatus())
                                        && userId.equals(r.getMaintenanceUserId())) {
                                    result.add(r);
                                }
                            }
                        }
                        return result;
                    }

                    return myTasks;
                },
                result -> {
                    taskList = result;
                    tableModel.setRowCount(0);

                    if (taskList != null) {
                        for (RepairRequest r : taskList) {
                            tableModel.addRow(new Object[]{
                                    r.getTitle() != null ? r.getTitle() : "-",
                                    r.getStudentName() != null ? r.getStudentName() : "-",
                                    r.getRoomNumber() != null ? r.getRoomNumber() : "-",
                                    convertPriority(r.getPriority()),
                                    convertStatus(r.getStatus()),
                                    DateUtil.formatDateTime(r.getCreatedAt()),
                                    r.getStatus() // 用于操作按钮判断
                            });
                        }
                    }
                },
                e -> e.printStackTrace()
        );
    }

    /**
     * 显示报修详情对话框
     */
    private void showDetailDialog(RepairRequest repair) {
        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(window instanceof Frame ? (Frame) window : null, "报修详情", true);
        dialog.setSize(580, 580);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY);
        Font valueFont = new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY);

        String[][] fields = {
                {"报修标题", repair.getTitle()},
                {"学生姓名", repair.getStudentName()},
                {"房间号", repair.getRoomNumber()},
                {"优先级", convertPriority(repair.getPriority())},
                {"状态", convertStatus(repair.getStatus())},
                {"维修人员", repair.getMaintenanceName()},
                {"报修时间", DateUtil.formatDateTime(repair.getCreatedAt())},
                {"完成时间", DateUtil.formatDateTime(repair.getCompletedAt())},
                {"反馈", repair.getFeedback()}
        };

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            JLabel label = new JLabel(fields[i][0] + "：");
            label.setFont(labelFont);
            label.setForeground(AppConstants.TEXT_SECONDARY);
            label.setPreferredSize(new Dimension(90, 28));
            mainPanel.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            String valText = (fields[i][1] != null && !fields[i][1].isEmpty()) ? fields[i][1] : "-";
            JLabel value = new JLabel(valText);
            value.setFont(valueFont);
            value.setForeground(AppConstants.TEXT_PRIMARY);
            mainPanel.add(value, gbc);
        }

        // 问题描述（多行）
        gbc.gridx = 0;
        gbc.gridy = fields.length;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel descLabel = new JLabel("问题描述：");
        descLabel.setFont(labelFont);
        descLabel.setForeground(AppConstants.TEXT_SECONDARY);
        mainPanel.add(descLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea descArea = new JTextArea(repair.getDescription() != null ? repair.getDescription() : "-");
        descArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(AppConstants.BG_MAIN);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(280, 80));
        mainPanel.add(descScroll, gbc);

        // 关闭按钮
        gbc.gridx = 0;
        gbc.gridy = fields.length + 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        closeBtn.setPreferredSize(new Dimension(100, 36));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dialog.dispose());
        mainPanel.add(closeBtn, gbc);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * 完成维修操作
     */
    private void completeRepair(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= taskList.size()) {
            return;
        }
        RepairRequest repair = taskList.get(rowIndex);
        String status = repair.getStatus();

        if (!AppConstants.REPAIR_ASSIGNED.equals(status) && !AppConstants.REPAIR_IN_PROGRESS.equals(status)) {
            Toast.show(this, "当前状态不支持完成操作", "warning");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确认完成该维修任务？", "确认",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                repairService.complete(repair.getId());
                Toast.show(this, "维修任务已完成", "success");
                refreshData();
            } catch (Exception e) {
                Toast.show(this, "操作失败：" + e.getMessage(), "error");
            }
        }
    }

    // ========== 辅助方法 ==========

    private String convertStatus(String status) {
        if (status == null) return "-";
        switch (status) {
            case AppConstants.REPAIR_PENDING:
                return "待处理";
            case AppConstants.REPAIR_ASSIGNED:
                return "已分配";
            case AppConstants.REPAIR_IN_PROGRESS:
                return "进行中";
            case AppConstants.REPAIR_COMPLETED:
                return "已完成";
            default:
                return status;
        }
    }

    private String convertPriority(String priority) {
        if (priority == null) return "-";
        switch (priority) {
            case AppConstants.PRIORITY_URGENT:
                return "紧急";
            case AppConstants.PRIORITY_HIGH:
                return "高";
            case AppConstants.PRIORITY_LOW:
                return "低";
            case AppConstants.PRIORITY_NORMAL:
                return "普通";
            default:
                return priority;
        }
    }

    // ========== 自定义渲染器与编辑器 ==========

    /**
     * 状态列渲染器
     */
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));

            String text = value != null ? value.toString() : "";
            if (!isSelected) {
                switch (text) {
                    case "待处理":
                        label.setForeground(new Color(0xE67E22));
                        break;
                    case "已分配":
                        label.setForeground(AppConstants.PRIMARY);
                        break;
                    case "进行中":
                        label.setForeground(AppConstants.SECONDARY);
                        break;
                    case "已完成":
                        label.setForeground(AppConstants.SUCCESS);
                        break;
                    default:
                        label.setForeground(AppConstants.TEXT_PRIMARY);
                        break;
                }
            }
            return label;
        }
    }

    /**
     * 优先级列渲染器
     */
    private class PriorityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));

            String text = value != null ? value.toString() : "";
            if (!isSelected) {
                switch (text) {
                    case "紧急":
                        label.setForeground(AppConstants.DANGER);
                        break;
                    case "高":
                        label.setForeground(new Color(0xE67E22));
                        break;
                    case "低":
                        label.setForeground(AppConstants.TEXT_SECONDARY);
                        break;
                    default:
                        label.setForeground(AppConstants.PRIMARY);
                        break;
                }
            }
            return label;
        }
    }

    /**
     * 操作列按钮渲染器
     */
    private class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton completeBtn = new JButton("完成维修");
        private final JButton detailBtn = new JButton("查看详情");

        public ButtonRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);

            completeBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
            completeBtn.setBackground(AppConstants.SUCCESS);
            completeBtn.setForeground(Color.WHITE);
            completeBtn.setFocusPainted(false);
            completeBtn.setBorderPainted(false);
            completeBtn.setPreferredSize(new Dimension(80, 28));

            detailBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
            detailBtn.setBackground(AppConstants.PRIMARY);
            detailBtn.setForeground(Color.WHITE);
            detailBtn.setFocusPainted(false);
            detailBtn.setBorderPainted(false);
            detailBtn.setPreferredSize(new Dimension(80, 28));

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            inner.setOpaque(false);
            inner.add(completeBtn);
            inner.add(detailBtn);
            add(inner);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String status = value != null ? value.toString() : "";
            boolean canComplete = AppConstants.REPAIR_ASSIGNED.equals(status)
                    || AppConstants.REPAIR_IN_PROGRESS.equals(status);
            completeBtn.setVisible(canComplete);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(Color.WHITE);
            }
            return this;
        }
    }

    /**
     * 操作列按钮编辑器
     */
    private class ButtonEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JButton completeBtn = new JButton("完成维修");
        private final JButton detailBtn = new JButton("查看详情");
        private int editingRow = -1;

        public ButtonEditor() {
            panel.setOpaque(true);
            panel.setBackground(Color.WHITE);

            completeBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
            completeBtn.setBackground(AppConstants.SUCCESS);
            completeBtn.setForeground(Color.WHITE);
            completeBtn.setFocusPainted(false);
            completeBtn.setBorderPainted(false);
            completeBtn.setPreferredSize(new Dimension(80, 28));
            completeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            detailBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
            detailBtn.setBackground(AppConstants.PRIMARY);
            detailBtn.setForeground(Color.WHITE);
            detailBtn.setFocusPainted(false);
            detailBtn.setBorderPainted(false);
            detailBtn.setPreferredSize(new Dimension(80, 28));
            detailBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            completeBtn.addActionListener(e -> {
                fireEditingStopped();
                completeRepair(editingRow);
            });

            detailBtn.addActionListener(e -> {
                fireEditingStopped();
                if (editingRow >= 0 && editingRow < taskList.size()) {
                    showDetailDialog(taskList.get(editingRow));
                }
            });

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            inner.setOpaque(false);
            inner.add(completeBtn);
            inner.add(detailBtn);
            panel.add(inner);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            editingRow = row;
            String status = value != null ? value.toString() : "";
            boolean canComplete = AppConstants.REPAIR_ASSIGNED.equals(status)
                    || AppConstants.REPAIR_IN_PROGRESS.equals(status);
            completeBtn.setVisible(canComplete);
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}
