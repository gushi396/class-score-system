package com.kmu.score.dao;

import com.kmu.score.entity.CourseStat;
import com.kmu.score.entity.ScoreRow;
import com.kmu.score.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScoreDao {

    /** 某门课程的选课学生及成绩（LEFT JOIN：未录入的学生 score 为 null） */
    public List<ScoreRow> findByCourse(int courseId) throws SQLException {
        String sql = "SELECT st.id AS student_id, st.student_no, st.name AS student_name, st.class_name, "
                + "c.id AS course_id, c.name AS course_name, c.credit, t.name AS teacher_name, sc.score, sc.updated_at "
                + "FROM course c JOIN teacher t ON t.id = c.teacher_id "
                + "JOIN course_student cs ON cs.course_id = c.id JOIN student st ON st.id = cs.student_id "
                + "LEFT JOIN score sc ON sc.student_id = st.id AND sc.course_id = c.id "
                + "WHERE c.id = ? ORDER BY st.student_no";
        return query(sql, courseId);
    }

    /** 某学生所选课程的成绩（未录入的课程 score 为 null） */
    public List<ScoreRow> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT st.id AS student_id, st.student_no, st.name AS student_name, st.class_name, "
                + "c.id AS course_id, c.name AS course_name, c.credit, t.name AS teacher_name, sc.score, sc.updated_at "
                + "FROM student st JOIN course_student cs ON cs.student_id = st.id "
                + "JOIN course c ON c.id = cs.course_id JOIN teacher t ON t.id = c.teacher_id "
                + "LEFT JOIN score sc ON sc.student_id = st.id AND sc.course_id = c.id "
                + "WHERE st.id = ? ORDER BY c.id";
        return query(sql, studentId);
    }

    /** 单个学生单门课程的成绩行（学生不存在或没有选这门课时返回 null） */
    public ScoreRow findOne(int studentId, int courseId) throws SQLException {
        for (ScoreRow r : findByStudent(studentId)) {
            if (r.getCourseId() == courseId) return r;
        }
        return null;
    }

    /**
     * 录入或修改成绩。score 表有 (student_id, course_id) 唯一约束，
     * 用 INSERT ... ON DUPLICATE KEY UPDATE 保证“一个学生一门课只有一条成绩”。
     */
    public void saveOrUpdate(int studentId, int courseId, double score) throws SQLException {
        String sql = "INSERT INTO score (student_id, course_id, score) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE score = VALUES(score)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setBigDecimal(3, BigDecimal.valueOf(score));
            ps.executeUpdate();
        }
    }

    /** 某教师所有课程的统计：平均分 / 最高 / 最低 / 及格人数 */
    public List<CourseStat> statsByTeacher(int teacherId) throws SQLException {
        String sql = "SELECT c.id, c.name, t.name AS teacher_name, "
                + "(SELECT COUNT(*) FROM course_student cs WHERE cs.course_id = c.id) AS student_count, "
                + "COUNT(sc.score) AS scored, AVG(sc.score) AS avg_s, MAX(sc.score) AS max_s, MIN(sc.score) AS min_s, "
                + "SUM(CASE WHEN sc.score >= 60 THEN 1 ELSE 0 END) AS pass_count "
                + "FROM course c JOIN teacher t ON t.id = c.teacher_id "
                + "LEFT JOIN score sc ON sc.course_id = c.id "
                + "WHERE c.teacher_id = ? GROUP BY c.id, c.name, t.name ORDER BY c.id";
        List<CourseStat> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CourseStat s = new CourseStat();
                    s.setCourseId(rs.getInt("id"));
                    s.setCourseName(rs.getString("name"));
                    s.setTeacherName(rs.getString("teacher_name"));
                    s.setStudentCount(rs.getInt("student_count"));
                    s.setScoredCount(rs.getInt("scored"));
                    s.setAvg(toDouble(rs.getBigDecimal("avg_s")));
                    s.setMax(toDouble(rs.getBigDecimal("max_s")));
                    s.setMin(toDouble(rs.getBigDecimal("min_s")));
                    s.setPassCount(rs.getInt("pass_count"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    /** 学生在这门课是否已有成绩（有成绩时不允许移出课程） */
    public boolean hasScore(int studentId, int courseId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM score WHERE student_id = ? AND course_id = ?")) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static Double toDouble(BigDecimal b) {
        return b == null ? null : b.doubleValue();
    }

    private List<ScoreRow> query(String sql, int param) throws SQLException {
        List<ScoreRow> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScoreRow r = new ScoreRow();
                    r.setStudentId(rs.getInt("student_id"));
                    r.setStudentNo(rs.getString("student_no"));
                    r.setStudentName(rs.getString("student_name"));
                    r.setClassName(rs.getString("class_name"));
                    r.setCourseId(rs.getInt("course_id"));
                    r.setCourseName(rs.getString("course_name"));
                    r.setCredit(rs.getBigDecimal("credit"));
                    r.setTeacherName(rs.getString("teacher_name"));
                    r.setScore(rs.getBigDecimal("score"));
                    r.setUpdatedAt(rs.getTimestamp("updated_at"));
                    list.add(r);
                }
            }
        }
        return list;
    }
}
