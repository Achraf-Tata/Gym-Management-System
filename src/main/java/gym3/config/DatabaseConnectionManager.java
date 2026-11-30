package gym3.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnectionManager {

    private static DatabaseConnectionManager instance;

    private final String url;
    private final String username;
    private final String password;
    private final String driver;

    private Connection connection;

    private DatabaseConnectionManager(String configFileName) {
        Properties props = loadProperties(configFileName);
        if ("application.properties".equals(configFileName)) {
            props.setProperty("db.username",
                    System.getenv().getOrDefault("GYM_DB_USER", props.getProperty("db.username", "")));
            props.setProperty("db.password",
                    System.getenv().getOrDefault("GYM_DB_PASSWORD", props.getProperty("db.password", "")));
        }
        this.url = props.getProperty("db.url");
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password", "");
        this.driver = props.getProperty("db.driver");

        try {
            if (driver != null && !driver.isEmpty()) {
                Class.forName(driver);
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Database driver not found: " + driver, e);
        }
    }

    public static synchronized DatabaseConnectionManager getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionManager("application.properties");
        }
        return instance;
    }

    public static synchronized DatabaseConnectionManager getInstance(String configFileName) {
        if (instance == null) {
            instance = new DatabaseConnectionManager(configFileName);
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }
        return connection;
    }

    public synchronized void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {
        } finally {
            connection = null;
        }
    }

    public static synchronized void resetInstance() {
        if (instance != null) {
            instance.closeConnection();
            instance = null;
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    private Properties loadProperties(String fileName) {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found: " + fileName);
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration", e);
        }
        return props;
    }
}
