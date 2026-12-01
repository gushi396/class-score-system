package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.Course;
import com.kmu.score.entity.ScoreForm;
import com.kmu.score.entity.ScoreRow;
import com.opensymphony.xwork2.ModelDriven;

import java.sql.SQLException;

/**
 * 录入 / 修改单个学生的成绩。
 * 使用 ModelDriven：表单字段 studentId、courseId、score 直接封装进 ScoreForm 对象。
 * score 的类型转换由 ScoreConverter 完成，0~100 的范围校验见 ScoreEditAction-scoreSave-validation.xml。
 * 业务规则：教师只能录入 / 修改自己任教课程的成绩；同一学生同一课程只有一条成绩（数据库唯一约束 + upsert）。
 */
public class ScoreEditAction extends BaseAction implements ModelDriven<ScoreForm> {

    private final ScoreForm form = new ScoreForm();
    private final ScoreDao scoreDao = new ScoreDao();

    private Course course;
    private ScoreRow row;

    @Override
    public ScoreForm getModel() {
        return form;
    }

    /** 打开表单：回显已有成绩 */
    @Override
    public String input() throws Exception {
        if (!load()) return "forbidden";
        if (form.getScore() == null && row.getScore() != null) {
            form.setScore(row.getScore().doubleValue());
        }
        return INPUT;
    }

    /** 保存（校验已经由 validation 拦截器完成） */
    public String save() throws Exception {
        if (!load()) return "forbidden";
        scoreDao.saveOrUpdate(form.getStudentId(), form.getCourseId(), form.getScore());
        return SUCCESS;
    }

    /** 加载课程和学生，并校验课程是否属于当前教师 */
    private boolean load() throws SQLException {
        if (form.getCourseId() == null || form.getStudentId() == null) {
            addActionError(getText("course.notOwned"));
            return false;
        }
        course = new CourseDao().findOwned(form.getCourseId(), getLoginUser().getId());
        if (course == null) {
            addActionError(getText("course.notOwned"));
            return false;
        }
        row = scoreDao.findOne(form.getStudentId(), form.getCourseId());
        if (row == null) {
            addActionError(getText("student.notFound"));
            return false;
        }
        return true;
    }

    /** 校验失败返回 input 时，页面仍需显示课程和学生信息 */
    public Course getCourse() throws SQLException {
        if (course == null && form.getCourseId() != null && getLoginUser() != null) {
            course = new CourseDao().findOwned(form.getCourseId(), getLoginUser().getId());
        }
        return course;
    }

    public ScoreRow getRow() throws SQLException {
        if (row == null && getCourse() != null && form.getStudentId() != null) {
            row = scoreDao.findOne(form.getStudentId(), form.getCourseId());
        }
        return row;
    }
}
