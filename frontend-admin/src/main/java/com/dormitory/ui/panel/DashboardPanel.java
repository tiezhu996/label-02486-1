package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.RepairRequest;
import com.dormitory.entity.Student;
import com.dormitory.service.BuildingService;
import com.dormitory.service.FeeService;
import com.dormitory.service.RepairService;
import com.dormitory.service.RoomService;
import com.dormitory.service.StudentService;
import com.dormitory.ui.component.Refreshable;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.ui.component.StatsCard;
import com.dormitory.util.TableLoadingUtil;
import com.dormitory.util.TableTooltipUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * 系统首页仪表盘面板
 * 展示统计概览、最近入住学生和最近报修信息
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final StudentService studentService = new StudentService();
    private final BuildingService buildingService = new BuildingService();
    private final RoomService roomService = new RoomService();
    private final RepairService repairService = new RepairService();
    private final FeeService feeService = new FeeService();

    private StatsCard studentCard;
    private StatsCard buildingCard;
    private StatsCard roomCard;
    private StatsCard repairCard;
    private StatsCard overdueFeeCard;

    private DefaultTableModel recentStudentModel;
    private DefaultTableModel recentRepairModel;

    public DashboardPanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ===== 主内容面板 =====
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // ----- 标题 -----
        JLabel titleLabel = new JLabel("系统首页");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        titlePanel.add(titleLabel);
        contentPanel.add(titlePanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // ----- 统计卡片行 -----
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        studentCard = new StatsCard("学生总数", "加载中...", AppConstants.PRIMARY);
        buildingCard = new StatsCard("楼栋总数", "加载中...", AppConstants.SECONDARY);
        roomCard = new StatsCard("房间总数", "加载中...", AppConstants.SUCCESS);
        repairCard = new StatsCard("待处理报修", "加载中...", AppConstants.DANGER);
        overdueFeeCard = new StatsCard("逾期账单", "加载中...", new Color(0xE67E22));

        statsPanel.add(studentCard);
        statsPanel.add(buildingCard);
        statsPanel.add(roomCard);
        statsPanel.add(repairCard);
        statsPanel.add(overdueFeeCard);

        contentPanel.add(statsPanel);
        contentPanel.add(Box.createVerticalStrut(20));

        // ----- 下方两个区域并列 -----
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 最近入住学生
        bottomPanel.add(createRecentStudentPanel());

        // 最近报修
        bottomPanel.add(createRecentRepairPanel());

        contentPanel.add(bottomPanel);

        // 放入滚动面板以支持内容较多时滚动
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppConstants.BG_MAIN);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * 创建"最近入住学生"面板
     */
    private JPanel createRecentStudentPanel() {
        RoundedPanel panel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // 标题
        JLabel sectionTitle = new JLabel("最近入住学生");
        sectionTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SUBTITLE));
        sectionTitle.setForeground(AppConstants.TEXT_PRIMARY);
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        // 表格
        String[] columns = {"学号", "姓名", "宿舍楼", "房间号"};
        recentStudentModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(recentStudentModel);
        styleTable(table);
        TableTooltipUtil.install(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 创建"最近报修"面板
     */
    private JPanel createRecentRepairPanel() {
        RoundedPanel panel = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // 标题
        JLabel sectionTitle = new JLabel("最近报修");
        sectionTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SUBTITLE));
        sectionTitle.setForeground(AppConstants.TEXT_PRIMARY);
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        // 表格
        String[] columns = {"报修标题", "学生", "房间号", "状态"};
        recentRepairModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(recentRepairModel);
        styleTable(table);

        // 状态列渲染器
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    String status = value != null ? value.toString() : "";
                    switch (status) {
                        case "待处理":
                            label.setForeground(AppConstants.DANGER);
                            break;
                        case "处理中":
                            label.setForeground(AppConstants.WARNING);
                            break;
                        case "已完成":
                            label.setForeground(AppConstants.SUCCESS);
                            break;
                        default:
                            label.setForeground(AppConstants.TEXT_PRIMARY);
                    }
                }
                return label;
            }
        });

        TableTooltipUtil.install(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * 统一表格样式
     */
    private void styleTable(JTable table) {
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        table.setRowHeight(36);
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

        // 表头样式
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
        header.setBackground(AppConstants.BG_MAIN);
        header.setForeground(AppConstants.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppConstants.BORDER));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setReorderingAllowed(false);
    }

    /**
     * 刷新仪表盘数据（表格查询 loading 最少 300ms）
     */
    public void refreshData() {
        TableLoadingUtil.executeWithLoading(this,
                () -> {
                    int students = studentService.count();
                    int buildings = buildingService.count();
                    int rooms = roomService.count();
                    int pendingRepairs = repairService.countByStatus(AppConstants.REPAIR_PENDING);
                    int overdueFees = feeService.countByStatus(AppConstants.FEE_OVERDUE);
                    return new int[]{students, buildings, rooms, pendingRepairs, overdueFees};
                },
                c -> {
                    studentCard.setValue(String.valueOf(c[0]));
                    buildingCard.setValue(String.valueOf(c[1]));
                    roomCard.setValue(String.valueOf(c[2]));
                    repairCard.setValue(String.valueOf(c[3]));
                    overdueFeeCard.setValue(String.valueOf(c[4]));
                },
                e -> {
                    studentCard.setValue("--");
                    buildingCard.setValue("--");
                    roomCard.setValue("--");
                    repairCard.setValue("--");
                    overdueFeeCard.setValue("--");
                }
        );

        // 加载最近入住学生（取前5条）
        TableLoadingUtil.executeWithLoading(this,
                () -> studentService.findAll(),
                students -> {
                    recentStudentModel.setRowCount(0);
                    int limit = Math.min(5, students.size());
                    for (int i = 0; i < limit; i++) {
                        Student s = students.get(i);
                        recentStudentModel.addRow(new Object[]{
                                s.getStudentNo(),
                                s.getName(),
                                s.getBuildingName() != null ? s.getBuildingName() : "-",
                                s.getRoomNumber() != null ? s.getRoomNumber() : "-"
                        });
                    }
                },
                e -> recentStudentModel.setRowCount(0)
        );

        // 加载最近报修（取前5条）
        TableLoadingUtil.executeWithLoading(this,
                () -> repairService.findAll(),
                repairs -> {
                    recentRepairModel.setRowCount(0);
                    int limit = Math.min(5, repairs.size());
                    for (int i = 0; i < limit; i++) {
                        RepairRequest r = repairs.get(i);
                        String statusText;
                        switch (r.getStatus() != null ? r.getStatus() : "") {
                            case AppConstants.REPAIR_PENDING:
                                statusText = "待处理";
                                break;
                            case AppConstants.REPAIR_ASSIGNED:
                                statusText = "已分配";
                                break;
                            case AppConstants.REPAIR_IN_PROGRESS:
                                statusText = "处理中";
                                break;
                            case AppConstants.REPAIR_COMPLETED:
                                statusText = "已完成";
                                break;
                            case AppConstants.REPAIR_REJECTED:
                                statusText = "已拒绝";
                                break;
                            default:
                                statusText = r.getStatus();
                        }
                        recentRepairModel.addRow(new Object[]{
                                r.getTitle(),
                                r.getStudentName() != null ? r.getStudentName() : "-",
                                r.getRoomNumber() != null ? r.getRoomNumber() : "-",
                                statusText
                        });
                    }
                },
                e -> recentRepairModel.setRowCount(0)
        );
    }
}
