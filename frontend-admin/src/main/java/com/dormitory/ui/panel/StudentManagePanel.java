package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Room;
import com.dormitory.entity.Student;
import com.dormitory.service.RoomService;
import com.dormitory.service.StudentService;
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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生管理面板
 * 支持学生信息的增删改查、搜索和宿舍分配
 */
public class StudentManagePanel extends JPanel {

    private final StudentService studentService = new StudentService();
    private final RoomService roomService = new RoomService();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private List<Student> currentStudents = new ArrayList<>();

    public StudentManagePanel() {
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

        // 标题
        JLabel titleLabel = new JLabel("学生管理");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        topPanel.add(titleLabel, BorderLayout.WEST);

        // 右侧：搜索 + 新增按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.putClientProperty("JTextField.placeholderText", "搜索学号/姓名/手机号...");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        JButton searchBtn = createStyledButton("搜索", AppConstants.PRIMARY);
        searchBtn.addActionListener(e -> doSearch());

        // 回车搜索
        searchField.addActionListener(e -> doSearch());

        JButton addBtn = createStyledButton("新增学生", AppConstants.PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton refreshBtn = createStyledButton("刷新", new Color(0x636E72));
        refreshBtn.addActionListener(e -> refreshData());

        rightPanel.add(searchField);
        rightPanel.add(searchBtn);
        rightPanel.add(addBtn);
        rightPanel.add(refreshBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== 表格区域 =====
        String[] columnNames = {"学号", "姓名", "性别", "年级", "专业", "班级", "手机号", "宿舍楼", "房间号", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9; // 只有操作列可编辑
            }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        styleTable(table);

        // 操作列
        TableColumn actionCol = table.getColumnModel().getColumn(9);
        actionCol.setMinWidth(160);
        actionCol.setCellRenderer(new ActionButtonRenderer());
        actionCol.setCellEditor(new ActionButtonEditor());

        // 列宽设置
        int[] colWidths = {100, 80, 50, 60, 100, 80, 120, 80, 80, 160};
        for (int i = 0; i < colWidths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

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
     * 搜索学生（表格查询 loading 最少 300ms）
     */
    private void doSearch() {
        String keyword = searchField.getText().trim();
        TableLoadingUtil.executeWithLoading(this,
                () -> keyword.isEmpty() ? studentService.findAll() : studentService.search(keyword),
                result -> {
                    currentStudents = result;
                    loadTableData(currentStudents);
                },
                e -> Toast.show(StudentManagePanel.this, "搜索失败: " + e.getMessage(), "error")
        );
    }

    /**
     * 将数据加载到表格
     */
    private void loadTableData(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentNo(),
                    s.getName(),
                    s.getGender(),
                    s.getGrade(),
                    s.getMajor(),
                    s.getClassName(),
                    s.getPhone(),
                    s.getBuildingName() != null ? s.getBuildingName() : "-",
                    s.getRoomNumber() != null ? s.getRoomNumber() : "-",
                    "操作"
            });
        }
    }

    /**
     * 显示新增学生对话框
     */
    private void showAddDialog() {
        showStudentDialog(null);
    }

    /**
     * 显示编辑学生对话框
     */
    private void showEditDialog(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentStudents.size()) return;
        Student student = currentStudents.get(rowIndex);
        showStudentDialog(student);
    }

