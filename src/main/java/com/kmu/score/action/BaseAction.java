package com.kmu.score.action;

import com.kmu.score.entity.LoginUser;
import com.kmu.score.interceptor.LoginInterceptor;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.action.SessionAware;

import java.util.Map;

/** 所有 Action 的父类：注入 session，提供当前登录用户 */
public abstract class BaseAction extends ActionSupport implements SessionAware {

    protected Map<String, Object> session;

    @Override
    public void withSession(Map<String, Object> session) {
        this.session = session;
    }

    public LoginUser getLoginUser() {
        return session == null ? null : (LoginUser) session.get(LoginInterceptor.SESSION_KEY);
    }
}
