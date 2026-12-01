package com.club.dao;

import com.club.db.DBUtil;
import com.club.model.Registration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDao {

    public List<Registration> list() {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT * FROM registrations ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** 按主键查询报名记录，不存在返回 null */
    public Registration findById(int id) {
        String sql = "SELECT * FROM registrations WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** 统计某活动已通过（approved）的报名人数，用于名额校验 */
    public int countApproved(int activityId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE activity_id=? AND status='approved'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** 判断某学生是否已报名某活动（未取消） */
    public boolean existsActive(int activityId, String studentId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE activity_id=? AND student_id=? AND status<>'cancelled'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            ps.setString(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 新增报名，返回自增 id；失败返回 -1 */
    public int insert(Registration r) {
        String sql = "INSERT INTO registrations(activity_id,student_name,student_id,college,phone,status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getActivityId());
            ps.setString(2, r.getStudentName());
            ps.setString(3, r.getStudentId());
            ps.setString(4, r.getCollege());
            ps.setString(5, r.getPhone());
            ps.setString(6, r.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** 取消报名 */
    public void cancel(int id) {
        updateStatus(id, "cancelled");
    }

    /** 删除某活动下全部报名（物理删除，配合删除活动） */
    public void deleteByActivity(int activityId) {
        String sql = "DELETE FROM registrations WHERE activity_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** 更新状态：approved / pending / cancelled */
    public void updateStatus(int id, String status) {
        String sql = "UPDATE registrations SET status=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Registration map(ResultSet rs) throws SQLException {
        Registration r = new Registration();
        r.setId(rs.getInt("id"));
        r.setActivityId(rs.getInt("activity_id"));
        r.setStudentName(rs.getString("student_name"));
        r.setStudentId(rs.getString("student_id"));
        r.setCollege(rs.getString("college"));
        r.setPhone(rs.getString("phone"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getString("created_at"));
        return r;
    }
}
