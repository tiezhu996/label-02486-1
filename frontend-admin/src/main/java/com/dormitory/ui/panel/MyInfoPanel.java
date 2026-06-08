package com.dormitory.ui.panel;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.Student;
import com.dormitory.service.StudentService;
import com.dormitory.ui.component.RoundedPanel;
import com.dormitory.util.DateUtil;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import java.awt.*;

/**
 * 个人信息面板
 * 展示当前登录学生的基本信息（只读）
 */
public class MyInfoPanel extends JPanel {

    private final StudentService studentService = new StudentService();

    private JPanel contentPanel;

    public MyInfoPanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(AppConstants.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 标题
        JLabel titleLabel = new JLabel("个人信息");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_TITLE));
        titleLabel.setForeground(AppConstants.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(titleLabel, BorderLayout.NORTH);

        // 内容区域
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        add(contentPanel, BorderLayout.CENTER);
    }

    public void refreshData() {
        SwingWorker<Student, Void> worker = new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() {
                Long userId = SessionManager.getInstance().getCurrentUserId();
                if (userId == null) {
                    return null;
                }
                return studentService.findByUserId(userId);
            }

            @Override
            protected void done() {
                try {
                    Student student = get();
                    contentPanel.removeAll();

                    if (student == null) {
                        // 暂无学生信息提示
                        JLabel emptyLabel = new JLabel("暂无学生信息", SwingConstants.CENTER);
                        emptyLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_SUBTITLE));
                        emptyLabel.setForeground(AppConstants.TEXT_SECONDARY);
                        contentPanel.add(emptyLabel, BorderLayout.CENTER);
                    } else {
                        contentPanel.add(buildInfoCard(student), BorderLayout.NORTH);
                    }

                    contentPanel.revalidate();
                    contentPanel.repaint();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    /**
     * 构建信息卡片
     */
    private JPanel buildInfoCard(Student student) {
        RoundedPanel card = new RoundedPanel(AppConstants.RADIUS, AppConstants.BG_CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 8, 10, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[][] fields = {
                {"学号", student.getStudentNo()},
                {"姓名", student.getName()},
                {"性别", student.getGender()},
                {"年级", student.getGrade()},
                {"专业", student.getMajor()},
                {"班级", student.getClassName()},
                {"手机号", student.getPhone()},
                {"宿舍楼", student.getBuildingName()},
                {"房间号", student.getRoomNumber()},
                {"入住日期", DateUtil.formatDate(student.getCheckInDate())}
        };

        for (int i = 0; i < fields.length; i++) {
            // 标签列
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            JLabel label = new JLabel(fields[i][0] + "：");
            label.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
            label.setForeground(AppConstants.TEXT_SECONDARY);
            label.setPreferredSize(new Dimension(100, 28));
            formPanel.add(label, gbc);

            // 值列
            gbc.gridx = 1;
            gbc.weightx = 1.0;
            String valueText = (fields[i][1] != null && !fields[i][1].isEmpty()) ? fields[i][1] : "-";
            JLabel value = new JLabel(valueText);
            value.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_BODY));
            value.setForeground(AppConstants.TEXT_PRIMARY);
            formPanel.add(value, gbc);
        }

        card.add(formPanel, BorderLayout.CENTER);
        return card;
    }
}
