package com.dormitory.config;

import java.awt.Color;

/**
 * 应用常量定义
 */
public final class AppConstants {

    private AppConstants() {
        // 禁止实例化
    }

    // ==================== 角色常量 ====================
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_MAINTENANCE = "MAINTENANCE";

    // ==================== 房间状态 ====================
    public static final String ROOM_AVAILABLE = "AVAILABLE";
    public static final String ROOM_FULL = "FULL";
    public static final String ROOM_MAINTENANCE = "MAINTENANCE";

    // ==================== 费用状态 ====================
    public static final String FEE_UNPAID = "UNPAID";
    public static final String FEE_PAID = "PAID";
    public static final String FEE_OVERDUE = "OVERDUE";

    // ==================== 费用类型 ====================
    public static final String FEE_TYPE_ACCOMMODATION = "ACCOMMODATION";
    public static final String FEE_TYPE_UTILITY = "UTILITY";
    public static final String FEE_TYPE_OTHER = "OTHER";

    // ==================== 报修状态 ====================
    public static final String REPAIR_PENDING = "PENDING";
    public static final String REPAIR_ASSIGNED = "ASSIGNED";
    public static final String REPAIR_IN_PROGRESS = "IN_PROGRESS";
    public static final String REPAIR_COMPLETED = "COMPLETED";
    public static final String REPAIR_REJECTED = "REJECTED";

    // ==================== 报修优先级 ====================
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_NORMAL = "NORMAL";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";

    // ==================== 查寝状态 ====================
    public static final String CHECK_PRESENT = "PRESENT";
    public static final String CHECK_ABSENT = "ABSENT";
    public static final String CHECK_LATE = "LATE";
    public static final String CHECK_LEAVE = "LEAVE";

    // ==================== 颜色常量 ====================
    public static final Color PRIMARY = new Color(0x4A90D9);
    public static final Color SECONDARY = new Color(0x6C5CE7);
    public static final Color SUCCESS = new Color(0x00B894);
    public static final Color WARNING = new Color(0xFDCB6E);
    public static final Color DANGER = new Color(0xE17055);
    public static final Color BG_MAIN = new Color(0xF0F2F5);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color SIDEBAR_BG = new Color(0x2C3E50);
    public static final Color SIDEBAR_ACTIVE = new Color(0x34495E);
    public static final Color TEXT_PRIMARY = new Color(0x2D3436);
    public static final Color TEXT_SECONDARY = new Color(0x636E72);
    public static final Color BORDER = new Color(0xDFE6E9);

    // ==================== 字体大小 ====================
    public static final int FONT_TITLE = 20;
    public static final int FONT_SUBTITLE = 16;
    public static final int FONT_BODY = 14;
    public static final int FONT_SMALL = 12;

    // ==================== 布局常量 ====================
    public static final int SIDEBAR_WIDTH = 220;
    /** 侧边栏收起时的宽度（仅显示图标居中） */
    public static final int SIDEBAR_COLLAPSED_WIDTH = 56;
    public static final int HEADER_HEIGHT = 55;
    public static final int PADDING = 16;
    public static final int RADIUS = 10;

    // ==================== 应用信息 ====================
    public static final String APP_NAME = "宿舍管理系统";
    public static final String APP_VERSION = "1.0.0";
}
