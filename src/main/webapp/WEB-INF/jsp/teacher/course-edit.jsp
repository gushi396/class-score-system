<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${id == null ? '添加课程' : '编辑课程'}"/>
<c:set var="nav" value="courses"/>
<%@ include file="../common/header.jspf" %>
<div class="card" style="max-width:520px">
    <h2>${id == null ? '添加课程' : '编辑课程'}</h2>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>
    <p class="sub">${id == null ? '添加后这门课程的任课教师就是您，再到“学生管理”中添加学生。' : '可以修改课程名称和学分。'}</p>

    <s:form action="courseSave" namespace="/teacher" method="post">
        <s:hidden name="id"/>
        <div class="form-row">
            <label for="name">课程名称（不超过 50 字）</label>
            <s:textfield name="name" id="name" maxlength="50" autocomplete="off" autofocus="autofocus"/>
            <div class="field-err"><s:property value="fieldErrors['name'][0]"/></div>
        </div>
        <div class="form-row">
            <label for="credit">学分（0.5 ~ 10）</label>
            <s:textfield name="credit" id="credit" autocomplete="off"/>
            <div class="field-err"><s:property value="fieldErrors['credit'][0]"/></div>
        </div>
        <button type="submit" class="btn">保存</button>
        <a class="btn btn-light" href="${ctx}/teacher/courses.action">取消</a>
    </s:form>
</div>
<%@ include file="../common/footer.jspf" %>
