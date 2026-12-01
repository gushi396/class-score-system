package com.kmu.score.entity;

/** 登录用户（保存在 session 中），role 为 TEACHER 或 STUDENT */
public class LoginUser implements java.io.Serializable {

    private Integer id;
    private String role;
    private String username;
    private String name;
    private String className;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public boolean isTeacher() { return "TEACHER".equals(role); }
    public boolean isStudent() { return "STUDENT".equals(role); }
}
