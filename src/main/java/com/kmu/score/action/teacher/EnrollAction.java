package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.dao.CourseStudentDao;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.dao.StudentDao;
import com.kmu.score.entity.Course;
import com.kmu.score.entity.Student;

import java.util.List;

/**
 * 给课程加入 / 移出学生（只能操作自己任教的课程）。
 *   add      勾选的学生 + 按学号添加
 *   addClass 整班加入
 *   remove   移出课程；该学生在这门课已有成绩时不允许移出
 * 操作完成后重定向回学生管理页，提示信息由 store 拦截器带过去。
 */
public class EnrollAction extends BaseAction {

    private Integer courseId;
    private List<Integer> studentIds;
    private String studentNo;
    private String className;
    private Integer studentId;

    private final CourseStudentDao csDao = new CourseStudentDao();

    public String add() throws Exception {
        if (!owned()) return "forbidden";
        int n = 0;
        if (studentIds != null) {
            for (Integer id : studentIds) {
                if (id != null && new StudentDao().findById(id) != null) n += csDao.add(courseId, id);
            }
        }
        String no = studentNo == null ? "" : studentNo.trim();
        if (!no.isEmpty()) {
            Student s = new StudentDao().findByNo(no);
            if (s == null) {
                addActionError(getText("enroll.noNotFound", new String[]{no}));
            } else if (csDao.add(courseId, s.getId()) == 1) {
                n++;
            } else {
                addActionError(getText("enroll.already", new String[]{no}));
            }
        }
        if (n == 0 && !hasActionErrors()) {
            addActionError(getText("enroll.noneSelected"));
        }
        if (n > 0) addActionMessage(getText("enroll.added", new String[]{String.valueOf(n)}));
        return SUCCESS;
    }

    public String addClass() throws Exception {
        if (!owned()) return "forbidden";
        if (className == null || className.isEmpty()) {
            addActionError(getText("enroll.classRequired"));
            return SUCCESS;
        }
        int n = csDao.addClass(courseId, className);
        addActionMessage(getText("enroll.classAdded", new String[]{className, String.valueOf(n)}));
        return SUCCESS;
    }

    public String remove() throws Exception {
        if (!owned()) return "forbidden";
        if (studentId == null || !csDao.isEnrolled(courseId, studentId)) {
            addActionError(getText("student.notFound"));
            return SUCCESS;
        }
        Student s = new StudentDao().findById(studentId);
        if (new ScoreDao().hasScore(studentId, courseId)) {
            addActionError(getText("enroll.hasScore", new String[]{s.getName()}));
            return SUCCESS;
        }
        csDao.remove(courseId, studentId);
        addActionMessage(getText("enroll.removed", new String[]{s.getName()}));
        return SUCCESS;
    }

    /** 课程是否属于当前教师 */
    private boolean owned() throws Exception {
        Course c = courseId == null ? null : new CourseDao().findOwned(courseId, getLoginUser().getId());
        if (c == null) {
            addActionError(getText("course.notOwned"));
            return false;
        }
        return true;
    }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public List<Integer> getStudentIds() { return studentIds; }
    public void setStudentIds(List<Integer> studentIds) { this.studentIds = studentIds; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
}
