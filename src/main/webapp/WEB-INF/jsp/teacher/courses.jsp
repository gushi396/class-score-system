<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="我的课程"/>
<c:set var="nav" value="courses"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2>我的课程 <a class="btn btn-sm" style="float:right" href="${ctx}/teacher/courseAdd.action">添加课程</a></h2>
    <p class="sub">您好，<c:out value="${me.name}"/> 老师。点击“录入 / 修改成绩”进入课程成绩列表。</p>
    <s:if test="hasActionMessages()"><div class="msg-ok"><s:actionmessage/></div></s:if>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>
    <table>
        <tr><th>序号</th><th>课程名称</th><th class="num">学分</th><th class="num">选课人数</th><th>任课教师</th><th>操作</th></tr>
        <c:forEach items="${courses}" var="c" varStatus="st">
            <tr>
                <td>${st.count}</td>
                <td><c:out value="${c.name}"/></td>
                <td class="num">${c.credit}</td>
                <td class="num">${c.studentCount}</td>
                <td><c:out value="${c.teacherName}"/></td>
                <td>
                    <a class="btn btn-sm" href="${ctx}/teacher/scores.action?courseId=${c.id}">录入 / 修改成绩</a>
                    <a class="btn btn-sm btn-light" href="${ctx}/teacher/courseStudents.action?courseId=${c.id}">学生管理</a>
                    <a class="btn btn-sm btn-light" href="${ctx}/teacher/courseEdit.action?id=${c.id}">编辑课程</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty courses}">
            <tr><td colspan="6" class="empty">暂无任教课程</td></tr>
        </c:if>
    </table>
</div>
<%@ include file="../common/footer.jspf" %>
