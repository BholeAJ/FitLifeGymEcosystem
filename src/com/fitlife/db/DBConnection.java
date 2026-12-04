package com.fitlife.db;

import com.fitlife.util.AppLogger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton that owns the JDBC connection to the MySQL database.
 *
 * <p>Settings are read from {@code db.properties}, which is looked up in this
 * order:</p>
 * <ol>
 *   <li>the file named by the {@code -Ddb.config=...} system property</li>
 *   <li>{@code ./db.properties} next to the working directory</li>
 *   <li>{@code /db.properties} on the classpath (shipped inside the jar)</li>
 * </ol>
 * <p>Individual keys can additionally be overridden with system properties,
 * for example {@code ant run -Ddb.host=192.168.1.20}.</p>
 *
 * <p>The class is a classic lazy singleton: the private constructor loads the
 * configuration and registers the driver, {@link #getInstance()} is the only
 * way to obtain the instance, and {@link #getConnection()} transparently
 * re-opens a connection that the server has dropped.</p>
 *
 * @author INFO5100 Final Project
 */
public final class DBConnection {

    private static DBConnection instance;

    private final Properties config = new Properties();
    private Connection connection;

    /* ------------------------------------------------------------------ */

    private DBConnection() {
        loadConfiguration();
        String driver = get("db.driver", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(driver);
            AppLogger.info("JDBC driver loaded: " + driver);
        } catch (ClassNotFoundException ex) {
            // Not fatal on its own: JDBC 4 drivers register themselves through
            // the service loader, so the connection attempt may still succeed.
            AppLogger.warn("Driver class " + driver + " not found on the classpath. "
                    + "Run 'ant resolve-driver' to download MySQL Connector/J.");
        }
    }

    /**
     * @return the single instance, created on first use
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /* --------------------------- configuration -------------------------- */

    private void loadConfiguration() {
        boolean loaded = false;

        String explicit = System.getProperty("db.config");
        if (explicit != null) {
            loaded = loadFrom(new File(explicit));
        }
        if (!loaded) {
            loaded = loadFrom(new File("db.properties"));
        }
        if (!loaded) {
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in != null) {
                    config.load(in);
                    loaded = true;
                    AppLogger.info("Database configuration loaded from the classpath.");
                }
            } catch (IOException ex) {
                AppLogger.error("Unable to read db.properties from the classpath", ex);
            }
        }
        if (!loaded) {
            AppLogger.warn("No db.properties found - falling back to built-in defaults.");
        }
    }

    private boolean loadFrom(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        try (InputStream in = new FileInputStream(file)) {
            config.load(in);
            AppLogger.info("Database configuration loaded from " + file.getAbsolutePath());
            return true;
        } catch (IOException ex) {
            AppLogger.error("Unable to read " + file, ex);
            return false;
        }
    }

    /** System properties win over the file, so values can be overridden on the command line. */
    private String get(String key, String fallback) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }
        return config.getProperty(key, fallback);
    }

    /* ------------------------------- URLs ------------------------------- */

    /**
     * @return the JDBC URL including the schema name
     */
    public String getUrl() {
        String explicit = get("db.url", null);
        if (explicit != null && !explicit.isBlank()) {
            return explicit;
        }
        return baseUrl() + get("db.name", "fitlife_db") + params();
    }

    /**
     * @return the JDBC URL of the server itself, without a schema; used to
     *         create the database when it does not exist yet
     */
    public String getServerUrl() {
        return baseUrl() + params();
    }

    private String baseUrl() {
        return "jdbc:mysql://" + get("db.host", "localhost")
                + ":" + get("db.port", "3306") + "/";
    }

    private String params() {
        String params = get("db.params", "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        return (params == null || params.isBlank()) ? "" : "?" + params;
    }

    public String getUser() {
        return get("db.user", "root");
    }

    public String getPassword() {
        return get("db.password", "root");
    }

    public String getDatabaseName() {
        return get("db.name", "fitlife_db");
    }

    public boolean isAutoInitEnabled() {
        return Boolean.parseBoolean(get("db.autoInit", "true"));
    }

    /* ----------------------------- connection ---------------------------- */

    /**
     * Returns a live connection, opening or re-opening it when necessary.
     *
     * @return an open {@link Connection}
     * @throws SQLException when the database cannot be reached
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(3)) {
            connection = DriverManager.getConnection(getUrl(), getUser(), getPassword());
            connection.setAutoCommit(true);
            AppLogger.info("Opened connection to " + getUrl());
        }
        return connection;
    }

    /**
     * Opens a connection to the server without selecting a schema.
     *
     * @return a new connection the caller must close
     * @throws SQLException when the server cannot be reached
     */
    public Connection openServerConnection() throws SQLException {
        return DriverManager.getConnection(getServerUrl(), getUser(), getPassword());
    }

    /**
     * @return {@code true} when the configured database answers
     */
    public boolean testConnection() {
        try {
            return getConnection().isValid(3);
        } catch (SQLException ex) {
            AppLogger.error("Connection test failed", ex);
            return false;
        }
    }

    /**
     * @return a short description for the status bar, e.g. {@code root@localhost:3306/fitlife_db}
     */
    public String describe() {
        return getUser() + "@" + get("db.host", "localhost") + ":"
                + get("db.port", "3306") + "/" + getDatabaseName();
    }

    /** Closes the shared connection; called when the application exits. */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                AppLogger.info("Database connection closed.");
            } catch (SQLException ex) {
                AppLogger.error("Error while closing the connection", ex);
            } finally {
                connection = null;
            }
        }
    }
}
