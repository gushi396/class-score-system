package com.kmu.score.entity;

/** 学生（不含密码） */
public class Student implements java.io.Serializable {

    private Integer id;
    private String studentNo;
    private String name;
    private String className;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

}