    /**
     * 学生表单对话框（新增 / 编辑通用）
     */
    private void showStudentDialog(Student student) {
        boolean isEdit = student != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner instanceof Frame ? (Frame) owner : null,
                isEdit ? "编辑学生" : "新增学生", true);
        dialog.setSize(580, 620);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(36, 24, 24, 24));

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // 学号
        JTextField studentNoField = addFormField(formPanel, gbc, 0, "学号 *：");
        // 姓名
        JTextField nameField = addFormField(formPanel, gbc, 1, "姓名 *：");
        // 性别
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(createFormLabel("性别："), gbc);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"男", "女"});
        genderBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        genderBox.setPreferredSize(new Dimension(240, 32));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(genderBox, gbc);

        // 年级
        JTextField gradeField = addFormField(formPanel, gbc, 3, "年级：");
        // 专业
        JTextField majorField = addFormField(formPanel, gbc, 4, "专业：");
        // 班级
        JTextField classField = addFormField(formPanel, gbc, 5, "班级：");
        // 手机号
        JTextField phoneField = addFormField(formPanel, gbc, 6, "手机号：");

        // 宿舍分配
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0;
        formPanel.add(createFormLabel("宿舍分配："), gbc);
        JComboBox<RoomItem> roomBox = new JComboBox<>();
        roomBox.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        roomBox.setPreferredSize(new Dimension(280, 32));
        roomBox.addItem(new RoomItem(null, "不分配"));
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(roomBox, gbc);

        // 异步加载可用房间
        new SwingWorker<List<Room>, Void>() {
            @Override
            protected List<Room> doInBackground() {
                return roomService.findAvailable();
            }

            @Override
            protected void done() {
                try {
                    List<Room> rooms = get();
                    for (Room room : rooms) {
                        int remaining = room.getCapacity() - (room.getCurrentCount() != null ? room.getCurrentCount() : 0);
                        String display = (room.getBuildingName() != null ? room.getBuildingName() : "")
                                + "-" + room.getRoomNumber()
                                + "(" + remaining + "/" + room.getCapacity() + ")";
                        roomBox.addItem(new RoomItem(room.getId(), display));
                    }
                    // 编辑模式下选中当前房间
                    if (isEdit && student.getRoomId() != null) {
                        for (int i = 0; i < roomBox.getItemCount(); i++) {
                            RoomItem item = roomBox.getItemAt(i);
                            if (item.id != null && item.id.equals(student.getRoomId())) {
                                roomBox.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();

        // 填充编辑数据
        if (isEdit) {
            studentNoField.setText(student.getStudentNo());
            nameField.setText(student.getName());
            genderBox.setSelectedItem(student.getGender());
            gradeField.setText(student.getGrade());
            majorField.setText(student.getMajor());
            classField.setText(student.getClassName());
            phoneField.setText(student.getPhone());
        }

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        buttonPanel.setOpaque(false);

        JButton cancelBtn = createStyledButton("取消", new Color(0x636E72));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = createStyledButton("保存", AppConstants.PRIMARY);
        saveBtn.addActionListener(e -> {
            // 校验
            String studentNo = studentNoField.getText().trim();
            String name = nameField.getText().trim();
            if (studentNo.isEmpty()) {
                Toast.show(dialog, "学号不能为空", "warning");
                return;
            }
            if (name.isEmpty()) {
                Toast.show(dialog, "姓名不能为空", "warning");
                return;
            }

            Student s = isEdit ? student : new Student();
            s.setStudentNo(studentNo);
            s.setName(name);
            s.setGender((String) genderBox.getSelectedItem());
            s.setGrade(gradeField.getText().trim());
            s.setMajor(majorField.getText().trim());
            s.setClassName(classField.getText().trim());
            s.setPhone(phoneField.getText().trim());

            RoomItem selectedRoom = (RoomItem) roomBox.getSelectedItem();
            Long newRoomId = selectedRoom != null ? selectedRoom.id : null;

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    if (isEdit) {
                        Long oldRoomId = student.getRoomId();
                        s.setRoomId(newRoomId);
                        studentService.update(s);
                        // 处理宿舍变更
                        if (oldRoomId != null && !oldRoomId.equals(newRoomId)) {
                            studentService.removeFromRoom(s.getId());
                            if (newRoomId != null) {
                                studentService.assignRoom(s.getId(), newRoomId);
                            }
                        } else if (oldRoomId == null && newRoomId != null) {
                            studentService.assignRoom(s.getId(), newRoomId);
                        }
                    } else {
                        s.setRoomId(newRoomId);
                        studentService.save(s);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        Toast.show(StudentManagePanel.this, isEdit ? "修改成功" : "新增成功", "success");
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
     * 删除学生
     */
    private void doDelete(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= currentStudents.size()) return;
        Student student = currentStudents.get(rowIndex);

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除学生 \"" + student.getName() + "\" 吗？\n此操作不可恢复。",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                studentService.delete(student.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    Toast.show(StudentManagePanel.this, "删除成功", "success");
                    refreshData();
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    Toast.show(StudentManagePanel.this, "删除失败: " + msg, "error");
                }
            }
        }.execute();
    }

    /**
     * 刷新数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        searchField.setText("");
        TableLoadingUtil.executeWithLoading(this,
                () -> studentService.findAll(),
                result -> {
                    currentStudents = result;
                    loadTableData(currentStudents);
                },
                e -> Toast.show(StudentManagePanel.this, "加载数据失败: " + e.getMessage(), "error")
        );
    }

    // ==================== 工具方法 ====================

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        label.setForeground(AppConstants.TEXT_PRIMARY);
        return label;
    }

    private JTextField addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(createFormLabel(labelText), gbc);
        JTextField field = new JTextField();
        field.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        field.setPreferredSize(new Dimension(200, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(field, gbc);
        return field;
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

        // 交替行颜色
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

        // 表头
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setReorderingAllowed(false);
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

    private void styleSmallButton(JButton button, Color bgColor) {
        button.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SMALL));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(70, 28));
    }

    // ==================== 房间选项辅助类 ====================

    private static class RoomItem {
        final Long id;
        final String display;

        RoomItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }

        @Override
        public String toString() {
            return display;
        }
    }
}
