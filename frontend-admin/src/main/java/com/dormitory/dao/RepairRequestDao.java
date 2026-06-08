package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.RepairRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 维修报修数据访问对象
 */
public class RepairRequestDao {

    private static final Logger logger = LoggerFactory.getLogger(RepairRequestDao.class);

    private static final String BASE_SELECT =
            "SELECT rr.*, s.name as student_name, r.room_number, u.real_name as maintenance_name " +
            "FROM repair_request rr " +
            "LEFT JOIN student s ON rr.student_id=s.id " +
            "LEFT JOIN room r ON rr.room_id=r.id " +
            "LEFT JOIN sys_user u ON rr.maintenance_user_id=u.id";

    public List<RepairRequest> findAll() {
        String sql = BASE_SELECT + " ORDER BY rr.created_at DESC";
        List<RepairRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有报修记录失败", e);
            throw new RuntimeException("查询所有报修记录失败", e);
        }
        return list;
    }

    public List<RepairRequest> findByStudentId(Long studentId) {
        String sql = BASE_SELECT + " WHERE rr.student_id=? ORDER BY rr.created_at DESC";
        List<RepairRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据学生ID查询报修失败: {}", studentId, e);
            throw new RuntimeException("根据学生ID查询报修失败", e);
        }
        return list;
    }

    public List<RepairRequest> findByMaintenanceUserId(Long maintenanceUserId) {
        String sql = BASE_SELECT + " WHERE rr.maintenance_user_id=? ORDER BY rr.created_at DESC";
        List<RepairRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maintenanceUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据维修人员ID查询报修失败: {}", maintenanceUserId, e);
            throw new RuntimeException("根据维修人员ID查询报修失败", e);
        }
        return list;
    }

    public List<RepairRequest> findByStatus(String status) {
        String sql = BASE_SELECT + " WHERE rr.status=? ORDER BY rr.created_at DESC";
        List<RepairRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据状态查询报修失败: {}", status, e);
            throw new RuntimeException("根据状态查询报修失败", e);
        }
        return list;
    }

    public RepairRequest findById(Long id) {
        String sql = BASE_SELECT + " WHERE rr.id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询报修失败: {}", id, e);
            throw new RuntimeException("根据ID查询报修失败", e);
        }
        return null;
    }

    public void save(RepairRequest rr) {
        String sql = "INSERT INTO repair_request (student_id,room_id,title,description,status,priority) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, rr.getStudentId());
            ps.setLong(2, rr.getRoomId());
            ps.setString(3, rr.getTitle());
            ps.setString(4, rr.getDescription());
            ps.setString(5, rr.getStatus() != null ? rr.getStatus() : "PENDING");
            ps.setString(6, rr.getPriority() != null ? rr.getPriority() : "NORMAL");
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存报修记录失败", e);
            throw new RuntimeException("保存报修记录失败", e);
        }
    }

    public void update(RepairRequest rr) {
        String sql = "UPDATE repair_request SET title=?,description=?,status=?,priority=?,feedback=?,rating=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rr.getTitle());
            ps.setString(2, rr.getDescription());
            ps.setString(3, rr.getStatus());
            ps.setString(4, rr.getPriority());
            ps.setString(5, rr.getFeedback());
            ps.setObject(6, rr.getRating());
            ps.setLong(7, rr.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新报修记录失败: {}", rr.getId(), e);
            throw new RuntimeException("更新报修记录失败", e);
        }
    }

    public void assign(Long id, Long maintenanceUserId) {
        String sql = "UPDATE repair_request SET maintenance_user_id=?, status='ASSIGNED', assigned_at=NOW() WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, maintenanceUserId);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("分配维修人员失败, 报修ID: {}", id, e);
            throw new RuntimeException("分配维修人员失败", e);
        }
    }

    public void complete(Long id) {
        String sql = "UPDATE repair_request SET status='COMPLETED', completed_at=NOW() WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("完成维修失败, 报修ID: {}", id, e);
            throw new RuntimeException("完成维修失败", e);
        }
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM repair_request WHERE status=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("统计报修数量失败, 状态: {}", status, e);
            throw new RuntimeException("统计报修数量失败", e);
        }
        return 0;
    }

    private RepairRequest mapRow(ResultSet rs) throws SQLException {
        RepairRequest rr = new RepairRequest();
        rr.setId(rs.getLong("id"));
        rr.setStudentId(rs.getLong("student_id"));
        rr.setRoomId(rs.getLong("room_id"));
        rr.setTitle(rs.getString("title"));
        rr.setDescription(rs.getString("description"));
        rr.setStatus(rs.getString("status"));
        rr.setMaintenanceUserId(rs.getObject("maintenance_user_id", Long.class));
        rr.setPriority(rs.getString("priority"));
        rr.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        rr.setAssignedAt(rs.getTimestamp("assigned_at") != null ? rs.getTimestamp("assigned_at").toLocalDateTime() : null);
        rr.setCompletedAt(rs.getTimestamp("completed_at") != null ? rs.getTimestamp("completed_at").toLocalDateTime() : null);
        rr.setFeedback(rs.getString("feedback"));
        rr.setRating(rs.getObject("rating", Integer.class));
        rr.setStudentName(rs.getString("student_name"));
        rr.setRoomNumber(rs.getString("room_number"));
        rr.setMaintenanceName(rs.getString("maintenance_name"));
        return rr;
    }
}
