<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${course.name} 成绩"/>
<c:set var="nav" value="courses"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2><c:out value="${course.name}"/> · 学生成绩</h2>
    <p class="sub">共 ${rows.size()} 名选课学生，已录入 ${scoredCount} 人。分数低于 60 分标红。<a href="${ctx}/teacher/courseStudents.action?courseId=${course.id}">学生管理 →</a></p>

    <c:forEach items="${rows}" var="r">
        <c:if test="${savedId == r.studentId}">
            <div class="msg-ok">已保存：<c:out value="${r.studentName}"/>（${r.studentNo}）的成绩为 <fmt:formatNumber value="${r.score}" pattern="0.#"/> 分。</div>
        </c:if>
    </c:forEach>

    <table>
        <tr><th>学号</th><th>姓名</th><th>班级</th><th class="num">成绩</th><th>更新时间</th><th>操作</th></tr>
        <c:forEach items="${rows}" var="r">
            <tr class="${savedId == r.studentId ? 'highlight' : ''}">
                <td>${r.studentNo}</td>
                <td><c:out value="${r.studentName}"/></td>
                <td><c:out value="${r.className}"/></td>
                <td class="num">
                    <c:choose>
                        <c:when test="${r.score == null}"><span class="empty">未录入</span></c:when>
                        <c:when test="${r.score < 60}"><span class="fail"><fmt:formatNumber value="${r.score}" pattern="0.#"/></span></c:when>
                        <c:otherwise><fmt:formatNumber value="${r.score}" pattern="0.#"/></c:otherwise>
                    </c:choose>
                </td>
                <td><c:if test="${r.updatedAt != null}"><fmt:formatDate value="${r.updatedAt}" pattern="yyyy-MM-dd HH:mm"/></c:if></td>
                <td>
                    <a class="btn btn-sm ${r.score == null ? '' : 'btn-light'}"
                       href="${ctx}/teacher/scoreEdit.action?courseId=${course.id}&amp;studentId=${r.studentId}">${r.score == null ? '录入' : '修改'}</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty rows}">
            <tr><td colspan="6" class="empty">这门课程还没有学生，请先在“学生管理”中添加</td></tr>
        </c:if>
    </table>
    <p style="margin-top:16px"><a href="${ctx}/teacher/courses.action">← 返回我的课程</a></p>
</div>
<%@ include file="../common/footer.jspf" %>
