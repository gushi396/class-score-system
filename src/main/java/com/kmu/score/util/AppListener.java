package com.kmu.score.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** 应用关闭时关闭连接池，避免 Tomcat 报连接泄漏 */
@WebListener
public class AppListener implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DBUtil.close();
    }
}
