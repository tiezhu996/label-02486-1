package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.OperationLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志数据访问对象
 */
public class OperationLogDao {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogDao.class);

    public List<OperationLog> findAll() {
        String sql = "SELECT * FROM operation_log ORDER BY created_at DESC";
        List<OperationLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有操作日志失败", e);
            throw new RuntimeException("查询所有操作日志失败", e);
        }
        return list;
    }

    public List<OperationLog> findByModule(String module) {
        String sql = "SELECT * FROM operation_log WHERE module=? ORDER BY created_at DESC";
        List<OperationLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, module);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据模块查询操作日志失败: {}", module, e);
            throw new RuntimeException("根据模块查询操作日志失败", e);
        }
        return list;
    }

    public List<OperationLog> search(String keyword) {
        String sql = "SELECT * FROM operation_log WHERE operation LIKE ? OR module LIKE ? OR detail LIKE ? OR username LIKE ? ORDER BY created_at DESC";
        List<OperationLog> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("搜索操作日志失败: {}", keyword, e);
            throw new RuntimeException("搜索操作日志失败", e);
        }
        return list;
    }

    public void save(OperationLog log) {
        String sql = "INSERT INTO operation_log (user_id,username,operation,module,detail) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, log.getUserId());
            ps.setString(2, log.getUsername());
            ps.setString(3, log.getOperation());
            ps.setString(4, log.getModule());
            ps.setString(5, log.getDetail());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存操作日志失败", e);
        }
    }

    private OperationLog mapRow(ResultSet rs) throws SQLException {
        OperationLog log = new OperationLog();
        log.setId(rs.getLong("id"));
        log.setUserId(rs.getObject("user_id", Long.class));
        log.setUsername(rs.getString("username"));
        log.setOperation(rs.getString("operation"));
        log.setModule(rs.getString("module"));
        log.setDetail(rs.getString("detail"));
        log.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return log;
    }
}
