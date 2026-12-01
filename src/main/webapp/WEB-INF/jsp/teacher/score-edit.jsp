<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="录入成绩"/>
<c:set var="nav" value="courses"/>
<%@ include file="../common/header.jspf" %>
<div class="card" style="max-width:520px">
    <h2>${row.score == null ? '录入成绩' : '修改成绩'}</h2>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>

    <table style="margin-bottom:18px">
        <tr><th style="width:90px">课程</th><td><c:out value="${course.name}"/></td></tr>
        <tr><th>学号</th><td>${row.studentNo}</td></tr>
        <tr><th>姓名</th><td><c:out value="${row.studentName}"/></td></tr>
        <tr><th>原成绩</th><td>
            <c:choose>
                <c:when test="${row.score == null}"><span class="empty">未录入</span></c:when>
                <c:otherwise><fmt:formatNumber value="${row.score}" pattern="0.#"/></c:otherwise>
            </c:choose>
        </td></tr>
    </table>

    <s:form action="scoreSave" namespace="/teacher" method="post">
        <s:hidden name="courseId"/>
        <s:hidden name="studentId"/>
        <div class="form-row">
            <label for="score">成绩（0 ~ 100，最多一位小数）</label>
            <s:textfield name="score" id="score" autocomplete="off" autofocus="autofocus"/>
            <div class="field-err"><s:property value="fieldErrors['score'][0]"/></div>
        </div>
        <button type="submit" class="btn">保存</button>
        <a class="btn btn-light" href="${ctx}/teacher/scores.action?courseId=${course.id}">取消</a>
    </s:form>
</div>
<%@ include file="../common/footer.jspf" %>
