package com.parking.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thread-safe Singleton providing JDBC database connections.
 *
 * Uses the Initialization-On-Demand Holder idiom — the instance is created
 * lazily and only once, without requiring explicit synchronisation.
 *
 * NOTE: For a production system with concurrent traffic, replace
 * DriverManager with a connection pool (e.g. HikariCP) for better
 * resource management and performance.
 *
 * Configuration is read from {@code /db.properties} on the classpath.
 */
public final class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());
    private static final String PROPERTIES_FILE = "/db.properties";

    private final String url;
    private final String username;
    private final String password;

    private DBConnection() {
        Properties props = loadProperties();

        this.url      = props.getProperty("db.url");
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password");
        String driver = props.getProperty("db.driver");

        try {
            Class.forName(driver);
            LOGGER.info(() -> "JDBC driver loaded successfully: " + driver);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "JDBC driver not found: " + driver, e);
            throw new ExceptionInInitializerError("JDBC driver not found: " + driver);
        }
    }

    /**
     * Initialization-On-Demand Holder — provides lazy, thread-safe singleton creation.
     * The JVM guarantees the class is loaded and initialised at most once.
     */
    private static final class Holder {
        private static final DBConnection INSTANCE = new DBConnection();
    }

    /** Returns the single DBConnection instance. */
    public static DBConnection getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Opens and returns a new JDBC {@link Connection}.
     * Callers are responsible for closing it — use try-with-resources.
     *
     * @return an open database connection
     * @throws SQLException if a connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    // --- Private helpers ---

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DBConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException(
                        PROPERTIES_FILE + " not found on classpath. "
                        + "Ensure it is placed in src/main/resources/ (Maven) or equivalent."
                );
            }
            props.load(input);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load database configuration.", e);
            throw new ExceptionInInitializerError("Failed to load " + PROPERTIES_FILE);
        }
        return props;
    }
}
