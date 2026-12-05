package com.fitlife.db;

import com.fitlife.util.AppLogger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates the schema and loads the demo data the first time the application
 * runs against an empty MySQL server.
 *
 * <p>The SQL is not duplicated in Java: {@code database/schema.sql} and
 * {@code database/seed_data.sql} are the single source of truth. They are
 * copied onto the classpath at build time (see {@code nbproject/build-impl.xml})
 * and are also looked up on disk so the behaviour is the same when the project
 * is run from an IDE.</p>
 *
 * @author INFO5100 Final Project
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    /**
     * Makes sure the database exists and contains its tables.
     *
     * @return {@code true} when the database is ready to use
     * @throws SQLException when the server cannot be reached at all
     */
    public static boolean ensureReady() throws SQLException {
        DBConnection db = DBConnection.getInstance();

        if (!db.isAutoInitEnabled()) {
            return tablesExist(db);
        }
        createDatabaseIfMissing(db);

        if (tablesExist(db)) {
            AppLogger.info("Database '" + db.getDatabaseName() + "' is ready.");
            return true;
        }

        AppLogger.warn("Database '" + db.getDatabaseName()
                + "' has no tables - creating the schema and loading demo data.");
        String schema = readScript("schema.sql");
        String seed = readScript("seed_data.sql");
        if (schema == null) {
            AppLogger.error("schema.sql could not be located; "
                    + "run it manually from the database/ folder.", null);
            return false;
        }
        execute(db, schema);
        if (seed != null) {
            execute(db, seed);
        }
        AppLogger.info("Schema created and demo data loaded.");
        return tablesExist(db);
    }

    /* ------------------------------------------------------------------ */

    private static void createDatabaseIfMissing(DBConnection db) {
        try (Connection serverConnection = db.openServerConnection();
             Statement statement = serverConnection.createStatement()) {
            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS `" + db.getDatabaseName() + "` "
                            + "DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ex) {
            // The account may not be allowed to create schemas; that is fine
            // as long as a DBA created the database beforehand.
            AppLogger.warn("Could not create the database automatically: " + ex.getMessage());
        }
    }

    private static boolean tablesExist(DBConnection db) {
        try {
            Connection connection = db.getConnection();
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(connection.getCatalog(), null,
                    "user_account", new String[]{"TABLE"})) {
                return rs.next();
            }
        } catch (SQLException ex) {
            AppLogger.warn("Table check failed: " + ex.getMessage());
            return false;
        }
    }

    /* --------------------------- script loading -------------------------- */

    private static String readScript(String name) {
        // 1. classpath (copied into the jar by the Ant build)
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream("/sql/" + name)) {
            if (in != null) {
                return readAll(in);
            }
        } catch (IOException ex) {
            AppLogger.error("Could not read /sql/" + name + " from the classpath", ex);
        }
        // 2. common locations on disk
        String[] candidates = {
                "database/" + name,
                "../database/" + name,
                "../../database/" + name,
                name
        };
        for (String candidate : candidates) {
            File file = new File(candidate);
            if (file.isFile()) {
                try (InputStream in = new FileInputStream(file)) {
                    AppLogger.info("Using SQL script " + file.getAbsolutePath());
                    return readAll(in);
                } catch (IOException ex) {
                    AppLogger.error("Could not read " + file, ex);
                }
            }
        }
        return null;
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static void execute(DBConnection db, String script) throws SQLException {
        try (Statement statement = db.getConnection().createStatement()) {
            for (String sql : splitStatements(script)) {
                statement.execute(sql);
            }
        }
    }

    /**
     * Splits a SQL script into individual statements.
     *
     * <p>The splitter is quote aware, so a semicolon inside a string literal
     * (for example a recommendation such as
     * {@code 'Avoid maximal lifts; keep heart rate low'}) does not terminate
     * the statement. Line comments ({@code --}, {@code #}) and block comments
     * are stripped.</p>
     *
     * @param script the whole script
     * @return the statements, in order, without trailing semicolons
     */
    static List<String> splitStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;
        boolean inBacktick = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            char next = (i + 1 < script.length()) ? script.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    current.append(c);
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }
            if (!inSingle && !inDouble && !inBacktick) {
                if (c == '-' && next == '-') {
                    inLineComment = true;
                    i++;
                    continue;
                }
                if (c == '#') {
                    inLineComment = true;
                    continue;
                }
                if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++;
                    continue;
                }
                if (c == ';') {
                    addStatement(statements, current);
                    current.setLength(0);
                    continue;
                }
            }

            if (c == '\'' && !inDouble && !inBacktick) {
                // '' inside a literal is an escaped quote
                if (inSingle && next == '\'') {
                    current.append(c).append(next);
                    i++;
                    continue;
                }
                inSingle = !inSingle;
            } else if (c == '"' && !inSingle && !inBacktick) {
                inDouble = !inDouble;
            } else if (c == '`' && !inSingle && !inDouble) {
                inBacktick = !inBacktick;
            } else if (c == '\\' && (inSingle || inDouble)) {
                // backslash escape: copy the escaped character verbatim
                current.append(c);
                if (next != '\0') {
                    current.append(next);
                    i++;
                }
                continue;
            }
            current.append(c);
        }
        addStatement(statements, current);
        return statements;
    }

    private static void addStatement(List<String> target, StringBuilder buffer) {
        String sql = buffer.toString().trim();
        if (!sql.isEmpty()) {
            target.add(sql);
        }
    }
}
