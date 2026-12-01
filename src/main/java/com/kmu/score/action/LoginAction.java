package com.kmu.score.action;

import com.kmu.score.dao.UserDao;
import com.kmu.score.entity.LoginUser;
import com.kmu.score.interceptor.LoginInterceptor;
import org.apache.struts2.ServletActionContext;

import javax.servlet.http.HttpServletRequest;

/**
 * 登录：教师用工号账号登录，学生用学号登录。
 * 非空校验见 LoginAction-doLogin-validation.xml，校验通过后再查库比对 BCrypt 密码。
 */
public class LoginAction extends BaseAction {

    private String role = "TEACHER";
    private String username;
    private String password;

    private final UserDao userDao = new UserDao();

    @Override
    public String execute() throws Exception {
        String name = username.trim();
        LoginUser user = userDao.login(role, name, password);
        if (user == null) {
            // 身份选错时（如学生忘了切换到“学生”）自动按另一种身份再试一次
            String other = "STUDENT".equals(role) ? "TEACHER" : "STUDENT";
            user = userDao.login(other, name, password);
        }
        if (user == null) {
            addActionError(getText("login.failed"));
            return INPUT;
        }
        // 登录成功后更换 session，防止会话固定攻击
        HttpServletRequest req = ServletActionContext.getRequest();
        req.getSession().invalidate();
        req.getSession(true).setAttribute(LoginInterceptor.SESSION_KEY, user);
        return user.isTeacher() ? "teacher" : "student";
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
