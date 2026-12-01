package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.dao.CourseStudentDao;
import com.kmu.score.dao.StudentDao;
import com.kmu.score.entity.Course;
import com.kmu.score.entity.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * 学生信息：
 *   录入新学生（studentAdd / studentSave）：学号唯一，初始密码 123456（BCrypt），可以顺便加入自己的一门课程；
 *   修改学生信息（studentEdit / studentUpdate）：只能修改自己课程中的学生，学号改动时检查唯一。
 * 校验见 StudentAction-studentSave-validation.xml、StudentAction-studentUpdate-validation.xml。
 */
public class StudentAction extends BaseAction {

    /** 修改时为学生 id，录入新学生时为空 */
    private Integer studentId;
    /** 录入时：可选，加入的课程；修改时：从哪门课程进入（用于权限检查和返回） */
    private Integer courseId;
    private String studentNo;
    private String name;
    private String className;

    private Course course;
    private List<Course> courses;

    private final StudentDao studentDao = new StudentDao();

    /** 打开录入表单 */
    public String addInput() throws Exception {
        return INPUT;
    }

    /** 保存新学生 */
    public String add() throws Exception {
        if (courseId != null && getCourse() == null) {
            addActionError(getText("course.notOwned"));
            return "forbidden";
        }
        String no = studentNo.trim();
        if (studentDao.noExists(no, null)) {
            addFieldError("studentNo", getText("student.no.exists"));
            return INPUT;
        }
        int id = studentDao.insert(no, name.trim(), className.trim());
        addActionMessage(getText("student.added", new String[]{name.trim(), no, StudentDao.INIT_PASSWORD}));
        if (courseId != null) {
            new CourseStudentDao().add(courseId, id);
            return "enrolled";
        }
        return SUCCESS;
    }

    /** 打开修改表单：回显学生信息 */
    public String editInput() throws Exception {
        if (!checkEditable()) return "forbidden";
        Student s = studentDao.findById(studentId);
        studentNo = s.getStudentNo();
        name = s.getName();
        className = s.getClassName();
        return INPUT;
    }

    /** 保存修改 */
    public String update() throws Exception {
        if (!checkEditable()) return "forbidden";
        String no = studentNo.trim();
        if (studentDao.noExists(no, studentId)) {
            addFieldError("studentNo", getText("student.no.exists"));
            return INPUT;
        }
        studentDao.update(studentId, no, name.trim(), className.trim());
        addActionMessage(getText("student.updated", new String[]{name.trim()}));
        return SUCCESS;
    }

    /** 课程属于当前教师，并且学生在这门课程中 */
    private boolean checkEditable() throws SQLException {
        if (studentId == null || getCourse() == null || !new CourseStudentDao().isEnrolled(courseId, studentId)) {
            addActionError(getText("course.notOwned"));
            return false;
        }
        return true;
    }

    /** 当前课程（不属于当前教师时为 null） */
    public Course getCourse() throws SQLException {
        if (course == null && courseId != null && getLoginUser() != null) {
            course = new CourseDao().findOwned(courseId, getLoginUser().getId());
        }
        return course;
    }

    /** 我的课程（录入表单中“加入课程”下拉框） */
    public List<Course> getCourses() throws SQLException {
        if (courses == null && getLoginUser() != null) {
            courses = new CourseDao().findByTeacher(getLoginUser().getId());
        }
        return courses;
    }

    public List<String> getClassNames() throws SQLException {
        return studentDao.findClassNames();
    }

    public String getInitPassword() { return StudentDao.INIT_PASSWORD; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
