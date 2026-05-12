package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MyConnection {

    private static final Logger LOGGER = Logger.getLogger(MyConnection.class.getName());

    public static final String URL =
            "jdbc:mysql://localhost:3306/medical_office?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    public static final String USER = "root";
    public static final String PASSWORD = "";

    private static MyConnection instance;
    private Connection connection;

    private MyConnection() {
    }

    public static synchronized MyConnection getInstance() {
        if (instance == null) {
            instance = new MyConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC driver not found — add mysql-connector-j JAR to classpath", e);
            throw new SQLException("MySQL JDBC driver not on classpath (place JAR in lib/)", e);
        }
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to connect to database medical_office", e);
            throw e;
        }
        return connection;
    }

    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing JDBC connection", e);
            } finally {
                connection = null;
            }
        }
    }

    public static synchronized void closeSingletonIfOpen() {
        if (instance != null) {
            instance.closeConnection();
        }
    }
}
