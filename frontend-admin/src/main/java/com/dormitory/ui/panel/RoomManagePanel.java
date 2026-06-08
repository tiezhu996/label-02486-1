package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Building;
import com.dormitory.entity.Room;
import com.dormitory.service.BuildingService;
import com.dormitory.service.RoomService;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 宿舍管理面板
 * 支持房间信息的增删改查，按楼栋筛选
 */
public class RoomManagePanel extends JPanel {

    private final RoomService roomService = new RoomService();
    private final BuildingService buildingService = new BuildingService();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<BuildingFilterItem> buildingFilter;
    private List<Room> currentRooms = new ArrayList<>();
    private List<Building> allBuildings = new ArrayList<>();

    public RoomManagePanel() {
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

        JLabel titleLabel = new JLabel("宿舍管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        // 楼栋筛选
        JLabel filterLabel = new JLabel("楼栋筛选：");
        filterLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        filterLabel.setForeground(AppConstants.TEXT_SECONDARY);
        rightPanel.add(filterLabel);

        buildingFilter = new JComboBox<>();
        buildingFilter.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        buildingFilter.setPreferredSize(new Dimension(160, 36));
        buildingFilter.addItem(new BuildingFilterItem(null, "全部楼栋"));
        buildingFilter.addActionListener(e -> doFilter());
        rightPanel.add(buildingFilter);

        JButton addBtn = createStyledButton("新增宿舍", AppConstants.PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton refreshBtn = createStyledButton("刷新", new Color(0x636E72));
        refreshBtn.addActionListener(e -> refreshData());

        rightPanel.add(addBtn);
        rightPanel.add(refreshBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== 表格区域 =====
        String[] columnNames = {"楼栋", "楼层", "房间号", "容量", "已住人数", "状态", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        styleTable(table);

        // 列宽
        int[] colWidths = {100, 60, 100, 60, 80, 80, 160};
        for (int i = 0; i < colWidths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // 状态列渲染器
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        // 操作列
        TableColumn actionCol = table.getColumnModel().getColumn(6);
        actionCol.setMinWidth(160);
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
     * 按楼栋筛选（表格查询 loading 最少 300ms）
     */
    private void doFilter() {
        BuildingFilterItem selected = (BuildingFilterItem) buildingFilter.getSelectedItem();
        TableLoadingUtil.executeWithLoading(this,
                () -> {
                    if (selected == null || selected.id == null) {
                        return roomService.findAll();
                    }
                    return roomService.findByBuildingId(selected.id);
                },
                result -> {
                    currentRooms = result;
                    loadTableData(currentRooms);
                },
                e -> Toast.show(RoomManagePanel.this, "加载数据失败", "error")
        );
    }

    private void loadTableData(List<Room> rooms) {
        tableModel.setRowCount(0);
        for (Room r : rooms) {
            String statusText;
            switch (r.getStatus() != null ? r.getStatus() : "") {
                case AppConstants.ROOM_AVAILABLE:
                    statusText = "可用";
                    break;
                case AppConstants.ROOM_FULL:
                    statusText = "已满";
                    break;
                case AppConstants.ROOM_MAINTENANCE:
                    statusText = "维修中";
                    break;
                default:
                    statusText = r.getStatus();
            }
            tableModel.addRow(new Object[]{
                    r.getBuildingName() != null ? r.getBuildingName() : "-",
                    r.getFloor(),
                    r.getRoomNumber(),
                    r.getCapacity(),
                    r.getCurrentCount() != null ? r.getCurrentCount() : 0,
                    statusText,
                    "操作"
            });
        }
    }

    private void showAddDialog() {
        showRoomDialog(null);
    }

    private void showEditDialog(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentRooms.size()) return;
        Room room = currentRooms.get(rowIndex);
        showRoomDialog(room);
    }

    /**
     * 房间表单对话框
     */
    private void showRoomDialog(Room room) {
        boolean isEdit = room != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null,
                isEdit ? "编辑宿舍" : "新增宿舍", true);
        dialog.setSize(520, 500);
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

        // 所属楼栋
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(createFormLabel("所属楼栋 *："), gbc);
        JComboBox<BuildingFilterItem> buildingBox = new JComboBox<>();
        buildingBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        buildingBox.setPreferredSize(new Dimension(220, 32));
        for (Building b : allBuildings) {
            buildingBox.addItem(new BuildingFilterItem(b.getId(), b.getName()));
        }
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(buildingBox, gbc);

        // 楼层
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(createFormLabel("楼层："), gbc);
        SpinnerNumberModel floorModel = new SpinnerNumberModel(1, 1, 30, 1);
        JSpinner floorSpinner = new JSpinner(floorModel);
        floorSpinner.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        floorSpinner.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(floorSpinner, gbc);

        // 房间号
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(createFormLabel("房间号 *："), gbc);
        JTextField roomNumberField = new JTextField();
        roomNumberField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        roomNumberField.setPreferredSize(new Dimension(220, 32));
        roomNumberField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(roomNumberField, gbc);

        // 容量
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(createFormLabel("容量："), gbc);
        SpinnerNumberModel capacityModel = new SpinnerNumberModel(4, 1, 8, 1);
        JSpinner capacitySpinner = new JSpinner(capacityModel);
        capacitySpinner.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        capacitySpinner.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(capacitySpinner, gbc);

        // 状态
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(createFormLabel("状态："), gbc);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{
                AppConstants.ROOM_AVAILABLE,
                AppConstants.ROOM_FULL,
                AppConstants.ROOM_MAINTENANCE
        });
        statusBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        statusBox.setPreferredSize(new Dimension(220, 32));
        statusBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String s = value != null ? value.toString() : "";
                switch (s) {
                    case "AVAILABLE": setText("可用"); break;
                    case "FULL": setText("已满"); break;
                    case "MAINTENANCE": setText("维修中"); break;
                }
                return this;
            }
        });
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(statusBox, gbc);

        // 填充编辑数据
        if (isEdit) {
            // 选中对应楼栋
            for (int i = 0; i < buildingBox.getItemCount(); i++) {
                BuildingFilterItem item = buildingBox.getItemAt(i);
                if (item.id != null && item.id.equals(room.getBuildingId())) {
                    buildingBox.setSelectedIndex(i);
                    break;
                }
            }
            floorSpinner.setValue(room.getFloor() != null ? room.getFloor() : 1);
            roomNumberField.setText(room.getRoomNumber());
            capacitySpinner.setValue(room.getCapacity() != null ? room.getCapacity() : 4);
            statusBox.setSelectedItem(room.getStatus());
        }

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttonPanel.setOpaque(false);

        JButton cancelBtn = createStyledButton("取消", new Color(0x636E72));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = createStyledButton("保存", AppConstants.PRIMARY);
        saveBtn.addActionListener(e -> {
            BuildingFilterItem selectedBuilding = (BuildingFilterItem) buildingBox.getSelectedItem();
            if (selectedBuilding == null || selectedBuilding.id == null) {
                Toast.show(dialog, "请选择所属楼栋", "warning");
                return;
            }
            String roomNumber = roomNumberField.getText().trim();
            if (roomNumber.isEmpty()) {
                Toast.show(dialog, "房间号不能为空", "warning");
                return;
            }

            Room r = isEdit ? room : new Room();
            r.setBuildingId(selectedBuilding.id);
            r.setFloor((Integer) floorSpinner.getValue());
            r.setRoomNumber(roomNumber);
            r.setCapacity((Integer) capacitySpinner.getValue());
            r.setStatus((String) statusBox.getSelectedItem());

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (isEdit) {
                        roomService.update(r);
                    } else {
                        r.setCurrentCount(0);
                        roomService.save(r);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        Toast.show(RoomManagePanel.this, isEdit ? "修改成功" : "新增成功", "success");
                        dialog.dispose();
                        refreshData();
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
     * 删除房间
     */
    private void doDelete(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentRooms.size()) return;
        Room room = currentRooms.get(rowIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除房间 \"" + room.getRoomNumber() + "\" 吗？\n此操作不可恢复。",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                roomService.delete(room.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Toast.show(RoomManagePanel.this, "删除成功", "success");
                    refreshData();
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(RoomManagePanel.this, "删除失败: " + msg, "error");
                }
            }
        }.execute();
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    @SuppressWarnings("unchecked")
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> new Object[]{buildingService.findAll(), roomService.findAll()},
                result -> {
                    allBuildings = (List<Building>) result[0];
                    currentRooms = (List<Room>) result[1];

                    // 刷新楼栋筛选
                    buildingFilter.removeAllItems();
                    buildingFilter.addItem(new BuildingFilterItem(null, "全部楼栋"));
                    for (Building b : allBuildings) {
                        buildingFilter.addItem(new BuildingFilterItem(b.getId(), b.getName()));
                    }

                    loadTableData(currentRooms);
                },
                e -> Toast.show(RoomManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    // ==================== 工具方法 ====================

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
        table.setSelectionBackground(new Color(AppConstants.PRIMARY.getRed(),
                AppConstants.PRIMARY.getGreen(), AppConstants.PRIMARY.getBlue(), 30));
        table.setSelectionForeground(AppConstants.TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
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
                label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA));
                String status = value != null ? value.toString() : "";
                switch (status) {
                    case "可用":
                        label.setForeground(AppConstants.SUCCESS);
                        break;
                    case "已满":
                        label.setForeground(new Color(0xE67E22));
                        break;
                    case "维修中":
                        label.setForeground(AppConstants.DANGER);
                        break;
                    default:
                        label.setForeground(AppConstants.TEXT_PRIMARY);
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

        public ActionButtonRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            styleSmallButton(editBtn, AppConstants.PRIMARY);
            styleSmallButton(deleteBtn, AppConstants.DANGER);
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            inner.add(editBtn);
            inner.add(deleteBtn);
            add(inner);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground()
                    : (row % 2 == 0 ? Color.WHITE : new Color(0xF8F9FA)));
            return this;
        }
    }

    private class ActionButtonEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JButton editBtn = new JButton("编辑");
        private final JButton deleteBtn = new JButton("删除");
        private int currentRow;

        public ActionButtonEditor() {
            panel.setOpaque(true);
            styleSmallButton(editBtn, AppConstants.PRIMARY);
            styleSmallButton(deleteBtn, AppConstants.DANGER);
            JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
            inner.setOpaque(false);
            inner.add(editBtn);
            inner.add(deleteBtn);
            panel.add(inner);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> showEditDialog(currentRow));
            });

            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> doDelete(currentRow));
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "操作";
        }
    }

    // ==================== 楼栋筛选辅助类 ====================

    private static class BuildingFilterItem {
        final Long id;
        final String display;

        BuildingFilterItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }

        @Override
        public String toString() {
            return display;
        }
    }
}
