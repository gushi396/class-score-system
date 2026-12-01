package com.kmu.score.interceptor;

import com.kmu.score.entity.LoginUser;
import com.opensymphony.xwork2.Action;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

import org.apache.struts2.ServletActionContext;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 自定义登录拦截器：在 struts.xml 中和 defaultStack 组成 teacherStack / studentStack。
 * 通过 &lt;param name="role"&gt; 指定允许访问的角色（TEACHER / STUDENT）。
 *   未登录 → 返回全局结果 login（跳转登录页）
 *   角色不符 → 返回全局结果 forbidden（无权访问页面）
 */
public class LoginInterceptor extends AbstractInterceptor {

    public static final String SESSION_KEY = "loginUser";

    private String role;

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        LoginUser user = (LoginUser) session.get(SESSION_KEY);
        if (user == null) {
            return Action.LOGIN;
        }
        if (role != null && !role.equals(user.getRole())) {
            ServletActionContext.getResponse().setStatus(HttpServletResponse.SC_FORBIDDEN);
            return "forbidden";
        }
        return invocation.invoke();
    }
}
