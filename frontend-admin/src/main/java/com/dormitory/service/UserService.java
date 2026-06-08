package com.dormitory.service;

import com.dormitory.dao.OperationLogDao;
import com.dormitory.dao.UserDao;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.PasswordUtil;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserDao userDao;
    private final OperationLogDao operationLogDao;

    public UserService() {
        this.userDao = new UserDao();
        this.operationLogDao = new OperationLogDao();
    }

    /**
     * 登录校验。客户端需先将密码做 SHA-256 哈希后再传入，与库中存储的哈希比对。
     */
    public User login(String username, String passwordHashFromClient) {
        User user = userDao.findByUsername(username);
        if (user != null && user.getPassword() != null
                && user.getPassword().equalsIgnoreCase(passwordHashFromClient)) {
            logger.info("用户登录成功: {}", username);
            return user;
        }
        logger.warn("用户登录失败: {}", username);
        return null;
    }

    public List<User> findAll() {
        return userDao.findAll();
    }

    public List<User> findByRole(String role) {
        return userDao.findByRole(role);
    }

    public User findById(Long id) {
        return userDao.findById(id);
    }

    public void save(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(PasswordUtil.hash(user.getPassword()));
        }
        userDao.save(user);
        log("新增用户", "用户管理", "新增用户: " + user.getUsername());
        logger.info("新增用户: {}", user.getUsername());
    }

    public void update(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        userDao.update(user);
        log("修改用户", "用户管理", "修改用户: " + user.getUsername());
        logger.info("修改用户: {}", user.getUsername());
    }

    public void delete(Long id) {
        userDao.delete(id);
        log("删除用户", "用户管理", "删除用户ID: " + id);
        logger.info("删除用户ID: {}", id);
    }

    public void updatePassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        userDao.updatePassword(id, PasswordUtil.hash(newPassword));
        log("修改密码", "用户管理", "修改用户密码, 用户ID: " + id);
        logger.info("修改用户密码, 用户ID: {}", id);
    }

    private void log(String operation, String module, String detail) {
        OperationLog log = new OperationLog();
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            log.setUserId(currentUser.getId());
            log.setUsername(currentUser.getUsername());
        }
        log.setOperation(operation);
        log.setModule(module);
        log.setDetail(detail);
        operationLogDao.save(log);
    }
}
