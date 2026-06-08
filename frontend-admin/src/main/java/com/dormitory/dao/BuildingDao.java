package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.Building;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 楼栋数据访问对象
 */
public class BuildingDao {

    private final Logger logger = LoggerFactory.getLogger(BuildingDao.class);

    public List<Building> findAll() {
        String sql = "SELECT * FROM building ORDER BY name";
        List<Building> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有楼栋失败", e);
            throw new RuntimeException("查询所有楼栋失败", e);
        }
        return list;
    }

    public Building findById(Long id) {
        String sql = "SELECT * FROM building WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询楼栋失败: {}", id, e);
            throw new RuntimeException("根据ID查询楼栋失败", e);
        }
        return null;
    }

    public void save(Building b) {
        String sql = "INSERT INTO building (name,floors,description) VALUES (?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setInt(2, b.getFloors());
            ps.setString(3, b.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存楼栋失败: {}", b.getName(), e);
            throw new RuntimeException("保存楼栋失败", e);
        }
    }

    public void update(Building b) {
        String sql = "UPDATE building SET name=?,floors=?,description=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getName());
            ps.setInt(2, b.getFloors());
            ps.setString(3, b.getDescription());
            ps.setLong(4, b.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新楼栋失败: {}", b.getId(), e);
            throw new RuntimeException("更新楼栋失败", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM building WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除楼栋失败: {}", id, e);
            throw new RuntimeException("删除楼栋失败", e);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM building";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("统计楼栋数量失败", e);
            throw new RuntimeException("统计楼栋数量失败", e);
        }
        return 0;
    }

    private Building mapRow(ResultSet rs) throws SQLException {
        Building building = new Building();
        building.setId(rs.getLong("id"));
        building.setName(rs.getString("name"));
        building.setFloors(rs.getInt("floors"));
        building.setDescription(rs.getString("description"));
        building.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        return building;
    }
}
