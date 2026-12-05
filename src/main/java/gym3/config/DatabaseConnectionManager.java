package gym3.config;

import gym3.exception.DatabaseException;
import gym3.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

public class DatabaseConnectionManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConnectionManager.class);
    private static DatabaseConnectionManager instance;

    private final String url;
    private final String username;
    private final String password;
    private final String driver;
    private final List<Connection> trackedConnections = new ArrayList<>();

    private DatabaseConnectionManager(String configFileName) {
        if (configFileName == null || configFileName.isBlank()) {
            throw new ValidationException("Configuration file name cannot be null or blank");
        }

        Properties props = loadProperties(configFileName);
        if ("application.properties".equals(configFileName)) {
            props.setProperty("db.url",
                    System.getenv().getOrDefault("GYM_DB_URL", props.getProperty("db.url", "")));
            props.setProperty("db.username",
                    System.getenv().getOrDefault("GYM_DB_USER", props.getProperty("db.username", "")));
            props.setProperty("db.password",
                    System.getenv().getOrDefault("GYM_DB_PASSWORD", props.getProperty("db.password", "")));
        }

        this.url = props.getProperty("db.url");
        if (this.url == null || this.url.isBlank()) {
            throw new DatabaseException("Database URL is missing in " + configFileName);
        }
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password", "");
        this.driver = props.getProperty("db.driver");

        try {
            if (driver != null && !driver.isEmpty()) {
                Class.forName(driver);
            }
            DriverManager.setLoginTimeout(5);
        } catch (ClassNotFoundException e) {
            LOGGER.error("Database driver not found: {}", driver, e);
            throw new DatabaseException("Database driver not found: " + driver, e);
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
        pruneClosedConnections();
        Connection conn = DriverManager.getConnection(url, username, password);
        trackedConnections.add(conn);
        return conn;
    }

    public synchronized void closeConnection() {
        for (Connection conn : trackedConnections) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                LOGGER.warn("Failed to close database connection cleanly", e);
            }
        }
        trackedConnections.clear();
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

    private void pruneClosedConnections() {
        Iterator<Connection> iterator = trackedConnections.iterator();
        while (iterator.hasNext()) {
            Connection conn = iterator.next();
            try {
                if (conn == null || conn.isClosed()) {
                    iterator.remove();
                }
            } catch (SQLException e) {
                LOGGER.warn("Failed to inspect connection state while pruning", e);
                iterator.remove();
            }
        }
    }

    private Properties loadProperties(String fileName) {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new DatabaseException("Configuration file not found: " + fileName);
            }
            props.load(input);
        } catch (IOException e) {
            LOGGER.error("Failed to load database configuration from {}", fileName, e);
            throw new DatabaseException("Failed to load database configuration", e);
        }
        return props;
    }
}
