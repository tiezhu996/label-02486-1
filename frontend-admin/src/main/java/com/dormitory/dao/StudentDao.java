package com.dormitory.dao;

import com.dormitory.config.DatabaseConfig;
import com.dormitory.entity.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问对象
 */
public class StudentDao {

    private final Logger logger = LoggerFactory.getLogger(StudentDao.class);

    private static final String BASE_SELECT =
            "SELECT s.*, r.room_number, b.name as building_name " +
            "FROM student s " +
            "LEFT JOIN room r ON s.room_id=r.id " +
            "LEFT JOIN building b ON r.building_id=b.id";

    public List<Student> findAll() {
        String sql = BASE_SELECT + " ORDER BY s.created_at DESC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有学生失败", e);
            throw new RuntimeException("查询所有学生失败", e);
        }
        return list;
    }

    public List<Student> search(String keyword) {
        String sql = BASE_SELECT + " WHERE s.name LIKE ? OR s.student_no LIKE ? OR s.phone LIKE ? ORDER BY s.created_at DESC";
        List<Student> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("搜索学生失败: {}", keyword, e);
            throw new RuntimeException("搜索学生失败", e);
        }
        return list;
    }

    public Student findById(Long id) {
        String sql = BASE_SELECT + " WHERE s.id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID查询学生失败: {}", id, e);
            throw new RuntimeException("根据ID查询学生失败", e);
        }
        return null;
    }

    public Student findByUserId(Long userId) {
        String sql = BASE_SELECT + " WHERE s.user_id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("根据用户ID查询学生失败: {}", userId, e);
            throw new RuntimeException("根据用户ID查询学生失败", e);
        }
        return null;
    }

    public void save(Student s) {
        String sql = "INSERT INTO student (user_id,student_no,name,gender,grade,major,class_name,phone,room_id,check_in_date) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, s.getUserId());
            ps.setString(2, s.getStudentNo());
            ps.setString(3, s.getName());
            ps.setString(4, s.getGender());
            ps.setString(5, s.getGrade());
            ps.setString(6, s.getMajor());
            ps.setString(7, s.getClassName());
            ps.setString(8, s.getPhone());
            ps.setObject(9, s.getRoomId());
            ps.setObject(10, s.getCheckInDate() != null ? Date.valueOf(s.getCheckInDate()) : null);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("保存学生失败: {}", s.getName(), e);
            throw new RuntimeException("保存学生失败", e);
        }
    }

    public void update(Student s) {
        String sql = "UPDATE student SET student_no=?,name=?,gender=?,grade=?,major=?,class_name=?,phone=?,room_id=?,check_in_date=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getGender());
            ps.setString(4, s.getGrade());
            ps.setString(5, s.getMajor());
            ps.setString(6, s.getClassName());
            ps.setString(7, s.getPhone());
            ps.setObject(8, s.getRoomId());
            ps.setObject(9, s.getCheckInDate() != null ? Date.valueOf(s.getCheckInDate()) : null);
            ps.setLong(10, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新学生失败: {}", s.getId(), e);
            throw new RuntimeException("更新学生失败", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM student WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除学生失败: {}", id, e);
            throw new RuntimeException("删除学生失败", e);
        }
    }

    public void updateRoomId(Long studentId, Long roomId) {
        String sql = "UPDATE student SET room_id=? WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, roomId);
            ps.setLong(2, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新学生房间失败: studentId={}, roomId={}", studentId, roomId, e);
            throw new RuntimeException("更新学生房间失败", e);
        }
    }

    public List<Student> findByRoomId(Long roomId) {
        String sql = BASE_SELECT + " WHERE s.room_id=?";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据房间ID查询学生失败: {}", roomId, e);
            throw new RuntimeException("根据房间ID查询学生失败", e);
        }
        return list;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM student";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("统计学生数量失败", e);
            throw new RuntimeException("统计学生数量失败", e);
        }
        return 0;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getLong("id"));
        student.setUserId(rs.getObject("user_id", Long.class));
        student.setStudentNo(rs.getString("student_no"));
        student.setName(rs.getString("name"));
        student.setGender(rs.getString("gender"));
        student.setGrade(rs.getString("grade"));
        student.setMajor(rs.getString("major"));
        student.setClassName(rs.getString("class_name"));
        student.setPhone(rs.getString("phone"));
        student.setRoomId(rs.getObject("room_id", Long.class));
        student.setCheckInDate(rs.getDate("check_in_date") != null ? rs.getDate("check_in_date").toLocalDate() : null);
        student.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        student.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        student.setRoomNumber(rs.getString("room_number"));
        student.setBuildingName(rs.getString("building_name"));
        return student;
    }
}
