package com.kmu.score.dao;

import com.kmu.score.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 选课表 course_student：把学生加入课程 / 移出课程。唯一约束 uk_course_student 保证不会重复加入。 */
public class CourseStudentDao {

    /** 加入课程，已经在课程中时不重复加入；返回新加入的人数（0 或 1） */
    public int add(int courseId, int studentId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT IGNORE INTO course_student (course_id, student_id) VALUES (?, ?)")) {
            ps.setInt(1, courseId);
            ps.setInt(2, studentId);
            return ps.executeUpdate();
        }
    }

    /** 整班加入：把某班级还没选这门课的学生全部加入，返回新加入的人数 */
    public int addClass(int courseId, String className) throws SQLException {
        String sql = "INSERT IGNORE INTO course_student (course_id, student_id) "
                + "SELECT ?, id FROM student WHERE class_name = ? ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setString(2, className);
            return ps.executeUpdate();
        }
    }

    public boolean isEnrolled(int courseId, int studentId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM course_student WHERE course_id = ? AND student_id = ?")) {
            ps.setInt(1, courseId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** 移出课程（调用前需确认该学生在这门课还没有成绩） */
    public void remove(int courseId, int studentId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM course_student WHERE course_id = ? AND student_id = ?")) {
            ps.setInt(1, courseId);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }
}
