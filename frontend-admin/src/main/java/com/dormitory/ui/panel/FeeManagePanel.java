package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Fee;
import com.dormitory.entity.Student;
import com.dormitory.service.FeeService;
import com.dormitory.service.StudentService;
import com.dormitory.ui.MainFrame;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;
import com.dormitory.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 费用管理面板
 * 支持费用信息的增删改查、状态筛选、标记已缴费和批量标记逾期
 */
public class FeeManagePanel extends JPanel {

    private final FeeService feeService = new FeeService();
    private final StudentService studentService = new StudentService();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<Fee> currentFees = new ArrayList<>();

    private static final Color OVERDUE_BG_COLOR = new Color(0xFDECEA);
    private static final Color OVERDUE_ALT_BG_COLOR = new Color(0xFBE5E2);

    // 状态筛选值映射
    private static final String[] FILTER_LABELS = {"全部", "未缴费", "已缴费", "已逾期"};
    private static final String[] FILTER_VALUES = {null, AppConstants.FEE_UNPAID, AppConstants.FEE_PAID, AppConstants.FEE_OVERDUE};

    public FeeManagePanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ===== 顶部工具栏 =====
        JPanel topPanel = new JPanel(new BorderLayout(12, 0));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titleLabel = new JLabel("费用管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        // 状态筛选
        JLabel filterLabel = new JLabel("状态筛选：");
        filterLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        filterLabel.setForeground(AppConstants.TEXT_SECONDARY);
        rightPanel.add(filterLabel);

        statusFilter = new JComboBox<>(FILTER_LABELS);
        statusFilter.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        statusFilter.setPreferredSize(new Dimension(120, 36));
        statusFilter.addActionListener(e -> doFilter());
        rightPanel.add(statusFilter);

        JButton overdueBtn = createStyledButton("批量标记逾期", new Color(0xE67E22));
        overdueBtn.addActionListener(e -> doBatchMarkOverdue());

        JButton addBtn = createStyledButton("新增费用", AppConstants.PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton refreshBtn = createStyledButton("刷新", new Color(0x636E72));
        refreshBtn.addActionListener(e -> refreshData());

        rightPanel.add(overdueBtn);
        rightPanel.add(addBtn);
        rightPanel.add(refreshBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== 表格区域 =====
        String[] columnNames = {"学生学号", "学生姓名", "房间号", "金额", "费用类型", "状态", "截止日期", "学期", "创建时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        styleTable(table);

        // 列宽
        int[] colWidths = {90, 80, 70, 80, 80, 70, 90, 100, 140, 220};
        for (int i = 0; i < colWidths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // 状态列渲染器
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new DateCellRenderer());

        // 费用类型列渲染器
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    applyRowBackground(label, row);
                }
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return label;
            }
        });

        // 操作列
        TableColumn actionCol = table.getColumnModel().getColumn(9);
        actionCol.setMinWidth(220);
        actionCol.setCellRenderer(new ActionButtonRenderer());
        actionCol.setCellEditor(new ActionButtonEditor());

        RoundedPanel tablePanel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        TableTooltipUtil.install(table);

