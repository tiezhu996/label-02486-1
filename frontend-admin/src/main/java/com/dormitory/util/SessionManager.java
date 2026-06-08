package com.dormitory.util;

import com.dormitory.entity.User;

/**
 * 会话管理器 - 单例模式
 * 管理当前登录用户的会话信息
 */
public class SessionManager {

    private static volatile SessionManager instance;

    private User currentUser;

    private SessionManager() {
        // 私有构造，防止外部实例化
    }

    /**
     * 获取单例实例
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager();
                }
            }
        }
        return instance;
    }

    /**
     * 用户登录，保存当前用户信息
     */
    public void login(User user) {
        this.currentUser = user;
    }

    /**
     * 用户登出，清除当前用户信息
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * 获取当前登录用户
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * 判断是否已登录
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * 获取当前用户角色
     */
    public String getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    /**
     * 获取当前用户ID
     */
    public Long getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : null;
    }
}
