<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isAdd" value="${studentId == null}"/>
<c:set var="pageTitle" value="${isAdd ? '录入学生' : '修改学生信息'}"/>
<c:set var="nav" value="${isAdd ? 'studentAdd' : 'courses'}"/>
<%@ include file="../common/header.jspf" %>
<div class="card" style="max-width:520px">
    <h2>${pageTitle}</h2>
    <s:if test="hasActionMessages()"><div class="msg-ok"><s:actionmessage/></div></s:if>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>
    <c:choose>
        <c:when test="${isAdd}">
            <p class="sub">新学生用学号登录，初始密码为 <b>${initPassword}</b>，请提醒学生登录后妥善保管。</p>
        </c:when>
        <c:otherwise>
            <p class="sub">课程：<c:out value="${course.name}"/>。学号修改后学生需用新学号登录。</p>
        </c:otherwise>
    </c:choose>

    <s:form action="%{studentId == null ? 'studentSave' : 'studentUpdate'}" namespace="/teacher" method="post">
        <c:if test="${!isAdd}">
            <s:hidden name="studentId"/>
            <s:hidden name="courseId"/>
        </c:if>
        <div class="form-row">
            <label for="studentNo">学号（6 ~ 20 位数字，不能重复）</label>
            <s:textfield name="studentNo" id="studentNo" maxlength="20" autocomplete="off" autofocus="autofocus"/>
            <div class="field-err"><s:property value="fieldErrors['studentNo'][0]"/></div>
        </div>
        <div class="form-row">
            <label for="name">姓名</label>
            <s:textfield name="name" id="name" maxlength="32" autocomplete="off"/>
            <div class="field-err"><s:property value="fieldErrors['name'][0]"/></div>
        </div>
        <div class="form-row">
            <label for="className">班级（可从已有班级中选择，也可输入新班级）</label>
            <s:textfield name="className" id="className" maxlength="40" list="classList" autocomplete="off"/>
            <datalist id="classList">
                <c:forEach items="${classNames}" var="cn"><option value="<c:out value='${cn}'/>"></c:forEach>
            </datalist>
            <div class="field-err"><s:property value="fieldErrors['className'][0]"/></div>
        </div>
        <c:if test="${isAdd}">
            <div class="form-row">
                <label for="courseId">同时加入课程（可不选）</label>
                <s:select name="courseId" id="courseId" list="courses" listKey="id" listValue="name"
                          headerKey="" headerValue="不加入课程"/>
            </div>
        </c:if>
        <button type="submit" class="btn">保存</button>
        <c:choose>
            <c:when test="${isAdd}"><a class="btn btn-light" href="${ctx}/teacher/courses.action">取消</a></c:when>
            <c:otherwise><a class="btn btn-light" href="${ctx}/teacher/courseStudents.action?courseId=${course.id}">取消</a></c:otherwise>
        </c:choose>
    </s:form>
</div>
<%@ include file="../common/footer.jspf" %>