        JScrollPane scrollPane = new JScrollPane(table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    /**
     * 按状态筛选（表格查询 loading 最少 300ms）
     */
    private void doFilter() {
        int idx = statusFilter.getSelectedIndex();
        String filterStatus = (idx >= 0 && idx < FILTER_VALUES.length) ? FILTER_VALUES[idx] : null;

        TableLoadingUtil.executeWithLoading(this,
                () -> filterStatus == null ? feeService.findAll() : feeService.findByStatus(filterStatus),
                result -> {
                    currentFees = result;
                    loadTableData(currentFees);
                },
                e -> Toast.show(FeeManagePanel.this, "加载数据失败", "error")
        );
    }

    private void loadTableData(List<Fee> fees) {
        tableModel.setRowCount(0);
        for (Fee f : fees) {
            String feeTypeText;
            switch (f.getFeeType() != null ? f.getFeeType() : "") {
                case AppConstants.FEE_TYPE_ACCOMMODATION:
                    feeTypeText = "住宿费";
                    break;
                case AppConstants.FEE_TYPE_UTILITY:
                    feeTypeText = "水电费";
                    break;
                case AppConstants.FEE_TYPE_OTHER:
                    feeTypeText = "其他";
                    break;
                default:
                    feeTypeText = f.getFeeType();
            }
            String statusText;
            switch (f.getStatus() != null ? f.getStatus() : "") {
                case AppConstants.FEE_UNPAID:
                    statusText = "未缴费";
                    break;
                case AppConstants.FEE_PAID:
                    statusText = "已缴费";
                    break;
                case AppConstants.FEE_OVERDUE:
                    statusText = "已逾期";
                    break;
                default:
                    statusText = f.getStatus();
            }
            String dueDateText = f.getDueDate() != null ? DateUtil.formatDate(f.getDueDate().toLocalDate()) : "-";
            tableModel.addRow(new Object[]{
                    f.getStudentNo() != null ? f.getStudentNo() : "-",
                    f.getStudentName() != null ? f.getStudentName() : "-",
                    f.getRoomNumber() != null ? f.getRoomNumber() : "-",
                    f.getAmount() != null ? f.getAmount().toString() : "-",
                    feeTypeText,
                    statusText,
                    dueDateText,
                    f.getSemester() != null ? f.getSemester() : "-",
                    f.getCreatedAt() != null ? DateUtil.formatDateTime(f.getCreatedAt()) : "-",
                    f.getStatus()
            });
        }
    }

    private void showAddDialog() {
        showFeeDialog(null);
    }

    private void showEditDialog(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentFees.size()) return;
        Fee fee = currentFees.get(rowIndex);
        showFeeDialog(fee);
    }

    /**
     * 费用表单对话框
     */
    private void showFeeDialog(Fee fee) {
        boolean isEdit = fee != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null,
                isEdit ? "编辑费用" : "新增费用", true);
        dialog.setSize(580, 620);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // 学生选择
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(createFormLabel("学生 *："), gbc);
        JComboBox<StudentItem> studentBox = new JComboBox<>();
        studentBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        studentBox.setPreferredSize(new Dimension(240, 32));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(studentBox, gbc);

