package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Fee;
import com.dormitory.entity.Student;
import com.dormitory.service.FeeService;
import com.dormitory.service.StudentService;
import com.dormitory.ui.component.RoundedPanel;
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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 费用查询面板
 * 展示当前学生的所有费用记录及待缴总额
 */
public class MyFeePanel extends JPanel {

    private final StudentService studentService = new StudentService();
    private final FeeService feeService = new FeeService();

    private JLabel totalUnpaidLabel;
    private JTable feeTable;
    private DefaultTableModel tableModel;
    private JPanel contentPanel;
    private List<Fee> currentFees = new ArrayList<>();

    private static final Color OVERDUE_BG_COLOR = new Color(0xFDECEA);
    private static final Color OVERDUE_ALT_BG_COLOR = new Color(0xFBE5E2);

    public MyFeePanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel titleLabel = new JLabel("费用查询");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        totalPanel.setOpaque(false);
        JLabel totalHintLabel = new JLabel("待缴总额（含逾期）：");
        totalHintLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SUBTITLE));
        totalHintLabel.setForeground(AppConstants.TEXT_SECONDARY);
        totalPanel.add(totalHintLabel);

        totalUnpaidLabel = new JLabel("¥0.00");
        totalUnpaidLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        totalUnpaidLabel.setForeground(AppConstants.DANGER);
        totalPanel.add(totalUnpaidLabel);

        headerPanel.add(totalPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        add(contentPanel, BorderLayout.CENTER);

        String[] columnNames = {"金额", "费用类型", "状态", "截止日期", "学期", "说明", "创建时间", "缴费时间"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        feeTable = new JTable(tableModel);
        feeTable.setRowHeight(40);
        feeTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        feeTable.setSelectionBackground(new Color(AppConstants.PRIMARY.getRed(), AppConstants.PRIMARY.getGreen(), AppConstants.PRIMARY.getBlue(), 40));
        feeTable.setSelectionForeground(AppConstants.TEXT_PRIMARY);
        feeTable.setGridColor(AppConstants.BORDER);
        feeTable.setShowGrid(true);
        feeTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = feeTable.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 44));
        header.setReorderingAllowed(false);

        feeTable.getColumnModel().getColumn(2).setCellRenderer(new StatusCellRenderer());

        TableColumnModel columnModel = feeTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(90);
        columnModel.getColumn(1).setPreferredWidth(80);
        columnModel.getColumn(2).setPreferredWidth(80);
        columnModel.getColumn(3).setPreferredWidth(90);
        columnModel.getColumn(4).setPreferredWidth(100);
        columnModel.getColumn(5).setPreferredWidth(140);
        columnModel.getColumn(6).setPreferredWidth(140);
        columnModel.getColumn(7).setPreferredWidth(140);

        feeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected && row < currentFees.size()) {
                    Fee fee = currentFees.get(row);
                    if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                        label.setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                        label.setForeground(new Color(0xC0392B));
                    } else {
                        label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
                        label.setForeground(AppConstants.TEXT_PRIMARY);
                    }
                }
                return label;
            }
        });

        RoundedPanel tableCard = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        TableTooltipUtil.install(feeTable);

        JScrollPane scrollPane = new JScrollPane(feeTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> {
                    Long userId = SessionManager.getInstance().getCurrentUserId();
                    if (userId == null) {
                        return new ArrayList<Fee>();
                    }
                    Student student = studentService.findByUserId(userId);
                    if (student == null) {
                        return new ArrayList<Fee>();
                    }
                    return feeService.findByStudentId(student.getId());
                },
                fees -> {
                    currentFees = fees != null ? fees : new ArrayList<>();
                    tableModel.setRowCount(0);

                    BigDecimal totalUnpaid = BigDecimal.ZERO;

                    if (currentFees.isEmpty()) {
                        totalUnpaidLabel.setText("¥0.00");
                    } else {
                        for (Fee fee : currentFees) {
                            if (AppConstants.FEE_UNPAID.equals(fee.getStatus()) || AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                                totalUnpaid = totalUnpaid.add(fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO);
                            }

                            String dueDateText = fee.getDueDate() != null ? DateUtil.formatDate(fee.getDueDate().toLocalDate()) : "-";

                            tableModel.addRow(new Object[]{
                                    fee.getAmount() != null ? "¥" + fee.getAmount().toString() : "-",
                                    convertFeeType(fee.getFeeType()),
                                    convertFeeStatus(fee.getStatus()),
                                    dueDateText,
                                    fee.getSemester() != null ? fee.getSemester() : "-",
                                    fee.getDescription() != null ? fee.getDescription() : "-",
                                    DateUtil.formatDateTime(fee.getCreatedAt()),
                                    DateUtil.formatDateTime(fee.getPaidAt())
                            });
                        }
                        totalUnpaidLabel.setText("¥" + totalUnpaid.toString());
                    }
                },
                e -> e.printStackTrace()
        );
    }

    private String convertFeeType(String feeType) {
        if (feeType == null) return "-";
        switch (feeType) {
            case AppConstants.FEE_TYPE_ACCOMMODATION:
                return "住宿费";
            case AppConstants.FEE_TYPE_UTILITY:
                return "水电费";
            case AppConstants.FEE_TYPE_OTHER:
                return "其他";
            default:
                return feeType;
        }
    }

    private String convertFeeStatus(String status) {
        if (status == null) return "-";
        switch (status) {
            case AppConstants.FEE_UNPAID:
                return "未缴费";
            case AppConstants.FEE_PAID:
                return "已缴费";
            case AppConstants.FEE_OVERDUE:
                return "已逾期";
            default:
                return status;
        }
    }

    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SMALL));

            String text = value != null ? value.toString() : "";
            if (!isSelected && row < currentFees.size()) {
                Fee fee = currentFees.get(row);
                if (AppConstants.FEE_OVERDUE.equals(fee.getStatus())) {
                    label.setBackground(row % 2 == 0 ? OVERDUE_BG_COLOR : OVERDUE_ALT_BG_COLOR);
                    label.setForeground(new Color(0xC0392B));
                } else {
                    label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
                    switch (text) {
                        case "未缴费":
                            label.setForeground(AppConstants.DANGER);
                            break;
                        case "已缴费":
                            label.setForeground(AppConstants.SUCCESS);
                            break;
                        default:
                            label.setForeground(AppConstants.TEXT_PRIMARY);
                            break;
                    }
                }
            }
            return label;
        }
    }
}
