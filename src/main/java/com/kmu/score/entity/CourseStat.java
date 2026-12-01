package com.kmu.score.entity;

/** 单门课程的成绩统计：平均分、最高分、最低分、及格率（>=60） */
public class CourseStat implements java.io.Serializable {

    private Integer courseId;
    private String courseName;
    private String teacherName;
    /** 班级学生总数 */
    private int studentCount;
    /** 已录入成绩人数 */
    private int scoredCount;
    private Double avg;
    private Double max;
    private Double min;
    /** 及格人数（>=60） */
    private int passCount;

    /** 及格率（百分比），按已录入人数计算；没有成绩时返回 null */
    public Double getPassRate() {
        return scoredCount == 0 ? null : passCount * 100.0 / scoredCount;
    }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }
    public int getStudentCount() { return studentCount; }
    public void setStudentCount(int studentCount) { this.studentCount = studentCount; }
    public int getScoredCount() { return scoredCount; }
    public void setScoredCount(int scoredCount) { this.scoredCount = scoredCount; }
    public Double getAvg() { return avg; }
    public void setAvg(Double avg) { this.avg = avg; }
    public Double getMax() { return max; }
    public void setMax(Double max) { this.max = max; }
    public Double getMin() { return min; }
    public void setMin(Double min) { this.min = min; }
    public int getPassCount() { return passCount; }
    public void setPassCount(int passCount) { this.passCount = passCount; }
}
