package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.HygieneInspection;
import com.dormitory.entity.Room;
import com.dormitory.service.HygieneService;
import com.dormitory.service.RoomService;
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
 * 卫生检查面板
 */
public class HygienePanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final HygieneService hygieneService = new HygieneService();
    private final RoomService roomService = new RoomService();

    private JTable table;
    private DefaultTableModel tableModel;
    private List<HygieneInspection> dataList = new ArrayList<>();
    private List<Room> allRooms = new ArrayList<>();

    public HygienePanel() {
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

        JLabel titleLabel = new JLabel("卫生检查");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);

        JButton addBtn = new JButton("新增检查");
        addBtn.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        addBtn.setBackground(AppConstants.PRIMARY);
        addBtn.setForeground(Color.WHITE);
        addBtn.setPreferredSize(new Dimension(110, 34));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> showAddEditDialog(null));

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(addBtn, BorderLayout.EAST);

        // ==================== 表格区域 ====================
        String[] columns = {"楼栋", "房间号", "检查日期", "总分", "整洁度", "物品摆放", "通风情况", "安全卫生", "检查人", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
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

        // 总分渲染器
        table.getColumnModel().getColumn(3).setCellRenderer(new ScoreCellRenderer());
        // 分项分数居中
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 4; i <= 7; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // 操作列
        table.getColumnModel().getColumn(9).setCellRenderer(new HygieneActionRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new HygieneActionEditor());

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);
        table.getColumnModel().getColumn(9).setPreferredWidth(160);
        table.getColumnModel().getColumn(9).setMinWidth(160);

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
                () -> hygieneService.findAll(),
                result -> {
                    dataList = result;
                    loadTableData();
                },
                e -> Toast.show(HygienePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        for (HygieneInspection h : dataList) {
            tableModel.addRow(new Object[]{
                    h.getBuildingName() != null ? h.getBuildingName() : "-",
                    h.getRoomNumber() != null ? h.getRoomNumber() : "-",
                    h.getCheckDate() != null ? h.getCheckDate().format(DATE_FMT) : "-",
                    h.getScore() != null ? h.getScore() : 0,
                    h.getCleanliness() != null ? h.getCleanliness() : 0,
                    h.getTidiness() != null ? h.getTidiness() : 0,
                    h.getVentilation() != null ? h.getVentilation() : 0,
                    h.getSafety() != null ? h.getSafety() : 0,
                    h.getInspectorName() != null ? h.getInspectorName() : "-",
                    "操作"
            });
        }
    }

    // ==================== 新增/编辑对话框 ====================
    private void showAddEditDialog(HygieneInspection existing) {
        boolean isEdit = existing != null;
        String dialogTitle = isEdit ? "编辑卫生检查" : "新增卫生检查";

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(580, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int rowIdx = 0;

        // 房间选择
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("房间："), gbc);

        allRooms = roomService.findAll();
        JComboBox<String> roomCombo = new JComboBox<>();
        int selectedRoomIdx = -1;
        for (int i = 0; i < allRooms.size(); i++) {
            Room r = allRooms.get(i);
            String display = (r.getBuildingName() != null ? r.getBuildingName() : "未知") + "-" + r.getRoomNumber();
            roomCombo.addItem(display);
            if (isEdit && r.getId().equals(existing.getRoomId())) {
                selectedRoomIdx = i;
            }
        }
        roomCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        roomCombo.setPreferredSize(new Dimension(220, 30));
        if (selectedRoomIdx >= 0) {
            roomCombo.setSelectedIndex(selectedRoomIdx);
        }
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(roomCombo, gbc);
        rowIdx++;

        // 日期
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("检查日期："), gbc);

        JTextField dateField = new JTextField(isEdit && existing.getCheckDate() != null
                ? existing.getCheckDate().format(DATE_FMT) : LocalDate.now().format(DATE_FMT));
        dateField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        dateField.setPreferredSize(new Dimension(220, 30));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(dateField, gbc);
        rowIdx++;

        // 总分显示
        JLabel totalLabel = new JLabel("总分：0");
        totalLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SUBTITLE));
        totalLabel.setForeground(AppConstants.PRIMARY);

        // 四项分数 Spinner
        JSpinner cleanlinessSpinner = createScoreSpinner(isEdit && existing.getCleanliness() != null ? existing.getCleanliness() : 0);
        JSpinner tidySpinner = createScoreSpinner(isEdit && existing.getTidiness() != null ? existing.getTidiness() : 0);
        JSpinner ventilationSpinner = createScoreSpinner(isEdit && existing.getVentilation() != null ? existing.getVentilation() : 0);
        JSpinner safetySpinner = createScoreSpinner(isEdit && existing.getSafety() != null ? existing.getSafety() : 0);

        // 更新总分
        Runnable updateTotal = () -> {
            int total = (int) cleanlinessSpinner.getValue() + (int) tidySpinner.getValue()
                    + (int) ventilationSpinner.getValue() + (int) safetySpinner.getValue();
            totalLabel.setText("总分：" + total);
            if (total >= 80) {
                totalLabel.setForeground(AppConstants.SUCCESS);
            } else if (total >= 60) {
                totalLabel.setForeground(new Color(0xE67E22));
            } else {
                totalLabel.setForeground(AppConstants.DANGER);
            }
        };

        cleanlinessSpinner.addChangeListener(e -> updateTotal.run());
        tidySpinner.addChangeListener(e -> updateTotal.run());
        ventilationSpinner.addChangeListener(e -> updateTotal.run());
        safetySpinner.addChangeListener(e -> updateTotal.run());

        // 整洁度
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("整洁度(0-25)："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(cleanlinessSpinner, gbc);
        rowIdx++;

        // 物品摆放
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("物品摆放(0-25)："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(tidySpinner, gbc);
        rowIdx++;

        // 通风情况
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("通风情况(0-25)："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(ventilationSpinner, gbc);
        rowIdx++;

        // 安全卫生
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("安全卫生(0-25)："), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(safetySpinner, gbc);
        rowIdx++;

        // 总分
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        formPanel.add(totalLabel, gbc);
        gbc.gridwidth = 1;
        rowIdx++;

        // 备注
        gbc.gridx = 0;
        gbc.gridy = rowIdx;
        gbc.weightx = 0;
        formPanel.add(createLabel("备注："), gbc);

        JTextArea remarkArea = new JTextArea(isEdit && existing.getRemark() != null ? existing.getRemark() : "");
        remarkArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        remarkArea.setLineWrap(true);
        remarkArea.setWrapStyleWord(true);
        remarkArea.setRows(3);
        JScrollPane remarkScroll = new JScrollPane(remarkArea);
        remarkScroll.setPreferredSize(new Dimension(220, 70));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(remarkScroll, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 初始化总分
        updateTotal.run();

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
            int roomIdx = roomCombo.getSelectedIndex();
            if (roomIdx < 0) {
                Toast.show(dialog, "请选择房间", "warning");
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

            Room selectedRoom = allRooms.get(roomIdx);
            int cleanliness = (int) cleanlinessSpinner.getValue();
            int tidiness = (int) tidySpinner.getValue();
            int ventilation = (int) ventilationSpinner.getValue();
            int safety = (int) safetySpinner.getValue();
            int totalScore = cleanliness + tidiness + ventilation + safety;

            HygieneInspection inspection;
            if (isEdit) {
                inspection = existing;
            } else {
                inspection = new HygieneInspection();
            }
            inspection.setRoomId(selectedRoom.getId());
            inspection.setCheckDate(checkDate);
            inspection.setInspectorId(SessionManager.getInstance().getCurrentUserId());
            inspection.setCleanliness(cleanliness);
            inspection.setTidiness(tidiness);
            inspection.setVentilation(ventilation);
            inspection.setSafety(safety);
            inspection.setScore(totalScore);
            inspection.setRemark(remarkArea.getText().trim());

            try {
                if (isEdit) {
                    hygieneService.update(inspection);
                    Toast.show(HygienePanel.this, "修改成功", "success");
                } else {
                    hygieneService.save(inspection);
                    Toast.show(HygienePanel.this, "新增成功", "success");
                }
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

        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JSpinner createScoreSpinner(int value) {
        SpinnerNumberModel model = new SpinnerNumberModel(value, 0, 25, 1);
        JSpinner spinner = new JSpinner(model);
        spinner.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        spinner.setPreferredSize(new Dimension(100, 30));
        return spinner;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        label.setForeground(AppConstants.TEXT_PRIMARY);
        return label;
    }

    private void doDelete(int row) {
        HygieneInspection h = dataList.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "确认删除该条卫生检查记录？",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                hygieneService.delete(h.getId());
                Toast.show(this, "删除成功", "success");
                refreshData();
            } catch (Exception e) {
                Toast.show(this, "删除失败: " + e.getMessage(), "error");
            }
        }
    }

    // ==================== 总分渲染器 ====================
    private class ScoreCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));

            int score = 0;
            if (value instanceof Integer) {
                score = (Integer) value;
            } else if (value != null) {
                try {
                    score = Integer.parseInt(value.toString());
                } catch (NumberFormatException ignored) {
                }
            }

            setText(String.valueOf(score));
            if (!isSelected) {
                if (score >= 80) {
                    setForeground(AppConstants.SUCCESS);
                } else if (score >= 60) {
                    setForeground(new Color(0xE67E22));
                } else {
                    setForeground(AppConstants.DANGER);
                }
            }
            return this;
        }
    }

    // ==================== 操作列渲染器 ====================
    private class HygieneActionRenderer extends JPanel implements TableCellRenderer {
        public HygieneActionRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            removeAll();
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            inner.add(createSmallButton("编辑", AppConstants.PRIMARY));
            inner.add(createSmallButton("删除", AppConstants.DANGER));
            add(inner);
            return this;
        }
    }

    private class HygieneActionEditor extends AbstractCellEditor implements TableCellEditor {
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

            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);

            JButton editBtn = createSmallButton("编辑", AppConstants.PRIMARY);
            editBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> {
                    HygieneInspection h = dataList.get(currentRow);
                    showAddEditDialog(h);
                });
            });

            JButton deleteBtn = createSmallButton("删除", AppConstants.DANGER);
            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> doDelete(currentRow));
            });

            inner.add(editBtn);
            inner.add(deleteBtn);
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
