package com.kmu.score.dao;

import com.kmu.score.entity.Course;
import com.kmu.score.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDao {

    private static final String BASE = "SELECT c.id, c.name, c.credit, c.teacher_id, t.name AS teacher_name "
            + "FROM course c JOIN teacher t ON t.id = c.teacher_id ";

    /** 某教师任教的课程 */
    public List<Course> findByTeacher(int teacherId) throws SQLException {
        List<Course> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(BASE + "WHERE c.teacher_id = ? ORDER BY c.id")) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** 查询课程，同时校验是否属于该教师；不属于返回 null（教师只能操作自己的课程） */
    public Course findOwned(int courseId, int teacherId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(BASE + "WHERE c.id = ? AND c.teacher_id = ?")) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Course co = new Course();
        co.setId(rs.getInt("id"));
        co.setName(rs.getString("name"));
        co.setCredit(rs.getBigDecimal("credit"));
        co.setTeacherId(rs.getInt("teacher_id"));
        co.setTeacherName(rs.getString("teacher_name"));
        return co;
    }
}
