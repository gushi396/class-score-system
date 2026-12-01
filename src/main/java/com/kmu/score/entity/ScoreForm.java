package com.kmu.score.entity;

/** 录入/修改成绩表单（ModelDriven 的模型对象） */
public class ScoreForm implements java.io.Serializable {

    private Integer studentId;
    private Integer courseId;
    private Double score;

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

}
