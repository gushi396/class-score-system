package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.entity.Course;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 添加 / 编辑课程（课程名、学分）。添加的课程任课教师就是当前教师，只能编辑自己的课程。
 * 校验见 CourseEditAction-courseSave-validation.xml（课程名必填 ≤50 字，学分 0.5 ~ 10）。
 */
public class CourseEditAction extends BaseAction {

    /** 课程 id：为空表示添加，不为空表示编辑 */
    private Integer id;
    private String name;
    private Double credit;

    private final CourseDao courseDao = new CourseDao();

    /** 打开表单：编辑时回显课程信息 */
    @Override
    public String input() throws Exception {
        if (id != null) {
            Course c = courseDao.findOwned(id, getLoginUser().getId());
            if (c == null) {
                addActionError(getText("course.notOwned"));
                return "forbidden";
            }
            name = c.getName();
            credit = c.getCredit().doubleValue();
        }
        return INPUT;
    }

    /** 保存（校验已经由 validation 拦截器完成） */
    public String save() throws Exception {
        BigDecimal cr = BigDecimal.valueOf(credit).setScale(1, RoundingMode.HALF_UP);
        int teacherId = getLoginUser().getId();
        if (id == null) {
            courseDao.insert(name.trim(), cr, teacherId);
            addActionMessage(getText("course.added", new String[]{name.trim()}));
        } else {
            if (!courseDao.update(id, teacherId, name.trim(), cr)) {
                addActionError(getText("course.notOwned"));
                return "forbidden";
            }
            addActionMessage(getText("course.updated", new String[]{name.trim()}));
        }
        return SUCCESS;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getCredit() { return credit; }
    public void setCredit(Double credit) { this.credit = credit; }
}
