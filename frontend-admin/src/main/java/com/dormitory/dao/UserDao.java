package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象
 */
public class UserDao {

    private final Logger logger = LoggerFactory.getLogger(UserDao.class);

    public User findByUsername(String username) {
        String sql = "SELECT * FROM sys_user WHERE username=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据用户名查询用户失败: {}", username, e);
            throw new RuntimeException("根据用户名查询用户失败", e);
        }
        return null;
    }

    public User findById(Long id) {
        String sql = "SELECT * FROM sys_user WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询用户失败: {}", id, e);
            throw new RuntimeException("根据ID查询用户失败", e);
        }
        return null;
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM sys_user ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有用户失败", e);
            throw new RuntimeException("查询所有用户失败", e);
        }
        return list;
    }

    public List<User> findByRole(String role) {
        String sql = "SELECT * FROM sys_user WHERE role=? ORDER BY created_at DESC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据角色查询用户失败: {}", role, e);
            throw new RuntimeException("根据角色查询用户失败", e);
        }
        return list;
    }

    public void save(User user) {
        String sql = "INSERT INTO sys_user (username,password,real_name,role,phone,status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRealName());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());
            ps.setInt(6, user.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存用户失败: {}", user.getUsername(), e);
            throw new RuntimeException("保存用户失败", e);
        }
    }

    public void update(User user) {
        String sql = "UPDATE sys_user SET username=?,real_name=?,role=?,phone=?,status=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getRealName());
            ps.setString(3, user.getRole());
            ps.setString(4, user.getPhone());
            ps.setInt(5, user.getStatus());
            ps.setLong(6, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新用户失败: {}", user.getId(), e);
            throw new RuntimeException("更新用户失败", e);
        }
    }

    public void updatePassword(Long id, String password) {
        String sql = "UPDATE sys_user SET password=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, password);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新用户密码失败: {}", id, e);
            throw new RuntimeException("更新用户密码失败", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM sys_user WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除用户失败: {}", id, e);
            throw new RuntimeException("删除用户失败", e);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM sys_user";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("统计用户数量失败", e);
            throw new RuntimeException("统计用户数量失败", e);
        }
        return 0;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRealName(rs.getString("real_name"));
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getInt("status"));
        user.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        user.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return user;
    }
}
