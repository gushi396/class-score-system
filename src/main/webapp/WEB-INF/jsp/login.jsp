<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 班级学生成绩管理系统</title>
    <link rel="stylesheet" href="${ctx}/static/css/style.css">
</head>
<body>
<div class="login-box">
    <div class="card">
        <h1>班级学生成绩管理系统</h1>
        <div class="tip">教师录入成绩 · 学生查询成绩</div>

        <s:if test="hasActionErrors()">
            <div class="msg-err"><s:actionerror/></div>
        </s:if>

        <s:form action="doLogin" namespace="/" method="post">
            <div class="form-row radio-group">
                <label>登录身份</label>
                <s:radio name="role" list="#{'TEACHER':'教师', 'STUDENT':'学生'}"/>
                <div class="field-err"><s:property value="fieldErrors['role'][0]"/></div>
            </div>
            <div class="form-row">
                <label for="username">账号（教师填工号账号，学生填学号）</label>
                <s:textfield name="username" id="username" placeholder="例如 wangjg 或 2024110101"/>
                <div class="field-err"><s:property value="fieldErrors['username'][0]"/></div>
            </div>
            <div class="form-row">
                <label for="password">密码</label>
                <s:password name="password" id="password"/>
                <div class="field-err"><s:property value="fieldErrors['password'][0]"/></div>
            </div>
            <button type="submit" class="btn" style="width:100%">登 录</button>
        </s:form>
    </div>
</div>
</body>
</html>
