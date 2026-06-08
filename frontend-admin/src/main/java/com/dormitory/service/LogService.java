package com.dormitory.service;

import com.dormitory.dao.OperationLogDao;
import com.dormitory.entity.OperationLog;
import com.dormitory.entity.User;
import com.dormitory.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志服务类
 * Provides audit logging and log query capabilities.
 */
public class LogService {

    private static final Logger logger = LoggerFactory.getLogger(LogService.class);

    private final OperationLogDao logDao;

    public LogService() {
        this.logDao = new OperationLogDao();
    }

    /**
     * 记录操作日志
     *
     * @param operation 操作类型（如：新增、修改、删除）
     * @param module    模块名称（如：用户管理、学生管理）
     * @param detail    操作详情
     */
    public void log(String operation, String module, String detail) {
        try {
            OperationLog operationLog = new OperationLog();
            User currentUser = SessionManager.getInstance().getCurrentUser();
            if (currentUser != null) {
                operationLog.setUserId(currentUser.getId());
                operationLog.setUsername(currentUser.getUsername());
            } else {
                operationLog.setUserId(null);
                operationLog.setUsername("系统");
            }
            operationLog.setOperation(operation);
            operationLog.setModule(module);
            operationLog.setDetail(detail);
            logDao.save(operationLog);
        } catch (Exception e) {
            logger.error("记录操作日志失败: operation={}, module={}, detail={}", operation, module, detail, e);
        }
    }

    /**
     * 查询所有操作日志
     */
    public List<OperationLog> findAll() {
        try {
            return logDao.findAll();
        } catch (Exception e) {
            logger.error("查询所有操作日志失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据模块查询操作日志
     *
     * @param module 模块名称
     */
    public List<OperationLog> findByModule(String module) {
        try {
            return logDao.findByModule(module);
        } catch (Exception e) {
            logger.error("根据模块查询操作日志失败: module={}", module, e);
            return new ArrayList<>();
        }
    }

    /**
     * 根据关键字搜索操作日志
     *
     * @param keyword 搜索关键字
     */
    public List<OperationLog> search(String keyword) {
        try {
            return logDao.search(keyword);
        } catch (Exception e) {
            logger.error("搜索操作日志失败: keyword={}", keyword, e);
            return new ArrayList<>();
        }
    }
}
