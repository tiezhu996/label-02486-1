package com.dormitory.util;

import javax.swing.*;
import java.awt.*;

/**
 * 表格查询 loading 工具类
 * 在表格区域显示加载遮罩，最少展示 300ms
 */
public final class TableLoadingUtil {

    private static final int LOADING_MIN_MS = 300;

    private TableLoadingUtil() {}

    /**
     * 在指定面板上显示 loading 遮罩并执行后台查询，loading 最少展示 300ms
     *
     * @param parent     面板（需要是 JComponent）
     * @param task       后台查询任务
     * @param onSuccess  查询成功回调（EDT 线程）
     * @param onError    查询失败回调（EDT 线程），可为 null
     * @param <T>        查询结果类型
     */
    public static <T> void executeWithLoading(JComponent parent, LoadingTask<T> task,
                                               java.util.function.Consumer<T> onSuccess,
                                               java.util.function.Consumer<Exception> onError) {
        // 创建 loading 遮罩
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 180));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        overlay.setOpaque(false);

        JLabel loadingLabel = new JLabel("加载中...");
        loadingLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        loadingLabel.setForeground(new Color(0x636E72));
        overlay.add(loadingLabel);

        // 添加遮罩到 glassPane 或 layeredPane
        JRootPane rootPane = parent.getRootPane();
        if (rootPane != null) {
            rootPane.setGlassPane(overlay);
            overlay.setVisible(true);
        }

        final long start = System.currentTimeMillis();

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.execute();
            }

            @Override
            protected void done() {
                try {
                    T result = get();
                    int delay = Math.max(0, LOADING_MIN_MS - (int) (System.currentTimeMillis() - start));
                    Timer t = new Timer(delay, e -> {
                        overlay.setVisible(false);
                        onSuccess.accept(result);
                    });
                    t.setRepeats(false);
                    t.start();
                } catch (Exception e) {
                    overlay.setVisible(false);
                    if (onError != null) {
                        Throwable cause = e.getCause() != null ? e.getCause() : e;
                        onError.accept(cause instanceof Exception ? (Exception) cause : new Exception(cause));
                    }
                }
            }
        }.execute();
    }

    @FunctionalInterface
    public interface LoadingTask<T> {
        T execute() throws Exception;
    }
}
