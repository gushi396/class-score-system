package com.kmu.score.entity;

import java.math.BigDecimal;

/** 课程 */
public class Course implements java.io.Serializable {

    private Integer id;
    private String name;
    private BigDecimal credit;
    private Integer teacherId;
    private String teacherName;
    /** 选课人数 */
    private int studentCount;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getCredit() { return credit; }
    public void setCredit(BigDecimal credit) { this.credit = credit; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public int getStudentCount() { return studentCount; }
    public void setStudentCount(int studentCount) { this.studentCount = studentCount; }

}
