package com.fitlife.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Very small console logger. Keeping it in one place means the rest of the
 * code never calls {@code System.out} directly and the output format stays
 * consistent during the demo.
 *
 * @author INFO5100 Final Project
 */
public final class AppLogger {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private AppLogger() {
    }

    public static void info(String message) {
        write("INFO ", message);
    }

    public static void warn(String message) {
        write("WARN ", message);
    }

    public static void error(String message, Throwable cause) {
        write("ERROR", message + (cause == null ? "" : " :: " + cause));
    }

    public static void sql(String statement) {
        write("SQL  ", statement);
    }

    private static void write(String level, String message) {
        System.out.println("[" + LocalDateTime.now().format(STAMP) + "] "
                + level + " | " + message);
    }
}
