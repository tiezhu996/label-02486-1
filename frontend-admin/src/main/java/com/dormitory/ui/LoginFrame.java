package com.dormitory.ui;

import com.dormitory.config.AppConstants;
import com.dormitory.entity.User;
import com.dormitory.service.UserService;
import com.dormitory.ui.component.Toast;
import com.dormitory.util.PasswordUtil;
import com.dormitory.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * 登录窗口
 * 左侧品牌区 + 右侧表单，常见的双栏登录布局
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private final UserService userService = new UserService();

    public LoginFrame() {
        setTitle(AppConstants.APP_NAME);
        setSize(800, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        setContentPane(root);

        // ========== 左侧品牌区 ==========
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(
                        0, 0, AppConstants.PRIMARY,
                        getWidth(), getHeight(), AppConstants.SECONDARY
                );
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(340, 0));
        leftPanel.setLayout(new GridBagLayout());

        JPanel brandContent = new JPanel();
        brandContent.setOpaque(false);
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));

        // 大图标
        JLabel iconLabel = new JLabel("\uD83C\uDFE0");
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 64));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandContent.add(iconLabel);
        brandContent.add(Box.createVerticalStrut(20));

        JLabel brandTitle = new JLabel("宿舍管理系统");
        brandTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandContent.add(brandTitle);
        brandContent.add(Box.createVerticalStrut(10));

        JLabel brandSub = new JLabel("Dormitory Management System");
        brandSub.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        brandSub.setForeground(new Color(255, 255, 255, 200));
        brandSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandContent.add(brandSub);
        brandContent.add(Box.createVerticalStrut(16));

        JLabel brandDesc = new JLabel("<html><div style='text-align:center;width:220px;color:#ffffffcc;'>"
                + "高效便捷的宿舍信息管理平台<br>让管理更轻松</div></html>");
        brandDesc.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        brandDesc.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandContent.add(brandDesc);

        leftPanel.add(brandContent);
        root.add(leftPanel, BorderLayout.WEST);

        // ========== 右侧表单区 ==========
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);

        JPanel formWrapper = new JPanel();
        formWrapper.setOpaque(false);
        formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.Y_AXIS));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        formWrapper.setPreferredSize(new Dimension(360, 420));

        // 欢迎标题
        JLabel welcomeLabel = new JLabel("欢迎登录");
        welcomeLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 26));
        welcomeLabel.setForeground(AppConstants.TEXT_PRIMARY);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formWrapper.add(welcomeLabel);
        formWrapper.add(Box.createVerticalStrut(6));

        JLabel hintLabel = new JLabel("请输入您的账号信息");
        hintLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        hintLabel.setForeground(AppConstants.TEXT_SECONDARY);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formWrapper.add(hintLabel);
        formWrapper.add(Box.createVerticalStrut(36));

        // 用户名
        JLabel userLabel = new JLabel("用户名");
        userLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        userLabel.setForeground(AppConstants.TEXT_PRIMARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formWrapper.add(userLabel);
        formWrapper.add(Box.createVerticalStrut(8));

        usernameField = new JTextField();
        usernameField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setPreferredSize(new Dimension(300, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        usernameField.putClientProperty("JTextField.placeholderText", "请输入用户名");
        formWrapper.add(usernameField);
        formWrapper.add(Box.createVerticalStrut(20));

        // 密码
        JLabel passLabel = new JLabel("密码");
        passLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        passLabel.setForeground(AppConstants.TEXT_PRIMARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formWrapper.add(passLabel);
        formWrapper.add(Box.createVerticalStrut(8));

        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);
        passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordPanel.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER, 1));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Microsoft YaHei", Font.PLAIN, AppConstants.FONT_BODY));
        passwordField.setPreferredSize(new Dimension(300, 42));
        passwordField.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        passwordField.putClientProperty("JTextField.placeholderText", "请输入密码");
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    doLogin();
                }
            }
        });

        JButton eyeBtn = new JButton("\uD83D\uDC41");
        eyeBtn.setToolTipText("显示/隐藏密码");
        eyeBtn.setFont(new Font("SansSerif", Font.PLAIN, 16));
        eyeBtn.setPreferredSize(new Dimension(42, 42));
        eyeBtn.setFocusPainted(false);
        eyeBtn.setContentAreaFilled(false);
        eyeBtn.setBorder(BorderFactory.createEmptyBorder());
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == (char) 0) {
                passwordField.setEchoChar('\u25CF');
                eyeBtn.setText("\uD83D\uDC41");
            } else {
                passwordField.setEchoChar((char) 0);
                eyeBtn.setText("\uD83D\uDD12");
            }
        });
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(eyeBtn, BorderLayout.EAST);
        formWrapper.add(passwordPanel);
        formWrapper.add(Box.createVerticalStrut(32));

        // 登录按钮
        loginButton = new JButton("登  录") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(AppConstants.PRIMARY.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(AppConstants.PRIMARY.brighter());
                } else {
                    g2.setColor(AppConstants.PRIMARY);
                }
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();

                FontMetrics fm = g.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g.setColor(Color.WHITE);
                g.setFont(getFont());
                g.drawString(getText(), textX, textY);
            }
        };
        loginButton.setFont(new Font("Microsoft YaHei", Font.BOLD, AppConstants.FONT_SUBTITLE));
        loginButton.setForeground(Color.WHITE);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setPreferredSize(new Dimension(300, 46));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setContentAreaFilled(false);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> doLogin());
        formWrapper.add(loginButton);

        rightPanel.add(formWrapper);
        root.add(rightPanel, BorderLayout.CENTER);
    }

    /**
     * 执行登录操作
     */
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty()) {
            Toast.show(this, "请输入用户名", "warning");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            Toast.show(this, "请输入密码", "warning");
            passwordField.requestFocus();
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("登录中...");

        String passwordHash = PasswordUtil.hash(password);

        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return userService.login(username, passwordHash);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        SessionManager.getInstance().login(user);
                        Toast.show(LoginFrame.this, "登录成功，欢迎 " + user.getRealName(), "success");
                        Timer timer = new Timer(500, evt -> {
                            dispose();
                            MainFrame mainFrame = new MainFrame();
                            mainFrame.setVisible(true);
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        Toast.show(LoginFrame.this, "用户名或密码错误", "error");
                        loginButton.setEnabled(true);
                        loginButton.setText("登  录");
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                } catch (Exception ex) {
                    Toast.show(LoginFrame.this, "登录异常：" + ex.getMessage(), "error");
                    loginButton.setEnabled(true);
                    loginButton.setText("登  录");
                }
            }
        };
        worker.execute();
    }
}
