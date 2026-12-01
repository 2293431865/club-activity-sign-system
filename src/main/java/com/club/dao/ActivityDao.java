package com.club.dao;

import com.club.db.DBUtil;
import com.club.model.Activity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ActivityDao {

    public List<Activity> list() {
        List<Activity> list = new ArrayList<>();
        String sql = "SELECT * FROM activities ORDER BY id";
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

    public Activity findById(int id) {
        String sql = "SELECT * FROM activities WHERE id=?";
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

    /** 新增活动，返回生成的自增 id；失败返回 -1 */
    public int insert(Activity a) {
        String sql = "INSERT INTO activities(name,description,location,start_time,end_time,registration_deadline,capacity,status,organizer) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getDescription());
            ps.setString(3, a.getLocation());
            ps.setString(4, a.getStartTime());
            ps.setString(5, a.getEndTime());
            ps.setString(6, a.getRegistrationDeadline());
            ps.setInt(7, a.getCapacity());
            ps.setString(8, a.getStatus());
            ps.setString(9, a.getOrganizer());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** 更新活动全部字段 */
    public void update(Activity a) {
        String sql = "UPDATE activities SET name=?,description=?,location=?,start_time=?,end_time=?,registration_deadline=?,capacity=?,status=?,organizer=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getName());
            ps.setString(2, a.getDescription());
            ps.setString(3, a.getLocation());
            ps.setString(4, a.getStartTime());
            ps.setString(5, a.getEndTime());
            ps.setString(6, a.getRegistrationDeadline());
            ps.setInt(7, a.getCapacity());
            ps.setString(8, a.getStatus());
            ps.setString(9, a.getOrganizer());
            ps.setInt(10, a.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM activities WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Activity map(ResultSet rs) throws SQLException {
        Activity a = new Activity();
        a.setId(rs.getInt("id"));
        a.setName(rs.getString("name"));
        a.setDescription(rs.getString("description"));
        a.setLocation(rs.getString("location"));
        a.setStartTime(rs.getString("start_time"));
        a.setEndTime(rs.getString("end_time"));
        a.setRegistrationDeadline(rs.getString("registration_deadline"));
        a.setCapacity(rs.getInt("capacity"));
        a.setStatus(rs.getString("status"));
        a.setOrganizer(rs.getString("organizer"));
        return a;
    }
}
