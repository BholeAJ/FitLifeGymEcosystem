package com.fitlife;

import com.fitlife.db.DBConnection;
import com.fitlife.db.DatabaseInitializer;
import com.fitlife.ui.LoginFrame;
import com.fitlife.ui.UITheme;
import com.fitlife.util.AppLogger;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

/**
 * Entry point of the FitLife Gym Ecosystem desktop application.
 *
 * <p>Start-up sequence:</p>
 * <ol>
 *   <li>install the look and feel</li>
 *   <li>verify the MySQL connection and, if the schema is missing, create it
 *       and load the demo data</li>
 *   <li>show the sign-in window on the event dispatch thread</li>
 * </ol>
 *
 * @author INFO5100 Final Project
 */
public final class Main {

    private Main() {
    }

    /**
     * @param args not used
     */
    public static void main(String[] args) {
        AppLogger.info("Starting FitLife Gym Ecosystem ...");
        UITheme.install();
        installCrashHandler();

        if (!prepareDatabase()) {
            System.exit(1);
            return;
        }
        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> DBConnection.getInstance().close(), "db-shutdown"));

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /**
     * Connects to MySQL and bootstraps the schema when necessary.
     *
     * @return {@code true} when the application can continue
     */
    private static boolean prepareDatabase() {
        DBConnection db = DBConnection.getInstance();
        try {
            if (DatabaseInitializer.ensureReady()) {
                AppLogger.info("Connected to " + db.describe());
                return true;
            }
            showStartupError("The database '" + db.getDatabaseName()
                    + "' is reachable but has no tables.\n\n"
                    + "Load database/schema.sql and database/seed_data.sql, then start again.");
            return false;
        } catch (SQLException | RuntimeException ex) {
            AppLogger.error("Database start-up failed", ex);
            showStartupError("FitLife could not reach MySQL at " + db.describe() + ".\n\n"
                    + ex.getMessage() + "\n\n"
                    + "Start the database with:\n"
                    + "    cd database && docker compose up -d\n"
                    + "or run 'ant db-up' from the project folder.\n\n"
                    + "Connection settings live in src/db.properties.");
            return false;
        }
    }

    private static void showStartupError(String message) {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println(message);
            return;
        }
        JOptionPane.showMessageDialog(null, message,
                "FitLife - cannot start", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Catches anything that escapes an event handler so the user sees a
     * dialog instead of the application appearing to freeze.
     */
    private static void installCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            AppLogger.error("Uncaught error on " + thread.getName(), error);
            if (!java.awt.GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null,
                        "Unexpected error:\n\n" + error,
                        "FitLife", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
