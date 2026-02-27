package com.university.forum.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import jakarta.servlet.ServletContext;

/**
 * Central place to open MySQL connections using JDBC.
 */
public final class DBUtil {

    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static volatile boolean driverLoaded = false;

    private DBUtil() {
    }

    public static Connection getConnection(ServletContext context) throws SQLException {
        loadDriver();

        String url = context.getInitParameter("db.url");
        String username = context.getInitParameter("db.username");
        String password = context.getInitParameter("db.password");

        if (url == null || username == null || password == null) {
            throw new IllegalStateException("Database context parameters are missing in WEB-INF/web.xml.");
        }

        return DriverManager.getConnection(url, username, password);
    }

    private static void loadDriver() {
        if (driverLoaded) {
            return;
        }

        synchronized (DBUtil.class) {
            if (driverLoaded) {
                return;
            }
            try {
                Class.forName(DRIVER_CLASS);
                driverLoaded = true;
            } catch (ClassNotFoundException ex) {
                throw new IllegalStateException(
                        "MySQL JDBC Driver not found. Add mysql-connector-j to WEB-INF/lib.", ex);
            }
        }
    }
}
