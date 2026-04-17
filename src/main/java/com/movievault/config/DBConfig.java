package com.movievault.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConfig - single point of contact for MySQL connections.
 *
 * All services call {@link #getConnection()} to grab a new JDBC
 * {@link Connection}; services are responsible for closing it (they do
 * so via try-with-resources). Having every connection creation flow
 * through one place satisfies the coursework's "use a config class"
 * rule and makes it trivial to swap credentials at deploy time.
 */
public final class DBConfig {

    // --- Connection parameters -----------------------------------------
    //
    // These mirror the default XAMPP / MAMP / mysql.com DMG setup:
    //   host      : 127.0.0.1
    //   port      : 3306
    //   user      : root
    //   password  : (empty)
    //
    // Change DB_PASSWORD below if your local MySQL requires one.
    // -------------------------------------------------------------------
    private static final String DB_HOST = "127.0.0.1";
    private static final int    DB_PORT = 3306;
    private static final String DB_NAME = "movievault";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private static final String URL =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&serverTimezone=UTC"
        + "&characterEncoding=UTF-8";

    // Loading the driver class once in a static initialiser prevents
    // the cost of doing it on every getConnection() call.
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "MySQL JDBC driver not found on classpath. "
              + "Add mysql-connector-j-*.jar to WEB-INF/lib.");
        }
    }

    private DBConfig() { /* utility class - no instances */ }

    /**
     * Open a new JDBC connection to the MovieVault database.
     *
     * @return an open Connection - caller must close it.
     * @throws SQLException if the database is unreachable or rejects
     *         the credentials.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }
}
