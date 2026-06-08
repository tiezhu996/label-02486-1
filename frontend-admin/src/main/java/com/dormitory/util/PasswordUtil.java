package com.dormitory.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码加密工具
 * 登录时前端将密码做 SHA-256 哈希后传给后端，后端与数据库中的哈希比对，避免明文传输与明文存储
 */
public final class PasswordUtil {

    private static final String ALG = "SHA-256";

    private PasswordUtil() {
    }

    /**
     * 对明文密码做 SHA-256 哈希，返回十六进制字符串
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance(ALG);
            byte[] hash = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 不可用", e);
        }
    }

    /**
     * 校验明文密码与存储的哈希是否一致
     */
    public static boolean matches(String plainPassword, String storedHash) {
        if (plainPassword == null && storedHash == null) {
            return true;
        }
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        return hash(plainPassword).equalsIgnoreCase(storedHash);
    }
}
