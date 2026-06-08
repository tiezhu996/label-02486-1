package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.RepairRequest;
import com.dormitory.entity.Student;
import com.dormitory.service.RepairService;
import com.dormitory.service.StudentService;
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
 * 在线报修面板
 * 学生提交报修申请及查看报修记录
 */
public class MyRepairPanel extends JPanel {

    private final StudentService studentService = new StudentService();
    private final RepairService repairService = new RepairService();

    private Student currentStudent;
    private JTable repairTable;
    private DefaultTableModel tableModel;

    public MyRepairPanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 顶部区域：标题 + 提交按钮
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titleLabel = new JLabel("在线报修");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton submitBtn = new JButton("提交报修");
        submitBtn.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        submitBtn.setBackground(AppConstants.PRIMARY);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorderPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setPreferredSize(new Dimension(120, 36));
        submitBtn.addActionListener(e -> showSubmitDialog());
        headerPanel.add(submitBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 表格
        String[] columnNames = {"报修标题", "状态", "优先级", "维修人员", "报修时间", "完成时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        repairTable = new JTable(tableModel);
        repairTable.setRowHeight(40);
        repairTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        repairTable.setSelectionBackground(new Color(AppConstants.PRIMARY.getRed(), AppConstants.PRIMARY.getGreen(), AppConstants.PRIMARY.getBlue(), 40));
        repairTable.setSelectionForeground(AppConstants.TEXT_PRIMARY);
        repairTable.setGridColor(AppConstants.BORDER);
        repairTable.setShowGrid(true);
        repairTable.setIntercellSpacing(new Dimension(0, 1));

        // 表头样式
        JTableHeader header = repairTable.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 44));
        header.setReorderingAllowed(false);

        // 状态列自定义渲染
        repairTable.getColumnModel().getColumn(1).setCellRenderer(new StatusCellRenderer());
        // 优先级列自定义渲染
        repairTable.getColumnModel().getColumn(2).setCellRenderer(new PriorityCellRenderer());

        // 设置列宽
        TableColumnModel columnModel = repairTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(180);
        columnModel.getColumn(1).setPreferredWidth(90);
        columnModel.getColumn(2).setPreferredWidth(80);
        columnModel.getColumn(3).setPreferredWidth(100);
        columnModel.getColumn(4).setPreferredWidth(150);
        columnModel.getColumn(5).setPreferredWidth(150);

        // 默认居中（除了标题列）
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            if (i != 0 && i != 1 && i != 2) { // 状态和优先级使用自定义渲染器
                repairTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        RoundedPanel tableCard = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        TableTooltipUtil.install(repairTable);

        JScrollPane scrollPane = new JScrollPane(repairTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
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
                    currentStudent = studentService.findByUserId(userId);
                    if (currentStudent == null) {
                        return new ArrayList<RepairRequest>();
                    }
                    return repairService.findByStudentId(currentStudent.getId());
                },
                repairs -> {
                    tableModel.setRowCount(0);
                    if (repairs != null) {
                        for (RepairRequest r : repairs) {
                            tableModel.addRow(new Object[]{
                                    r.getTitle() != null ? r.getTitle() : "-",
                                    convertStatus(r.getStatus()),
                                    convertPriority(r.getPriority()),
                                    r.getMaintenanceName() != null ? r.getMaintenanceName() : "-",
                                    DateUtil.formatDateTime(r.getCreatedAt()),
                                    DateUtil.formatDateTime(r.getCompletedAt())
                            });
                        }
                    }
                },
                e -> e.printStackTrace()
        );
    }

    /**
     * 显示提交报修对话框
     */
    private void showSubmitDialog() {
        if (currentStudent == null) {
            Toast.show(this, "暂无学生信息，无法提交报修", "warning");
            return;
        }

        Window window = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(window instanceof Frame ? (Frame) window : null, "提交报修", true);
        dialog.setSize(580, 520);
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
        Font fieldFont = new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY);

        // 报修标题
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel titleFieldLabel = new JLabel("报修标题：");
        titleFieldLabel.setFont(labelFont);
        titleFieldLabel.setForeground(AppConstants.TEXT_SECONDARY);
        mainPanel.add(titleFieldLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JTextField titleField = new JTextField(20);
        titleField.setFont(fieldFont);
        titleField.setPreferredSize(new Dimension(280, 32));
        mainPanel.add(titleField, gbc);

        // 问题描述
        gbc.gridx = 0;
        gbc.gridy = 1;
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
        JTextArea descArea = new JTextArea(5, 20);
        descArea.setFont(fieldFont);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(280, 120));
        mainPanel.add(descScroll, gbc);

        // 优先级
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel priorityLabel = new JLabel("优先级：");
        priorityLabel.setFont(labelFont);
        priorityLabel.setForeground(AppConstants.TEXT_SECONDARY);
        mainPanel.add(priorityLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        String[] priorityOptions = {"普通", "紧急", "高", "低"};
        JComboBox<String> priorityCombo = new JComboBox<>(priorityOptions);
        priorityCombo.setFont(fieldFont);
        priorityCombo.setPreferredSize(new Dimension(280, 32));
        mainPanel.add(priorityCombo, gbc);

        // 按钮区域
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        btnPanel.setOpaque(false);

        JButton confirmBtn = new JButton("提交");
        confirmBtn.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        confirmBtn.setBackground(AppConstants.PRIMARY);
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorderPainted(false);
        confirmBtn.setPreferredSize(new Dimension(100, 36));
        confirmBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        confirmBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            if (title.isEmpty()) {
                Toast.show(dialog, "请输入报修标题", "warning");
                return;
            }
            if (desc.isEmpty()) {
                Toast.show(dialog, "请输入问题描述", "warning");
                return;
            }

            String priorityValue = convertPriorityToCode((String) priorityCombo.getSelectedItem());

            RepairRequest request = new RepairRequest();
            request.setStudentId(currentStudent.getId());
            request.setRoomId(currentStudent.getRoomId());
            request.setTitle(title);
            request.setDescription(desc);
            request.setPriority(priorityValue);
            request.setStatus(AppConstants.REPAIR_PENDING);

            try {
                repairService.save(request);
                Toast.show(this, "报修提交成功", "success");
                dialog.dispose();
                refreshData();
            } catch (Exception ex) {
                Toast.show(dialog, "提交失败：" + ex.getMessage(), "error");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        mainPanel.add(btnPanel, gbc);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * 优先级中文转代码
     */
    private String convertPriorityToCode(String priority) {
        if (priority == null) return AppConstants.PRIORITY_NORMAL;
        switch (priority) {
            case "紧急":
                return AppConstants.PRIORITY_URGENT;
            case "高":
                return AppConstants.PRIORITY_HIGH;
            case "低":
                return AppConstants.PRIORITY_LOW;
            case "普通":
            default:
                return AppConstants.PRIORITY_NORMAL;
        }
    }

    /**
     * 状态代码转中文
     */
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

    /**
     * 优先级代码转中文
     */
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

    /**
     * 状态列自定义渲染器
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
                        label.setForeground(new Color(0xE67E22)); // 橙色
                        break;
                    case "已分配":
                        label.setForeground(AppConstants.PRIMARY); // 蓝色
                        break;
                    case "进行中":
                        label.setForeground(AppConstants.SECONDARY); // 紫色
                        break;
                    case "已完成":
                        label.setForeground(AppConstants.SUCCESS); // 绿色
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
     * 优先级列自定义渲染器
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
}
