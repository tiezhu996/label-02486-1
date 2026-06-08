package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 房间数据访问对象
 */
public class RoomDao {

    private static final Logger logger = LoggerFactory.getLogger(RoomDao.class);

    private static final String BASE_SELECT =
            "SELECT r.*, b.name as building_name " +
            "FROM room r " +
            "LEFT JOIN building b ON r.building_id=b.id";

    public List<Room> findAll() {
        String sql = BASE_SELECT + " ORDER BY b.name, r.room_number";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有房间失败", e);
        }
        return list;
    }

    public List<Room> findByBuildingId(Long buildingId) {
        String sql = BASE_SELECT + " WHERE r.building_id=? ORDER BY r.room_number";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, buildingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据楼栋ID查询房间失败: {}", buildingId, e);
        }
        return list;
    }

    public List<Room> findAvailable() {
        String sql = BASE_SELECT + " WHERE r.status='AVAILABLE' AND r.current_count < r.capacity ORDER BY b.name, r.room_number";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询可用房间失败", e);
        }
        return list;
    }

    public Room findById(Long id) {
        String sql = BASE_SELECT + " WHERE r.id=?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询房间失败: {}", id, e);
        }
        return null;
    }

    public boolean save(Room r) {
        String sql = "INSERT INTO room (building_id,floor,room_number,capacity,current_count,status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, r.getBuildingId());
            ps.setInt(2, r.getFloor());
            ps.setString(3, r.getRoomNumber());
            ps.setInt(4, r.getCapacity());
            ps.setInt(5, r.getCurrentCount());
            ps.setString(6, r.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("保存房间失败: {}", r.getRoomNumber(), e);
        }
        return false;
    }

    public boolean update(Room r) {
        String sql = "UPDATE room SET building_id=?,floor=?,room_number=?,capacity=?,current_count=?,status=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, r.getBuildingId());
            ps.setInt(2, r.getFloor());
            ps.setString(3, r.getRoomNumber());
            ps.setInt(4, r.getCapacity());
            ps.setInt(5, r.getCurrentCount());
            ps.setString(6, r.getStatus());
            ps.setLong(7, r.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("更新房间失败: {}", r.getId(), e);
        }
        return false;
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM room WHERE id=?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("删除房间失败: {}", id, e);
        }
        return false;
    }

    public boolean incrementCount(Long roomId) {
        String sql = "UPDATE room SET current_count=current_count+1 WHERE id=? AND current_count<capacity";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                // 检查是否已满，如果已满则更新状态为FULL
                String checkSql = "UPDATE room SET status='FULL' WHERE id=? AND current_count>=capacity";
                try (PreparedStatement ps2 = conn.prepareStatement(checkSql)) {
                    ps2.setLong(1, roomId);
                    ps2.executeUpdate();
                }
                return true;
            }
        } catch (SQLException e) {
            logger.error("增加房间入住人数失败: {}", roomId, e);
        }
        return false;
    }

    public boolean decrementCount(Long roomId) {
        String sql = "UPDATE room SET current_count=current_count-1, status='AVAILABLE' WHERE id=? AND current_count>0";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("减少房间入住人数失败: {}", roomId, e);
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM room";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("统计房间数量失败", e);
        }
        return 0;
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getLong("id"));
        room.setBuildingId(rs.getLong("building_id"));
        room.setFloor(rs.getInt("floor"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setCapacity(rs.getInt("capacity"));
        room.setCurrentCount(rs.getInt("current_count"));
        room.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            room.setCreatedAt(createdAt.toLocalDateTime());
        }

        room.setBuildingName(rs.getString("building_name"));

        return room;
    }
}
