package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Building;
import com.dormitory.service.BuildingService;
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
 * 楼栋管理面板
 * 支持楼栋信息的增删改查
 */
public class BuildingManagePanel extends JPanel {

    private final BuildingService buildingService = new BuildingService();

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Building> currentBuildings = new ArrayList<>();

    public BuildingManagePanel() {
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

        JLabel titleLabel = new JLabel("楼栋管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JButton addBtn = createStyledButton("新增楼栋", AppConstants.PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton refreshBtn = createStyledButton("刷新", new Color(0x636E72));
        refreshBtn.addActionListener(e -> refreshData());

        rightPanel.add(addBtn);
        rightPanel.add(refreshBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== 表格区域 =====
        String[] columnNames = {"楼栋名称", "楼层数", "描述", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        styleTable(table);

        // 列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        // 操作列
        TableColumn actionCol = table.getColumnModel().getColumn(3);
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

    private void loadTableData(List<Building> buildings) {
        tableModel.setRowCount(0);
        for (Building b : buildings) {
            tableModel.addRow(new Object[]{
                    b.getName(),
                    b.getFloors(),
                    b.getDescription() != null ? b.getDescription() : "",
                    "操作"
            });
        }
    }

    private void showAddDialog() {
        showBuildingDialog(null);
    }

    private void showEditDialog(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentBuildings.size()) return;
        Building building = currentBuildings.get(rowIndex);
        showBuildingDialog(building);
    }

    /**
     * 楼栋表单对话框（新增 / 编辑通用）
     */
    private void showBuildingDialog(Building building) {
        boolean isEdit = building != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null,
                isEdit ? "编辑楼栋" : "新增楼栋", true);
        dialog.setSize(520, 460);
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

        // 楼栋名称
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(createFormLabel("楼栋名称 *："), gbc);
        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        nameField.setPreferredSize(new Dimension(220, 32));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        // 楼层数
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(createFormLabel("楼层数 *："), gbc);
        SpinnerNumberModel floorModel = new SpinnerNumberModel(6, 1, 30, 1);
        JSpinner floorsSpinner = new JSpinner(floorModel);
        floorsSpinner.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        floorsSpinner.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(floorsSpinner, gbc);

        // 描述
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFormLabel("描述："), gbc);
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(220, 100));
        descScroll.setBorder(null);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(descScroll, gbc);

        // 填充编辑数据
        if (isEdit) {
            nameField.setText(building.getName());
            floorsSpinner.setValue(building.getFloors() != null ? building.getFloors() : 6);
            descArea.setText(building.getDescription() != null ? building.getDescription() : "");
        }

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttonPanel.setOpaque(false);

        JButton cancelBtn = createStyledButton("取消", new Color(0x636E72));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = createStyledButton("保存", AppConstants.PRIMARY);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                Toast.show(dialog, "楼栋名称不能为空", "warning");
                return;
            }

            Building b = isEdit ? building : new Building();
            b.setName(name);
            b.setFloors((Integer) floorsSpinner.getValue());
            b.setDescription(descArea.getText().trim());

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (isEdit) {
                        buildingService.update(b);
                    } else {
                        buildingService.save(b);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        Toast.show(BuildingManagePanel.this, isEdit ? "修改成功" : "新增成功", "success");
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
     * 删除楼栋
     */
    private void doDelete(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentBuildings.size()) return;
        Building building = currentBuildings.get(rowIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除楼栋 \"" + building.getName() + "\" 吗？\n此操作不可恢复。",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                buildingService.delete(building.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Toast.show(BuildingManagePanel.this, "删除成功", "success");
                    refreshData();
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(BuildingManagePanel.this, "删除失败: " + msg, "error");
                }
            }
        }.execute();
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> buildingService.findAll(),
                result -> {
                    currentBuildings = result;
                    loadTableData(currentBuildings);
                },
                e -> Toast.show(BuildingManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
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
}
