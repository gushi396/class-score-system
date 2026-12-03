package com.kmu.score.dao;

import com.kmu.score.entity.LoginUser;
import com.kmu.score.util.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 登录校验：教师查 teacher 表，学生查 student 表（学号登录），密码用 BCrypt 比对 */
public class UserDao {

    /** 账号密码正确返回登录用户，否则返回 null */
    public LoginUser login(String role, String username, String password) throws SQLException {
        boolean teacher = "TEACHER".equals(role);
        String sql = teacher
                ? "SELECT id, username, password_hash, name, NULL AS class_name FROM teacher WHERE username = ?"
                : "SELECT id, student_no AS username, password_hash, name, class_name FROM student WHERE student_no = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String hash = rs.getString("password_hash");
                if (hash == null || !BCrypt.checkpw(password, hash)) return null;


                LoginUser u = new LoginUser();
                u.setId(rs.getInt("id"));
                u.setRole(teacher ? "TEACHER" : "STUDENT");
                u.setUsername(rs.getString("username"));
                u.setName(rs.getString("name"));
                u.setClassName(rs.getString("class_name"));
                return u;
            }
        }
    }
}
