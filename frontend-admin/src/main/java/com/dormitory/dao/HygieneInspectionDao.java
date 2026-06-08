package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.HygieneInspection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 卫生检查数据访问对象
 */
public class HygieneInspectionDao {

    private static final Logger logger = LoggerFactory.getLogger(HygieneInspectionDao.class);

    private static final String BASE_SELECT =
            "SELECT h.*, r.room_number, b.name as building_name, u.real_name as inspector_name " +
            "FROM hygiene_inspection h " +
            "LEFT JOIN room r ON h.room_id=r.id " +
            "LEFT JOIN building b ON r.building_id=b.id " +
            "LEFT JOIN sys_user u ON h.inspector_id=u.id";

    public List<HygieneInspection> findAll() {
        String sql = BASE_SELECT + " ORDER BY h.check_date DESC, h.created_at DESC";
        List<HygieneInspection> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有卫生检查记录失败", e);
            throw new RuntimeException("查询所有卫生检查记录失败", e);
        }
        return list;
    }

    public List<HygieneInspection> findByRoomId(Long roomId) {
        String sql = BASE_SELECT + " WHERE h.room_id=? ORDER BY h.check_date DESC";
        List<HygieneInspection> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据房间ID查询卫生检查失败: {}", roomId, e);
            throw new RuntimeException("根据房间ID查询卫生检查失败", e);
        }
        return list;
    }

    public HygieneInspection findById(Long id) {
        String sql = BASE_SELECT + " WHERE h.id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询卫生检查失败: {}", id, e);
            throw new RuntimeException("根据ID查询卫生检查失败", e);
        }
        return null;
    }

    public void save(HygieneInspection h) {
        String sql = "INSERT INTO hygiene_inspection (room_id,inspector_id,check_date,score,cleanliness,tidiness,ventilation,safety,remark) " +
                     "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, h.getRoomId());
            ps.setLong(2, h.getInspectorId());
            ps.setDate(3, Date.valueOf(h.getCheckDate()));
            ps.setInt(4, h.getScore());
            ps.setObject(5, h.getCleanliness());
            ps.setObject(6, h.getTidiness());
            ps.setObject(7, h.getVentilation());
            ps.setObject(8, h.getSafety());
            ps.setString(9, h.getRemark());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存卫生检查记录失败", e);
            throw new RuntimeException("保存卫生检查记录失败", e);
        }
    }

    public void update(HygieneInspection h) {
        String sql = "UPDATE hygiene_inspection SET room_id=?,inspector_id=?,check_date=?,score=?,cleanliness=?,tidiness=?,ventilation=?,safety=?,remark=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, h.getRoomId());
            ps.setLong(2, h.getInspectorId());
            ps.setDate(3, Date.valueOf(h.getCheckDate()));
            ps.setInt(4, h.getScore());
            ps.setObject(5, h.getCleanliness());
            ps.setObject(6, h.getTidiness());
            ps.setObject(7, h.getVentilation());
            ps.setObject(8, h.getSafety());
            ps.setString(9, h.getRemark());
            ps.setLong(10, h.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新卫生检查记录失败: {}", h.getId(), e);
            throw new RuntimeException("更新卫生检查记录失败", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM hygiene_inspection WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除卫生检查记录失败: {}", id, e);
            throw new RuntimeException("删除卫生检查记录失败", e);
        }
    }

    private HygieneInspection mapRow(ResultSet rs) throws SQLException {
        HygieneInspection h = new HygieneInspection();
        h.setId(rs.getLong("id"));
        h.setRoomId(rs.getLong("room_id"));
        h.setInspectorId(rs.getLong("inspector_id"));
        h.setCheckDate(rs.getDate("check_date") != null ? rs.getDate("check_date").toLocalDate() : null);
        h.setScore(rs.getInt("score"));
        h.setCleanliness(rs.getObject("cleanliness", Integer.class));
        h.setTidiness(rs.getObject("tidiness", Integer.class));
        h.setVentilation(rs.getObject("ventilation", Integer.class));
        h.setSafety(rs.getObject("safety", Integer.class));
        h.setRemark(rs.getString("remark"));
        h.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        h.setRoomNumber(rs.getString("room_number"));
        h.setBuildingName(rs.getString("building_name"));
        h.setInspectorName(rs.getString("inspector_name"));
        return h;
    }
}
