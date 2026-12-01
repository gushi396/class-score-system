package com.kmu.score.util;

import org.apache.commons.dbcp2.BasicDataSource;
import org.apache.commons.dbcp2.BasicDataSourceFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类：读取 dbcpconfig.properties 创建 DBCP2 连接池。
 * 环境变量 SM_DB_URL / SM_DB_USER / SM_DB_PASSWORD 存在时覆盖文件中的值，
 * 这样真实密码不用写进仓库。
 */
public final class DBUtil {

    private static BasicDataSource dataSource;

    private DBUtil() {
    }

    private static synchronized BasicDataSource ds() throws SQLException {
        if (dataSource != null) return dataSource;
        Properties p = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("dbcpconfig.properties")) {
            if (in == null) throw new SQLException("找不到 dbcpconfig.properties");
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            throw new SQLException("读取 dbcpconfig.properties 失败", e);
        }
        override(p, "url", "SM_DB_URL");
        override(p, "username", "SM_DB_USER");
        override(p, "password", "SM_DB_PASSWORD");
        try {
            dataSource = BasicDataSourceFactory.createDataSource(p);
        } catch (Exception e) {
            throw new SQLException("创建连接池失败：" + e.getMessage(), e);
        }
        return dataSource;
    }

    private static void override(Properties p, String key, String env) {
        String v = System.getenv(env);
        if (v != null && !v.isEmpty()) p.setProperty(key, v);
    }

    public static Connection getConnection() throws SQLException {
        return ds().getConnection();
    }

    public static synchronized void close() {
        if (dataSource != null) {
            try { dataSource.close(); } catch (SQLException ignored) { }
            dataSource = null;
        }
    }
}
