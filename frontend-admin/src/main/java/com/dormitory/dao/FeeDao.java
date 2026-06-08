package com.dormitory.dao;

import com.dormitory.config.AppConstants;
import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.Fee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 费用数据访问对象
 */
public class FeeDao {

    private static final Logger logger = LoggerFactory.getLogger(FeeDao.class);

    private static final String BASE_SELECT =
            "SELECT f.*, s.name as student_name, s.student_no, r.room_number " +
            "FROM fee f " +
            "LEFT JOIN student s ON f.student_id=s.id " +
            "LEFT JOIN room r ON f.room_id=r.id";

    public List<Fee> findAll() {
        String sql = BASE_SELECT + " ORDER BY f.created_at DESC";
        List<Fee> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有费用记录失败", e);
            throw new RuntimeException("查询所有费用记录失败", e);
        }
        return list;
    }

    public List<Fee> findByStudentId(Long studentId) {
        String sql = BASE_SELECT + " WHERE f.student_id=? ORDER BY f.created_at DESC";
        List<Fee> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据学生ID查询费用失败: {}", studentId, e);
            throw new RuntimeException("根据学生ID查询费用失败", e);
        }
        return list;
    }

    public List<Fee> findByStatus(String status) {
        String sql = BASE_SELECT + " WHERE f.status=? ORDER BY f.created_at DESC";
        List<Fee> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据状态查询费用失败: {}", status, e);
            throw new RuntimeException("根据状态查询费用失败", e);
        }
        return list;
    }

    public Fee findById(Long id) {
        String sql = BASE_SELECT + " WHERE f.id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询费用失败: {}", id, e);
            throw new RuntimeException("根据ID查询费用失败", e);
        }
        return null;
    }

    public void save(Fee f) {
        String sql = "INSERT INTO fee (student_id,room_id,amount,fee_type,status,semester,description,due_date) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, f.getStudentId());
            ps.setObject(2, f.getRoomId());
            ps.setBigDecimal(3, f.getAmount());
            ps.setString(4, f.getFeeType());
            ps.setString(5, f.getStatus());
            ps.setString(6, f.getSemester());
            ps.setString(7, f.getDescription());
            if (f.getDueDate() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(f.getDueDate()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存费用记录失败", e);
            throw new RuntimeException("保存费用记录失败", e);
        }
    }

    public void update(Fee f) {
        String sql = "UPDATE fee SET student_id=?,room_id=?,amount=?,fee_type=?,status=?,semester=?,description=?,due_date=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, f.getStudentId());
            ps.setObject(2, f.getRoomId());
            ps.setBigDecimal(3, f.getAmount());
            ps.setString(4, f.getFeeType());
            ps.setString(5, f.getStatus());
            ps.setString(6, f.getSemester());
            ps.setString(7, f.getDescription());
            if (f.getDueDate() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(f.getDueDate()));
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.setLong(9, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新费用记录失败: {}", f.getId(), e);
            throw new RuntimeException("更新费用记录失败", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM fee WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除费用记录失败: {}", id, e);
            throw new RuntimeException("删除费用记录失败", e);
        }
    }

    public void markAsPaid(Long id) {
        String sql = "UPDATE fee SET status='PAID', paid_at=NOW() WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("标记费用已缴失败: {}", id, e);
            throw new RuntimeException("标记费用已缴失败", e);
        }
    }

    public int batchMarkOverdue(LocalDateTime now) {
        String sql = "UPDATE fee SET status=?, overdue_at=NOW() WHERE status=? AND due_date IS NOT NULL AND due_date < ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.FEE_OVERDUE);
            ps.setString(2, AppConstants.FEE_UNPAID);
            ps.setTimestamp(3, Timestamp.valueOf(now));
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("批量标记逾期失败", e);
            throw new RuntimeException("批量标记逾期失败", e);
        }
    }

    public List<Fee> findEligibleForOverdue(LocalDateTime now) {
        String sql = BASE_SELECT + " WHERE f.status=? AND f.due_date IS NOT NULL AND f.due_date < ? ORDER BY f.due_date ASC";
        List<Fee> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, AppConstants.FEE_UNPAID);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询待逾期账单失败", e);
            throw new RuntimeException("查询待逾期账单失败", e);
        }
        return list;
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM fee WHERE status=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("根据状态统计费用数量失败: {}", status, e);
            throw new RuntimeException("根据状态统计费用数量失败", e);
        }
        return 0;
    }

    private Fee mapRow(ResultSet rs) throws SQLException {
        Fee fee = new Fee();
        fee.setId(rs.getLong("id"));
        fee.setStudentId(rs.getLong("student_id"));
        fee.setRoomId(rs.getObject("room_id", Long.class));
        fee.setAmount(rs.getBigDecimal("amount"));
        fee.setFeeType(rs.getString("fee_type"));
        fee.setStatus(rs.getString("status"));
        fee.setSemester(rs.getString("semester"));
        fee.setDescription(rs.getString("description"));
        fee.setDueDate(rs.getTimestamp("due_date") != null ? rs.getTimestamp("due_date").toLocalDateTime() : null);
        fee.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        fee.setPaidAt(rs.getTimestamp("paid_at") != null ? rs.getTimestamp("paid_at").toLocalDateTime() : null);
        fee.setStudentName(rs.getString("student_name"));
        fee.setStudentNo(rs.getString("student_no"));
        fee.setRoomNumber(rs.getString("room_number"));
        return fee;
    }
}