        // 异步加载学生列表
        new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() {
                return studentService.findAll();
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    for (Student s : students) {
                        String display = s.getStudentNo() + " - " + s.getName();
                        studentBox.addItem(new StudentItem(s.getId(), s.getRoomId(), display));
                    }
                    if (isEdit && fee.getStudentId() != null) {
                        for (int i = 0; i < studentBox.getItemCount(); i++) {
                            StudentItem item = studentBox.getItemAt(i);
                            if (item.id != null && item.id.equals(fee.getStudentId())) {
                                studentBox.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();

        // 金额
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(createFormLabel("金额 *："), gbc);
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        amountField.setPreferredSize(new Dimension(240, 32));
        amountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(amountField, gbc);

        // 费用类型
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(createFormLabel("费用类型 *："), gbc);
        String[] feeTypes = {AppConstants.FEE_TYPE_ACCOMMODATION, AppConstants.FEE_TYPE_UTILITY, AppConstants.FEE_TYPE_OTHER};
        JComboBox<String> feeTypeBox = new JComboBox<>(feeTypes);
        feeTypeBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        feeTypeBox.setPreferredSize(new Dimension(240, 32));
        feeTypeBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String s = value != null ? value.toString() : "";
                switch (s) {
                    case "ACCOMMODATION": setText("住宿费"); break;
                    case "UTILITY": setText("水电费"); break;
                    case "OTHER": setText("其他"); break;
                }
                return this;
            }
        });
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(feeTypeBox, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(createFormLabel("状态："), gbc);
        String[] statuses = {AppConstants.FEE_UNPAID, AppConstants.FEE_PAID, AppConstants.FEE_OVERDUE};
        JComboBox<String> statusBox = new JComboBox<>(statuses);
        statusBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        statusBox.setPreferredSize(new Dimension(240, 32));
        statusBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String s = value != null ? value.toString() : "";
                switch (s) {
                    case "UNPAID": setText("未缴费"); break;
                    case "PAID": setText("已缴费"); break;
                    case "OVERDUE": setText("已逾期"); break;
                }
                return this;
            }
        });
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(statusBox, gbc);

        // 缴费截止日期
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(createFormLabel("截止日期："), gbc);
        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dueDateSpinner = new JSpinner(dateModel);
        dueDateSpinner.setEditor(new JSpinner.DateEditor(dueDateSpinner, "yyyy-MM-dd"));
        dueDateSpinner.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        dueDateSpinner.setPreferredSize(new Dimension(240, 32));
        JComponent dateEditor = dueDateSpinner.getEditor();
        if (dateEditor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) dateEditor).getTextField().setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        }
        LocalDate defaultDueDate = LocalDate.now().plusMonths(1);
        Date defaultDate = Date.from(defaultDueDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        dueDateSpinner.setValue(defaultDate);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(dueDateSpinner, gbc);

        // 学期
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formPanel.add(createFormLabel("学期："), gbc);
        JTextField semesterField = new JTextField();
        semesterField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        semesterField.setPreferredSize(new Dimension(240, 32));
        semesterField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        semesterField.putClientProperty("JTextField.placeholderText", "例如: 2025-2026-1");
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(semesterField, gbc);

        // 说明
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFormLabel("说明："), gbc);
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(240, 70));
        descScroll.setBorder(null);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(descScroll, gbc);

        // 填充编辑数据
        if (isEdit) {
            amountField.setText(fee.getAmount() != null ? fee.getAmount().toString() : "");
            feeTypeBox.setSelectedItem(fee.getFeeType());
            statusBox.setSelectedItem(fee.getStatus());
            semesterField.setText(fee.getSemester() != null ? fee.getSemester() : "");
            descArea.setText(fee.getDescription() != null ? fee.getDescription() : "");
            if (fee.getDueDate() != null) {
                Date dueDate = Date.from(fee.getDueDate().atZone(ZoneId.systemDefault()).toInstant());
                dueDateSpinner.setValue(dueDate);
            }
        }

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttonPanel.setOpaque(false);

        JButton cancelBtn = createStyledButton("取消", new Color(0x636E72));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = createStyledButton("保存", AppConstants.PRIMARY);
        saveBtn.addActionListener(e -> {
            StudentItem selectedStudent = (StudentItem) studentBox.getSelectedItem();
            if (selectedStudent == null) {
                Toast.show(dialog, "请选择学生", "warning");
                return;
            }

            String amountText = amountField.getText().trim();
            if (amountText.isEmpty()) {
                Toast.show(dialog, "金额不能为空", "warning");
                return;
            }

            BigDecimal amount;
            try {
                amount = new BigDecimal(amountText);
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    Toast.show(dialog, "金额必须大于0", "warning");
                    return;
                }
            } catch (NumberFormatException ex) {
                Toast.show(dialog, "请输入有效的金额数字", "warning");
                return;
            }

            Date selectedDate = (Date) dueDateSpinner.getValue();
            LocalDateTime dueDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

            Fee f = isEdit ? fee : new Fee();
            f.setStudentId(selectedStudent.id);
            f.setRoomId(selectedStudent.roomId);
            f.setAmount(amount);
            f.setFeeType((String) feeTypeBox.getSelectedItem());
            f.setStatus((String) statusBox.getSelectedItem());
            f.setSemester(semesterField.getText().trim());
            f.setDescription(descArea.getText().trim());
            f.setDueDate(dueDate);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (isEdit) {
                        feeService.update(f);
                    } else {
                        feeService.save(f);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        Toast.show(FeeManagePanel.this, isEdit ? "修改成功" : "新增成功", "success");
                        dialog.dispose();
                        refreshData();
                        notifyDashboardRefresh();
                    } catch (Exception ex) {
                        String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                        Toast.show(dialog, "保存失败: " + msg, "error");
                    }
                }
            }.execute();
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * 删除费用
     */
    private void doDelete(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentFees.size()) return;
        Fee fee = currentFees.get(rowIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除此费用记录吗？\n此操作不可恢复。",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                feeService.delete(fee.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Toast.show(FeeManagePanel.this, "删除成功", "success");
                    refreshData();
                    notifyDashboardRefresh();
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(FeeManagePanel.this, "删除失败: " + msg, "error");
                }
            }
        }.execute();
    }

    /**
     * 标记已缴费
     */
    private void doMarkPaid(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentFees.size()) return;
        Fee fee = currentFees.get(rowIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要将此费用标记为已缴费吗？",
                "确认操作", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                feeService.markAsPaid(fee.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Toast.show(FeeManagePanel.this, "标记已缴费成功", "success");
                    refreshData();
                    notifyDashboardRefresh();
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(FeeManagePanel.this, "操作失败: " + msg, "error");
                }
            }
        }.execute();
    }

    /**
     * 批量标记逾期
     */
    private void doBatchMarkOverdue() {
        new SwingWorker<List<Fee>, Void>() {
            @Override
            protected List<Fee> doInBackground() throws Exception {
                return feeService.findEligibleForOverdue();
            }

            @Override
            protected void done() {
                try {
                    List<Fee> eligible = get();
                    if (eligible.isEmpty()) {
                        Toast.show(FeeManagePanel.this, "当前没有超过截止日期的未缴账单", "info");
                        return;
                    }

                    StringBuilder msg = new StringBuilder();
                    msg.append("发现 ").append(eligible.size()).append(" 条超过缴费截止日期的未缴账单：\n\n");
                    int showCount = Math.min(eligible.size(), 5);
                    for (int i = 0; i < showCount; i++) {
                        Fee f = eligible.get(i);
                        msg.append("- ").append(f.getStudentName())
                           .append("(").append(f.getStudentNo()).append("): ¥")
                           .append(f.getAmount()).append(" ")
                           .append(f.getDueDate() != null ? f.getDueDate().toLocalDate() : "")
                           .append("\n");
                    }
                    if (eligible.size() > 5) {
                        msg.append("... 等").append(eligible.size()).append("条\n");
                    }
                    msg.append("\n确定将这些账单批量标记为逾期吗？");

                    int confirm = JOptionPane.showConfirmDialog(FeeManagePanel.this,
                            msg.toString(),
                            "确认批量标记逾期",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);

                    if (confirm != JOptionPane.YES_OPTION) return;

                    new SwingWorker<Integer, Void>() {
                        @Override
                        protected Integer doInBackground() throws Exception {
                            return feeService.batchMarkOverdue();
                        }

                        @Override
                        protected void done() {
                            try {
                                int count = get();
                                Toast.show(FeeManagePanel.this, "成功标记 " + count + " 条账单为逾期", "success");
                                refreshData();
                                notifyDashboardRefresh();
                            } catch (Exception e) {
                                String errMsg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                                Toast.show(FeeManagePanel.this, "操作失败: " + errMsg, "error");
                            }
                        }
                    }.execute();
                } catch (Exception e) {
                    String errMsg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(FeeManagePanel.this, "查询失败: " + errMsg, "error");
                }
            }
        }.execute();
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        statusFilter.setSelectedIndex(0);
        TableLoadingUtil.executeWithLoading(this,
                () -> feeService.findAll(),
                result -> {
                    currentFees = result;
                    loadTableData(currentFees);
                },
                e -> Toast.show(FeeManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    // ==================== 工具方法 ====================

    private void notifyDashboardRefresh() {
        MainFrame frame = MainFrame.getInstance(this);
        if (frame != null) {
            frame.refreshDashboard();
        }
    }

    private void applyRowBackground(JLabel label, int row) {
        if (row < currentFees.size()) {
            Fee fee = currentFees.get(row);
            if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                label.setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                label.setForeground(new Color(0xC0392B));
                return;
            }
        }
        label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
        label.setForeground(AppConstants.TEXT_PRIMARY);
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        label.setForeground(AppConstants.TEXT_PRIMARY);
        return label;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 24, 36));
        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(AppConstants.DANGER.getRed(),
                AppConstants.DANGER.getGreen(), AppConstants.DANGER.getBlue(), 40));
        table.setSelectionForeground(AppConstants.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    applyRowBackground((JLabel) c, row);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setReorderingAllowed(false);
    }

    private void styleSmallButton(JButton button, Color bgColor) {
        button.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(70, 28));
    }

    // ==================== 状态列渲染器 ====================

    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));

            if (!isSelected) {
                applyRowBackground(label, row);
                String status = value != null ? value.toString() : "";
                switch (status) {
                    case "未缴费":
                        label.setForeground(AppConstants.DANGER);
                        break;
                    case "已缴费":
                        label.setForeground(AppConstants.SUCCESS);
                        break;
                    case "已逾期":
                        label.setForeground(new Color(0xC0392B));
                        label.setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                        break;
                    default:
                        label.setForeground(AppConstants.TEXT_PRIMARY);
                }
            }
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return label;
        }
    }

    // ==================== 日期列渲染器 ====================

    private class DateCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected) {
                applyRowBackground(label, row);
                if (row < currentFees.size()) {
                    Fee fee = currentFees.get(row);
                    if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                        label.setForeground(new Color(0xC0392B));
                        label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));
                    }
                }
            }
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return label;
        }
    }

    // ==================== 操作列渲染器 ====================

    private class ActionButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton editBtn = new JButton("编辑");
        private final JButton deleteBtn = new JButton("删除");
        private final JButton paidBtn = new JButton("标记已缴");
        private final JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));

        public ActionButtonRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            styleSmallButton(editBtn, AppConstants.PRIMARY);
            styleSmallButton(deleteBtn, AppConstants.DANGER);
            styleSmallButton(paidBtn, AppConstants.SUCCESS);
            paidBtn.setPreferredSize(new Dimension(80, 28));
            inner.setOpaque(false);
            inner.add(editBtn);
            inner.add(deleteBtn);
            inner.add(paidBtn);
            add(inner);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else if (row < currentFees.size()) {
                Fee fee = currentFees.get(row);
                if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                    setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
                }
            }

            if (row < currentFees.size()) {
                Fee fee = currentFees.get(row);
                boolean showPaid = AppConstants.FEE_UNPAID.equals(fee.getStatus()) || AppConstants.FEE_OVERDUE.equals(fee.getStatus());
                paidBtn.setVisible(showPaid);
            }
            return this;
        }
    }

    private class ActionButtonEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JButton editBtn = new JButton("编辑");
        private final JButton deleteBtn = new JButton("删除");
        private final JButton paidBtn = new JButton("标记已缴");
        private int currentRow;

        public ActionButtonEditor() {
            panel.setOpaque(true);
            styleSmallButton(editBtn, AppConstants.PRIMARY);
            styleSmallButton(deleteBtn, AppConstants.DANGER);
            styleSmallButton(paidBtn, AppConstants.SUCCESS);
            paidBtn.setPreferredSize(new Dimension(80, 28));
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            inner.setOpaque(false);
            inner.add(editBtn);
            inner.add(deleteBtn);
            inner.add(paidBtn);
            panel.add(inner);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> showEditDialog(currentRow));
            });

            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> doDelete(currentRow));
            });

            paidBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> doMarkPaid(currentRow));
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            if (row < currentFees.size()) {
                Fee fee = currentFees.get(row);
                if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                    panel.setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                } else {
                    panel.setBackground(Color.WHITE);
                }
                boolean showPaid = AppConstants.FEE_UNPAID.equals(fee.getStatus()) || AppConstants.FEE_OVERDUE.equals(fee.getStatus());
                paidBtn.setVisible(showPaid);
            } else {
                panel.setBackground(Color.WHITE);
            }
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "操作";
        }
    }

    // ==================== 学生选项辅助类 ====================

    private static class StudentItem {
        final Long id;
        final Long roomId;
        final String display;

        StudentItem(Long id, Long roomId, String display) {
            this.id = id;
            this.roomId = roomId;
            this.display = display;
        }

        @Override
        public String toString() {
            return display;
        }
    }
}
