package com.kmu.score.action.teacher;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.CourseStat;

import java.util.List;

/** 成绩统计：教师任教的每门课程的平均分、最高分、最低分、及格率 */
public class StatsAction extends BaseAction {

    private List<CourseStat> stats;

    @Override
    public String execute() throws Exception {
        stats = new ScoreDao().statsByTeacher(getLoginUser().getId());
        return SUCCESS;
    }

    public List<CourseStat> getStats() { return stats; }
}
