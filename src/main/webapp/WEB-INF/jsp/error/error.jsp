<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="出错了"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2>出错了</h2>
    <c:choose>
        <c:when test="${requestScope['javax.servlet.error.status_code'] == 404}">
            <p>页面不存在。</p>
        </c:when>
        <c:otherwise>
            <p>系统处理请求时发生错误，请稍后再试。</p>
            <c:if test="${not empty exception}">
                <p class="empty">原因：<c:out value="${exception.message}"/></p>
            </c:if>
        </c:otherwise>
    </c:choose>
    <p><a class="btn btn-light" href="${ctx}/login.action">返回首页</a></p>
</div>
<%@ include file="../common/footer.jspf" %>
