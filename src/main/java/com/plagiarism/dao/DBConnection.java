package com.plagiarism.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** JDBC database access; credentials must be supplied via environment variables. */
public final class DBConnection {
    private static final String URL = env("DB_URL", "jdbc:mysql://localhost:3306/plagiarism_db"
            + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new ExceptionInInitializerError(e); }
    }
    private DBConnection() { }
    public static Connection get() throws SQLException {
        if (USER == null || USER.isBlank() || PASSWORD == null || PASSWORD.isEmpty()) {
            throw new SQLException("Database credentials missing: set DB_USER and DB_PASSWORD in the Tomcat environment.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return v == null || v.isEmpty() ? fallback : v;
    }
}
