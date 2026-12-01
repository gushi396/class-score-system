<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="我的成绩"/>
<%@ include file="../common/header.jspf" %>
<div class="summary">
    <div class="item"><div class="label">学号 / 姓名</div><div class="value" style="font-size:17px">${me.username} · <c:out value="${me.name}"/></div></div>
    <div class="item"><div class="label">已出成绩课程</div><div class="value">${scoredCount} / ${rows.size()}</div></div>
    <div class="item"><div class="label">平均分</div><div class="value">
        <c:choose><c:when test="${average == null}">-</c:when><c:otherwise><fmt:formatNumber value="${average}" pattern="0.00"/></c:otherwise></c:choose>
    </div></div>
    <div class="item"><div class="label">不及格门数</div><div class="value ${failCount > 0 ? 'fail' : ''}">${failCount}</div></div>
</div>
<div class="card">
    <h2>我的成绩</h2>
    <p class="sub">班级：<c:out value="${me.className}"/>　只显示已选的课程。</p>
    <table>
        <tr><th>序号</th><th>课程</th><th class="num">学分</th><th>任课教师</th><th class="num">成绩</th><th>结果</th></tr>
        <c:forEach items="${rows}" var="r" varStatus="st">
            <tr>
                <td>${st.count}</td>
                <td><c:out value="${r.courseName}"/></td>
                <td class="num">${r.credit}</td>
                <td><c:out value="${r.teacherName}"/></td>
                <c:choose>
                    <c:when test="${r.score == null}">
                        <td class="num empty">未录入</td><td class="empty">-</td>
                    </c:when>
                    <c:otherwise>
                        <td class="num ${r.score < 60 ? 'fail' : ''}"><fmt:formatNumber value="${r.score}" pattern="0.#"/></td>
                        <td>${r.score >= 60 ? '及格' : '<span class="fail">不及格</span>'}</td>
                    </c:otherwise>
                </c:choose>
            </tr>
        </c:forEach>
        <c:if test="${empty rows}">
            <tr><td colspan="6" class="empty">暂未选课</td></tr>
        </c:if>
    </table>
</div>
<%@ include file="../common/footer.jspf" %>
