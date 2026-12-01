package com.club.dao;

import com.club.db.DBUtil;
import com.club.model.CheckIn;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CheckInDao {

    public List<CheckIn> list() {
        List<CheckIn> list = new ArrayList<>();
        String sql = "SELECT * FROM checkins ORDER BY id";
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

    /** 判断某学生是否已签到某活动 */
    public boolean exists(int activityId, String studentId) {
        String sql = "SELECT COUNT(*) FROM checkins WHERE activity_id=? AND student_id=?";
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

    /** 新增签到，返回自增 id；失败返回 -1 */
    public int insert(CheckIn c) {
        String sql = "INSERT INTO checkins(activity_id,registration_id,student_name,student_id) VALUES(?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getActivityId());
            ps.setInt(2, c.getRegistrationId());
            ps.setString(3, c.getStudentName());
            ps.setString(4, c.getStudentId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** 判断某条报名记录是否已经签到 */
    public boolean existsByRegistration(int registrationId) {
        String sql = "SELECT COUNT(*) FROM checkins WHERE registration_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** 删除某活动下全部签到（配合删除活动） */
    public void deleteByActivity(int activityId) {
        String sql = "DELETE FROM checkins WHERE activity_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private CheckIn map(ResultSet rs) throws SQLException {
        CheckIn c = new CheckIn();
        c.setId(rs.getInt("id"));
        c.setActivityId(rs.getInt("activity_id"));
        c.setRegistrationId(rs.getInt("registration_id"));
        c.setStudentName(rs.getString("student_name"));
        c.setStudentId(rs.getString("student_id"));
        c.setCheckinTime(rs.getString("checkin_time"));
        return c;
    }
}
