package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.NightCheck;
import com.dormitory.entity.NightCheckDetail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 查寝记录数据访问对象
 */
public class NightCheckDao {

    private static final Logger logger = LoggerFactory.getLogger(NightCheckDao.class);

    private static final String BASE_SELECT =
            "SELECT nc.*, b.name as building_name, u.real_name as checker_name " +
            "FROM night_check nc " +
            "LEFT JOIN building b ON nc.building_id=b.id " +
            "LEFT JOIN sys_user u ON nc.checker_id=u.id";

    public List<NightCheck> findAll() {
        String sql = BASE_SELECT + " ORDER BY nc.check_date DESC, nc.created_at DESC";
        List<NightCheck> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有查寝记录失败", e);
            throw new RuntimeException("查询所有查寝记录失败", e);
        }
        return list;
    }

    public NightCheck findById(Long id) {
        String sql = BASE_SELECT + " WHERE nc.id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询查寝记录失败: {}", id, e);
            throw new RuntimeException("根据ID查询查寝记录失败", e);
        }
        return null;
    }

    /**
     * 保存查寝记录，返回生成的主键ID
     */
    public Long save(NightCheck nc) {
        String sql = "INSERT INTO night_check (building_id,check_date,checker_id,remark) VALUES (?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, nc.getBuildingId());
            ps.setDate(2, Date.valueOf(nc.getCheckDate()));
            ps.setLong(3, nc.getCheckerId());
            ps.setString(4, nc.getRemark());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("保存查寝记录失败", e);
            throw new RuntimeException("保存查寝记录失败", e);
        }
        return null;
    }

    /**
     * 批量保存查寝明细
     */
    public void saveDetails(List<NightCheckDetail> details) {
        String sql = "INSERT INTO night_check_detail (night_check_id,room_id,student_id,status,remark) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (NightCheckDetail d : details) {
                ps.setLong(1, d.getNightCheckId());
                ps.setLong(2, d.getRoomId());
                ps.setLong(3, d.getStudentId());
                ps.setString(4, d.getStatus());
                ps.setString(5, d.getRemark());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            logger.error("批量保存查寝明细失败", e);
            throw new RuntimeException("批量保存查寝明细失败", e);
        }
    }

    /**
     * 根据查寝ID查询明细
     */
    public List<NightCheckDetail> findDetailsByCheckId(Long checkId) {
        String sql = "SELECT d.*, r.room_number, s.name as student_name " +
                     "FROM night_check_detail d " +
                     "LEFT JOIN room r ON d.room_id=r.id " +
                     "LEFT JOIN student s ON d.student_id=s.id " +
                     "WHERE d.night_check_id=? ORDER BY r.room_number, s.name";
        List<NightCheckDetail> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, checkId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDetailRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询查寝明细失败, 查寝ID: {}", checkId, e);
            throw new RuntimeException("查询查寝明细失败", e);
        }
        return list;
    }

    /**
     * 统计缺寝人数
     */
    public int countAbsentByCheckId(Long checkId) {
        String sql = "SELECT COUNT(*) FROM night_check_detail WHERE night_check_id=? AND status='ABSENT'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, checkId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("统计缺寝人数失败, 查寝ID: {}", checkId, e);
            throw new RuntimeException("统计缺寝人数失败", e);
        }
        return 0;
    }

    private NightCheck mapRow(ResultSet rs) throws SQLException {
        NightCheck nc = new NightCheck();
        nc.setId(rs.getLong("id"));
        nc.setBuildingId(rs.getLong("building_id"));
        nc.setCheckDate(rs.getDate("check_date") != null ? rs.getDate("check_date").toLocalDate() : null);
        nc.setCheckerId(rs.getLong("checker_id"));
        nc.setRemark(rs.getString("remark"));
        nc.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        nc.setBuildingName(rs.getString("building_name"));
        nc.setCheckerName(rs.getString("checker_name"));
        return nc;
    }

    private NightCheckDetail mapDetailRow(ResultSet rs) throws SQLException {
        NightCheckDetail d = new NightCheckDetail();
        d.setId(rs.getLong("id"));
        d.setNightCheckId(rs.getLong("night_check_id"));
        d.setRoomId(rs.getLong("room_id"));
        d.setStudentId(rs.getLong("student_id"));
        d.setStatus(rs.getString("status"));
        d.setRemark(rs.getString("remark"));
        d.setRoomNumber(rs.getString("room_number"));
        d.setStudentName(rs.getString("student_name"));
        return d;
    }
}
