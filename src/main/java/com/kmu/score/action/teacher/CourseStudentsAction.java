package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.dao.StudentDao;
import com.kmu.score.entity.Course;
import com.kmu.score.entity.ScoreRow;
import com.kmu.score.entity.Student;

import java.util.List;

/** 课程学生管理页：已选课学生 + 可加入的学生（可按班级筛选） */
public class CourseStudentsAction extends BaseAction {

    private Integer courseId;
    /** 按班级筛选可加入的学生，空表示全部 */
    private String className;

    private Course course;
    private List<ScoreRow> rows;
    private List<Student> candidates;
    private List<String> classNames;

    @Override
    public String execute() throws Exception {
        course = courseId == null ? null : new CourseDao().findOwned(courseId, getLoginUser().getId());
        if (course == null) {
            addActionError(getText("course.notOwned"));
            return "forbidden";
        }
        StudentDao studentDao = new StudentDao();
        rows = new ScoreDao().findByCourse(courseId);
        candidates = studentDao.findNotInCourse(courseId, className);
        classNames = studentDao.findClassNames();
        return SUCCESS;
    }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public Course getCourse() { return course; }
    public List<ScoreRow> getRows() { return rows; }
    public List<Student> getCandidates() { return candidates; }
    public List<String> getClassNames() { return classNames; }
}
