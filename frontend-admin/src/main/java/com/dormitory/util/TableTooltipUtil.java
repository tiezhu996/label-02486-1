package com.dormitory.util;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

/**
 * 表格单元格内容被截断时，hover 显示 tooltip 的工具类
 */
public class TableTooltipUtil {

    private TableTooltipUtil() {
    }

    /**
     * 为 JTable 添加自动 tooltip 支持。
     * 当单元格文本宽度超过列宽时，hover 时以 tooltip 显示完整内容。
     */
    public static void install(JTable table) {
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col < 0) {
                    table.setToolTipText(null);
                    return;
                }

                Object value = table.getValueAt(row, col);
                if (value == null) {
                    table.setToolTipText(null);
                    return;
                }

                // 获取渲染组件来判断实际文本宽度
                TableCellRenderer renderer = table.getCellRenderer(row, col);
                Component comp = table.prepareRenderer(renderer, row, col);

                int cellWidth = table.getColumnModel().getColumn(col).getWidth();

                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    String text = label.getText();
                    if (text != null && !text.isEmpty()) {
                        FontMetrics fm = label.getFontMetrics(label.getFont());
                        Insets insets = label.getInsets();
                        int textWidth = fm.stringWidth(text) + insets.left + insets.right;
                        if (textWidth > cellWidth) {
                            table.setToolTipText(text);
                        } else {
                            table.setToolTipText(null);
                        }
                    } else {
                        table.setToolTipText(null);
                    }
                } else {
                    // 非 JLabel 的渲染组件（如按钮面板），不显示 tooltip
                    table.setToolTipText(null);
                }
            }
        });
    }
}
