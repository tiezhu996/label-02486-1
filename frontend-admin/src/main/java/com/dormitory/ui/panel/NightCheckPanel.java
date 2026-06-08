package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.*;
import com.dormitory.service.*;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 查寝管理面板
 */
public class NightCheckPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final NightCheckService nightCheckService = new NightCheckService();
    private final BuildingService buildingService = new BuildingService();
    private final RoomService roomService = new RoomService();
    private final StudentService studentService = new StudentService();

    private JTable table;
    private DefaultTableModel tableModel;
    private List<NightCheck> dataList = new ArrayList<>();

    public NightCheckPanel() {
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

        JLabel titleLabel = new JLabel("查寝管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);

        JButton addBtn = new JButton("新增查寝");
        addBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        addBtn.setBackground(AppConstants.PRIMARY);
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(110, 34));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> showAddDialog());

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(addBtn, BorderLayout.EAST);

        // ==================== 表格区域 ====================
        String[] columns = {"楼栋", "查寝日期", "检查人", "缺寝人数", "备注", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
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

        // 缺寝人数居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // 操作列
        table.getColumnModel().getColumn(5).setCellRenderer(new DetailActionRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new DetailActionEditor());

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setMinWidth(110);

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
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> nightCheckService.findAll(),
                result -> {
                    dataList = result;
                    loadTableData();
                },
                e -> Toast.show(NightCheckPanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (NightCheck nc : dataList) {
            int absentCount = 0;
            try {
                absentCount = nightCheckService.countAbsentByCheckId(nc.getId());
            } catch (Exception ignored) {
            }
            tableModel.addRow(new Object[]{
                    nc.getBuildingName() != null ? nc.getBuildingName() : "-",
                    nc.getCheckDate() != null ? nc.getCheckDate().format(DATE_FMT) : "-",
                    nc.getCheckerName() != null ? nc.getCheckerName() : "-",
                    absentCount,
                    nc.getRemark() != null ? nc.getRemark() : "-",
                    "查看详情"
            });
        }
    }

    // ==================== 新增查寝对话框 ====================
    private void showAddDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "新增查寝", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(720, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 楼栋选择
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel buildingLabel = new JLabel("楼栋：");
        buildingLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        formPanel.add(buildingLabel, gbc);

        List<Building> buildings = buildingService.findAll();
        JComboBox<String> buildingCombo = new JComboBox<>();
        for (Building b : buildings) {
            buildingCombo.addItem(b.getName());
        }
        buildingCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        buildingCombo.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(buildingCombo, gbc);

        // 日期
        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel dateLabel = new JLabel("日期：");
        dateLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        formPanel.add(dateLabel, gbc);

        JTextField dateField = new JTextField(LocalDate.now().format(DATE_FMT));
        dateField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        dateField.setPreferredSize(new Dimension(130, 30));
        gbc.gridx = 3;
        gbc.weightx = 0.5;
        formPanel.add(dateField, gbc);

        // 备注
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel remarkLabel = new JLabel("备注：");
        remarkLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        formPanel.add(remarkLabel, gbc);

        JTextField remarkField = new JTextField();
        remarkField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        remarkField.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        formPanel.add(remarkField, gbc);
        gbc.gridwidth = 1;

        // 学生表格
        String[] studentCols = {"房间号", "学生姓名", "状态", "备注"};
        DefaultTableModel studentModel = new DefaultTableModel(studentCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2 || column == 3;
            }
        };
        JTable studentTable = new JTable(studentModel);
        studentTable.setRowHeight(36);
        studentTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        studentTable.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        studentTable.getTableHeader().setBackground(AppConstants.BG_MAIN);

        // 状态下拉框
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"在寝", "缺寝", "晚归", "请假"});
        statusCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        studentTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(statusCombo));

        // 备注列使用文本框
        studentTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(new JTextField()));

        JScrollPane studentScroll = new JScrollPane(studentTable);
        studentScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER));

        // 存储学生数据用于保存
        List<Student> currentStudents = new ArrayList<>();

        // 楼栋选择变化时，加载该楼栋的学生
        buildingCombo.addActionListener(e -> {
            int idx = buildingCombo.getSelectedIndex();
            if (idx < 0 || idx >= buildings.size()) return;
            Building selectedBuilding = buildings.get(idx);
            studentModel.setRowCount(0);
            currentStudents.clear();

            List<Room> rooms = roomService.findByBuildingId(selectedBuilding.getId());
            for (Room room : rooms) {
                List<Student> studentsInRoom = studentService.findByRoomId(room.getId());
                for (Student s : studentsInRoom) {
                    currentStudents.add(s);
                    studentModel.addRow(new Object[]{
                            room.getRoomNumber(),
                            s.getName(),
                            "在寝",
                            ""
                    });
                }
            }
        });

        // 初始化加载第一栋楼的数据
        if (!buildings.isEmpty()) {
            buildingCombo.setSelectedIndex(0);
        }

        // 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton saveBtn = new JButton("保存");
        saveBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        saveBtn.setBackground(AppConstants.PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(90, 34));
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> {
            // 停止编辑
            if (studentTable.isEditing()) {
                studentTable.getCellEditor().stopCellEditing();
            }

            int buildingIdx = buildingCombo.getSelectedIndex();
            if (buildingIdx < 0) {
                Toast.show(dialog, "请选择楼栋", "warning");
                return;
            }

            String dateStr = dateField.getText().trim();
            LocalDate checkDate;
            try {
                checkDate = LocalDate.parse(dateStr, DATE_FMT);
            } catch (DateTimeParseException ex) {
                Toast.show(dialog, "日期格式不正确，请使用yyyy-MM-dd格式", "warning");
                return;
            }

            Building selectedBuilding = buildings.get(buildingIdx);

            NightCheck nightCheck = new NightCheck();
            nightCheck.setBuildingId(selectedBuilding.getId());
            nightCheck.setCheckDate(checkDate);
            nightCheck.setCheckerId(SessionManager.getInstance().getCurrentUserId());
            nightCheck.setRemark(remarkField.getText().trim());

            List<NightCheckDetail> details = new ArrayList<>();
            for (int i = 0; i < studentModel.getRowCount(); i++) {
                String statusText = studentModel.getValueAt(i, 2).toString();
                String detailRemark = studentModel.getValueAt(i, 3) != null ? studentModel.getValueAt(i, 3).toString() : "";
                Student student = currentStudents.get(i);

                NightCheckDetail detail = new NightCheckDetail();
                detail.setRoomId(student.getRoomId());
                detail.setStudentId(student.getId());
                detail.setStatus(mapCheckStatusToCode(statusText));
                detail.setRemark(detailRemark);
                details.add(detail);
            }

            try {
                nightCheckService.save(nightCheck, details);
                Toast.show(NightCheckPanel.this, "查寝记录保存成功", "success");
                dialog.dispose();
                refreshData();
            } catch (Exception ex) {
                Toast.show(dialog, "保存失败: " + ex.getMessage(), "error");
            }
        });

        JButton cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        cancelBtn.setPreferredSize(new Dimension(80, 34));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        JPanel topFormWrapper = new JPanel(new BorderLayout());
        topFormWrapper.setBackground(Color.WHITE);
        topFormWrapper.add(formPanel, BorderLayout.NORTH);
        topFormWrapper.add(studentScroll, BorderLayout.CENTER);

        dialog.add(topFormWrapper, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==================== 查看详情对话框 ====================
    private void showDetailDialog(int row) {
        NightCheck nc = dataList.get(row);
        List<NightCheckDetail> details = nightCheckService.findDetailsByCheckId(nc.getId());

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "查寝详情", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(660, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // 基本信息
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        infoPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        addInfoLabel(infoPanel, gbc, 0, 0, "楼栋：", nc.getBuildingName());
        addInfoLabel(infoPanel, gbc, 2, 0, "查寝日期：", nc.getCheckDate() != null ? nc.getCheckDate().format(DATE_FMT) : "-");
        addInfoLabel(infoPanel, gbc, 0, 1, "检查人：", nc.getCheckerName());
        addInfoLabel(infoPanel, gbc, 2, 1, "备注：", nc.getRemark() != null ? nc.getRemark() : "-");

        // 详情表格
        String[] cols = {"房间号", "学生姓名", "状态", "备注"};
        DefaultTableModel detailModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (NightCheckDetail d : details) {
            detailModel.addRow(new Object[]{
                    d.getRoomNumber() != null ? d.getRoomNumber() : "-",
                    d.getStudentName() != null ? d.getStudentName() : "-",
                    mapCheckStatusToText(d.getStatus()),
                    d.getRemark() != null ? d.getRemark() : "-"
            });
        }

        JTable detailTable = new JTable(detailModel);
        detailTable.setRowHeight(36);
        detailTable.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        detailTable.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        detailTable.getTableHeader().setBackground(AppConstants.BG_MAIN);

        // 状态列颜色
        detailTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                String text = value != null ? value.toString() : "";
                if (!isSelected) {
                    switch (text) {
                        case "缺寝":
                            setForeground(AppConstants.DANGER);
                            break;
                        case "晚归":
                            setForeground(new Color(0xE67E22));
                            break;
                        case "请假":
                            setForeground(AppConstants.PRIMARY);
                            break;
                        default:
                            setForeground(AppConstants.SUCCESS);
                    }
                }
                setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
                return this;
            }
        });

        JScrollPane detailScroll = new JScrollPane(detailTable);
        detailScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        closeBtn.setPreferredSize(new Dimension(80, 34));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> dialog.dispose());
        btnPanel.add(closeBtn);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(Color.WHITE);
        topWrapper.add(infoPanel, BorderLayout.NORTH);
        topWrapper.add(detailScroll, BorderLayout.CENTER);

        dialog.add(topWrapper, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addInfoLabel(JPanel panel, GridBagConstraints gbc, int col, int row, String label, String value) {
        gbc.gridx = col;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        lbl.setForeground(AppConstants.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = col + 1;
        JLabel val = new JLabel(value != null ? value : "-");
        val.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        val.setForeground(AppConstants.TEXT_PRIMARY);
        panel.add(val, gbc);
    }

    private String mapCheckStatusToCode(String text) {
        switch (text) {
            case "在寝": return AppConstants.CHECK_PRESENT;
            case "缺寝": return AppConstants.CHECK_ABSENT;
            case "晚归": return AppConstants.CHECK_LATE;
            case "请假": return AppConstants.CHECK_LEAVE;
            default: return AppConstants.CHECK_PRESENT;
        }
    }

    private String mapCheckStatusToText(String code) {
        if (code == null) return "-";
        switch (code) {
            case "PRESENT": return "在寝";
            case "ABSENT": return "缺寝";
            case "LATE": return "晚归";
            case "LEAVE": return "请假";
            default: return code;
        }
    }

    // ==================== 详情操作列渲染器 ====================
    private class DetailActionRenderer extends JPanel implements TableCellRenderer {
        private final JButton detailBtn = createSmallButton("查看详情", AppConstants.PRIMARY);

        public DetailActionRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            inner.add(detailBtn);
            add(inner);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    private class DetailActionEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new GridBagLayout());

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            panel.removeAll();
            panel.setBackground(Color.WHITE);
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            JButton btn = createSmallButton("查看详情", AppConstants.PRIMARY);
            btn.addActionListener(e -> {
                fireEditingStopped();
                showDetailDialog(row);
            });
            inner.add(btn);
            panel.add(inner);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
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
