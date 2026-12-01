<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${course.name} 学生管理"/>
<c:set var="nav" value="courses"/>
<%@ include file="../common/header.jspf" %>
<div class="card">
    <h2><c:out value="${course.name}"/> · 学生管理</h2>
    <p class="sub">共 ${rows.size()} 名选课学生。已有成绩的学生不能移出课程。
        <a href="${ctx}/teacher/scores.action?courseId=${course.id}">录入 / 修改成绩 →</a></p>
    <s:if test="hasActionMessages()"><div class="msg-ok"><s:actionmessage/></div></s:if>
    <s:if test="hasActionErrors()"><div class="msg-err"><s:actionerror/></div></s:if>

    <table>
        <tr><th>学号</th><th>姓名</th><th>班级</th><th class="num">成绩</th><th>操作</th></tr>
        <c:forEach items="${rows}" var="r">
            <tr>
                <td>${r.studentNo}</td>
                <td><c:out value="${r.studentName}"/></td>
                <td><c:out value="${r.className}"/></td>
                <td class="num">
                    <c:choose>
                        <c:when test="${r.score == null}"><span class="empty">未录入</span></c:when>
                        <c:otherwise><fmt:formatNumber value="${r.score}" pattern="0.#"/></c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a class="btn btn-sm btn-light" href="${ctx}/teacher/studentEdit.action?courseId=${course.id}&amp;studentId=${r.studentId}">修改信息</a>
                    <form class="inline" action="${ctx}/teacher/enrollRemove.action" method="post"
                          onsubmit="return confirm('确定将该学生移出课程？')">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <input type="hidden" name="studentId" value="${r.studentId}">
                        <button type="submit" class="btn btn-sm btn-light">移出</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty rows}">
            <tr><td colspan="5" class="empty">这门课程还没有学生，请在下方添加</td></tr>
        </c:if>
    </table>
</div>

<div class="card">
    <h2>添加学生到课程</h2>
    <p class="sub">勾选学生或输入学号后点“加入课程”；也可以整班加入。名单里没有的学生请先
        <a href="${ctx}/teacher/studentAdd.action?courseId=${course.id}">录入学生</a>。</p>

    <div class="toolbar">
        <form class="inline" action="${ctx}/teacher/courseStudents.action" method="get">
            <input type="hidden" name="courseId" value="${course.id}">
            按班级筛选：
            <select name="className" onchange="this.form.submit()">
                <option value="">全部班级</option>
                <c:forEach items="${classNames}" var="cn">
                    <option value="<c:out value='${cn}'/>" ${cn == className ? 'selected' : ''}><c:out value="${cn}"/></option>
                </c:forEach>
            </select>
        </form>
        <form class="inline" action="${ctx}/teacher/enrollClass.action" method="post">
            <input type="hidden" name="courseId" value="${course.id}">
            <select name="className">
                <c:forEach items="${classNames}" var="cn">
                    <option value="<c:out value='${cn}'/>" ${cn == className ? 'selected' : ''}><c:out value="${cn}"/></option>
                </c:forEach>
            </select>
            <button type="submit" class="btn btn-sm btn-light">整班加入</button>
        </form>
    </div>

    <form action="${ctx}/teacher/enrollAdd.action" method="post">
        <input type="hidden" name="courseId" value="${course.id}">
        <table>
            <tr><th style="width:40px"></th><th>学号</th><th>姓名</th><th>班级</th></tr>
            <c:forEach items="${candidates}" var="st">
                <tr>
                    <td><input type="checkbox" name="studentIds" value="${st.id}" id="st${st.id}"></td>
                    <td><label for="st${st.id}">${st.studentNo}</label></td>
                    <td><c:out value="${st.name}"/></td>
                    <td><c:out value="${st.className}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty candidates}">
                <tr><td colspan="4" class="empty">没有可加入的学生</td></tr>
            </c:if>
        </table>
        <div class="toolbar" style="margin-top:14px">
            按学号添加：<input type="text" name="studentNo" placeholder="例如 2024110101" autocomplete="off">
            <button type="submit" class="btn">加入课程</button>
        </div>
    </form>
    <p style="margin-top:16px"><a href="${ctx}/teacher/courses.action">← 返回我的课程</a></p>
</div>
<%@ include file="../common/footer.jspf" %>
