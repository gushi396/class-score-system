package com.kmu.score.action;

import org.apache.struts2.ServletActionContext;

import javax.servlet.http.HttpSession;

/** 退出登录：销毁 session */
public class LogoutAction extends BaseAction {
    @Override
    public String execute() {
        HttpSession s = ServletActionContext.getRequest().getSession(false);
        if (s != null) s.invalidate();
        return SUCCESS;
    }
}
