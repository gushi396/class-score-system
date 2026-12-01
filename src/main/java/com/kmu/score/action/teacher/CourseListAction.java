package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.CourseDao;
import com.kmu.score.entity.Course;

import java.util.List;

/** 教师首页：我任教的课程 */
public class CourseListAction extends BaseAction {

    private List<Course> courses;

    @Override
    public String execute() throws Exception {
        courses = new CourseDao().findByTeacher(getLoginUser().getId());
        return SUCCESS;
    }

    public List<Course> getCourses() { return courses; }
}
