package com.fitlife.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Conversion helpers between {@code java.time} types, {@code java.sql} types
 * and the display strings used in the Swing tables and forms.
 *
 * @author INFO5100 Final Project
 */
public final class DateUtil {

    /** Display/entry pattern for a calendar date. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Display/entry pattern for a timestamp. */
    public static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() {
    }

    /* ----------------------------- formatting ---------------------------- */

    public static String format(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMAT);
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_FORMAT);
    }

    /* ------------------------------ parsing ------------------------------ */

    /**
     * @param text a date written as {@code yyyy-MM-dd}
     * @return the parsed date, or {@code null} when the text is blank
     * @throws IllegalArgumentException when the text cannot be parsed
     */
    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid date '" + text + "'. Expected format yyyy-MM-dd.", ex);
        }
    }

    /**
     * Accepts both {@code yyyy-MM-dd HH:mm} and {@code yyyy-MM-dd}
     * (the latter is interpreted as midnight).
     *
     * @param text the text to parse
     * @return the parsed timestamp, or {@code null} when the text is blank
     * @throws IllegalArgumentException when the text cannot be parsed
     */
    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String value = text.trim();
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMAT);
        } catch (DateTimeParseException ignored) {
            LocalDate date = parseDate(value);
            return date == null ? null : date.atStartOfDay();
        }
    }

    /* --------------------------- SQL conversions -------------------------- */

    public static java.sql.Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }

    public static java.sql.Timestamp toSqlTimestamp(LocalDateTime dateTime) {
        return dateTime == null ? null : java.sql.Timestamp.valueOf(dateTime);
    }

    public static LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    public static LocalDateTime toLocalDateTime(java.sql.Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    /* ------------------------------ helpers ------------------------------ */

    /**
     * @param dateOfBirth the date of birth, may be {@code null}
     * @return the age in whole years, or {@code 0} when unknown
     */
    public static int age(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return 0;
        }
        return java.time.Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
