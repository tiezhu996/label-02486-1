package com.dormitory.util;

/**
 * 数据校验工具类
 */
public class ValidationUtil {

    private ValidationUtil() {
        // 禁止实例化
    }

    /**
     * 判断字符串是否为空（null 或空白）
     */
    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * 校验手机号（11位数字）
     */
    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        return phone.matches("^\\d{11}$");
    }

    /**
     * 校验学号（非空且长度不小于4）
     */
    public static boolean isValidStudentNo(String no) {
        return !isEmpty(no) && no.trim().length() >= 4;
    }

    /**
     * 判断字符串是否为正数
     */
    public static boolean isPositiveNumber(String s) {
        if (isEmpty(s)) {
            return false;
        }
        try {
            double value = Double.parseDouble(s.trim());
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 要求字符串非空，否则抛出 IllegalArgumentException
     *
     * @param value     要检查的值
     * @param fieldName 字段名称（用于异常消息）
     * @return 去除首尾空白后的值
     */
    public static String requireNonEmpty(String value, String fieldName) {
        if (isEmpty(value)) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
        return value.trim();
    }
}
