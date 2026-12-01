<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<% response.setStatus(403); %>
<c:set var="pageTitle" value="无权访问"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2>无权访问</h2>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>
    <p>您没有权限访问该页面（教师只能管理自己任教课程的成绩，学生只能查看自己的成绩）。</p>
    <p><a class="btn btn-light" href="${ctx}/login.action">返回</a></p>
</div>
<%@ include file="../common/footer.jspf" %>
