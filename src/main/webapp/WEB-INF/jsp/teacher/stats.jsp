<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="成绩统计"/>
<c:set var="nav" value="stats"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2>成绩统计</h2>
    <p class="sub">按课程统计已录入的成绩；及格率 = 成绩 ≥ 60 分的人数 ÷ 已录入人数。</p>
    <table>
        <tr>
            <th>课程</th><th class="num">班级人数</th><th class="num">已录入</th>
            <th class="num">平均分</th><th class="num">最高分</th><th class="num">最低分</th>
            <th class="num">及格人数</th><th class="num">及格率</th><th></th>
        </tr>
        <c:forEach items="${stats}" var="s">
            <tr>
                <td><c:out value="${s.courseName}"/></td>
                <td class="num">${s.studentCount}</td>
                <td class="num">${s.scoredCount}</td>
                <c:choose>
                    <c:when test="${s.scoredCount == 0}">
                        <td class="num empty">-</td><td class="num empty">-</td><td class="num empty">-</td>
                        <td class="num empty">0</td><td class="num empty">-</td>
                    </c:when>
                    <c:otherwise>
                        <td class="num"><fmt:formatNumber value="${s.avg}" pattern="0.00"/></td>
                        <td class="num"><fmt:formatNumber value="${s.max}" pattern="0.#"/></td>
                        <td class="num"><fmt:formatNumber value="${s.min}" pattern="0.#"/></td>
                        <td class="num">${s.passCount}</td>
                        <td class="num ${s.passRate < 60 ? 'fail' : ''}"><fmt:formatNumber value="${s.passRate}" pattern="0.0"/>%</td>
                    </c:otherwise>
                </c:choose>
                <td><a href="${ctx}/teacher/scores.action?courseId=${s.courseId}">查看成绩</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty stats}">
            <tr><td colspan="9" class="empty">暂无任教课程</td></tr>
        </c:if>
    </table>
</div>
<%@ include file="../common/footer.jspf" %>
