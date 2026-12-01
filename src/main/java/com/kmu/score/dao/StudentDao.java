package com.kmu.score.dao;

import com.kmu.score.entity.Student;
import com.kmu.score.util.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** 学生信息：录入新学生、修改学生信息、查询还没选某门课的学生 */
public class StudentDao {

    /** 新学生的初始密码 */
    public static final String INIT_PASSWORD = "123456";

    private static final String BASE = "SELECT id, student_no, name, class_name FROM student ";

    public Student findById(int id) throws SQLException {
        return one(BASE + "WHERE id = ?", String.valueOf(id));
    }

    public Student findByNo(String studentNo) throws SQLException {
        return one(BASE + "WHERE student_no = ?", studentNo);
    }

    /** 学号是否已被其他学生使用（excludeId 为当前学生 id，添加时传 null） */
    public boolean noExists(String studentNo, Integer excludeId) throws SQLException {
        Student s = findByNo(studentNo);
        return s != null && !s.getId().equals(excludeId);
    }

    /** 录入新学生，密码为 BCrypt 加密后的初始密码，返回新学生 id */
    public int insert(String studentNo, String name, String className) throws SQLException {
        String sql = "INSERT INTO student (student_no, password_hash, name, class_name) VALUES (?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, studentNo);
            ps.setString(2, BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt()));
            ps.setString(3, name);
            ps.setString(4, className);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** 修改学号、姓名、班级 */
    public void update(int id, String studentNo, String name, String className) throws SQLException {
        String sql = "UPDATE student SET student_no = ?, name = ?, class_name = ? WHERE id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            ps.setString(2, name);
            ps.setString(3, className);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    /** 全部班级名称（用于筛选和“整班加入”） */
    public List<String> findClassNames() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT DISTINCT class_name FROM student ORDER BY class_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    /** 还没有选这门课的学生，className 不为空时只查该班级 */
    public List<Student> findNotInCourse(int courseId, String className) throws SQLException {
        boolean byClass = className != null && !className.isEmpty();
        String sql = BASE + "WHERE id NOT IN (SELECT student_id FROM course_student WHERE course_id = ?) "
                + (byClass ? "AND class_name = ? " : "") + "ORDER BY student_no";
        List<Student> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            if (byClass) ps.setString(2, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Student one(String sql, String param) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setName(rs.getString("name"));
        s.setClassName(rs.getString("class_name"));
        return s;
    }
}
