package com.kmu.score.action.student;

import com.kmu.score.action.BaseAction;
import com.kmu.score.dao.ScoreDao;
import com.kmu.score.entity.ScoreRow;

import java.util.List;
import java.util.Objects;

/** 学生查询自己的各科成绩（学生 id 取自 session，不能查别人的成绩） */
public class MyScoreAction extends BaseAction {

    private List<ScoreRow> rows;

    @Override
    public String execute() throws Exception {
        rows = new ScoreDao().findByStudent(getLoginUser().getId());
        return SUCCESS;
    }

    /** 已出成绩门数 */
    public long getScoredCount() {
        return rows.stream().map(ScoreRow::getScore).filter(Objects::nonNull).count();
    }

    /** 已出成绩的平均分，没有成绩时返回 null */
    public Double getAverage() {
        return rows.stream().map(ScoreRow::getScore).filter(Objects::nonNull)
                .mapToDouble(java.math.BigDecimal::doubleValue).average().stream().boxed().findFirst().orElse(null);
    }

    /** 不及格门数（<60） */
    public long getFailCount() {
        return rows.stream().map(ScoreRow::getScore).filter(Objects::nonNull)
                .filter(s -> s.doubleValue() < 60).count();
    }

    public List<ScoreRow> getRows() { return rows; }
}
