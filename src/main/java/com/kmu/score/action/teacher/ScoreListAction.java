package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.Course;
import com.kmu.score.entity.ScoreRow;

import java.util.List;

/** 某门课程的学生成绩列表（只能查看自己任教的课程） */
public class ScoreListAction extends BaseAction {

    private Integer courseId;
    /** 刚保存过成绩的学生 id，用于页面提示和高亮 */
    private Integer savedId;
    private Course course;
    private List<ScoreRow> rows;

    @Override
    public String execute() throws Exception {
        course = courseId == null ? null : new CourseDao().findOwned(courseId, getLoginUser().getId());
        if (course == null) {
            addActionError(getText("course.notOwned"));
            return "forbidden";
        }
        rows = new ScoreDao().findByCourse(courseId);
        return SUCCESS;
    }

    /** 已录入人数 */
    public long getScoredCount() {
        return rows == null ? 0 : rows.stream().filter(r -> r.getScore() != null).count();
    }

    public Integer getCourseId() { return courseId; }
    public void setCourseId(Integer courseId) { this.courseId = courseId; }
    public Integer getSavedId() { return savedId; }
    public void setSavedId(Integer savedId) { this.savedId = savedId; }
    public Course getCourse() { return course; }
    public List<ScoreRow> getRows() { return rows; }
}
