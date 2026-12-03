package com.fitlife.util;

import java.util.regex.Pattern;

/**
 * Input validation used by every form in the application.
 *
 * <p>Each {@code require*} method throws {@link ValidationException} with a
 * message that is shown directly to the user, which keeps the Swing dialogs
 * free of validation logic.</p>
 *
 * @author INFO5100 Final Project
 */
public final class Validator {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE =
            Pattern.compile("^[+]?[0-9 ()\\-]{7,25}$");
    private static final Pattern USERNAME =
            Pattern.compile("^[A-Za-z0-9._-]{3,30}$");

    private Validator() {
    }

    /** Thrown when user input fails a validation rule. */
    public static class ValidationException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public ValidationException(String message) {
            super(message);
        }
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    public static String requireText(String value, String fieldName, int maxLength) {
        String text = requireText(value, fieldName);
        if (text.length() > maxLength) {
            throw new ValidationException(
                    fieldName + " must be at most " + maxLength + " characters.");
        }
        return text;
    }

    public static String requireEmail(String value, String fieldName) {
        String text = requireText(value, fieldName);
        if (!EMAIL.matcher(text).matches()) {
            throw new ValidationException(fieldName + " is not a valid e-mail address.");
        }
        return text;
    }

    public static String optionalPhone(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String text = value.trim();
        if (!PHONE.matcher(text).matches()) {
            throw new ValidationException(fieldName + " is not a valid phone number.");
        }
        return text;
    }

    public static String requireUsername(String value) {
        String text = requireText(value, "Username");
        if (!USERNAME.matcher(text).matches()) {
            throw new ValidationException(
                    "Username must be 3-30 characters: letters, digits, dot, dash or underscore.");
        }
        return text;
    }

    public static String requirePassword(String value) {
        if (value == null || value.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
        return value;
    }

    public static int requireInt(String value, String fieldName) {
        String text = requireText(value, fieldName);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
    }

    public static int requirePositiveInt(String value, String fieldName) {
        int number = requireInt(value, fieldName);
        if (number <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
        return number;
    }

    public static double requirePositiveDecimal(String value, String fieldName) {
        String text = requireText(value, fieldName);
        double number;
        try {
            number = Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a number.");
        }
        if (number < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return number;
    }

    /**
     * @param value      text to convert, may be blank
     * @param fieldName  label used in the error message
     * @return the parsed value, or {@code null} when the text is blank
     */
    public static Integer optionalInt(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return requireInt(value, fieldName);
    }

    public static Double optionalDecimal(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return requirePositiveDecimal(value, fieldName);
    }

    public static void requireTrue(boolean condition, String message) {
        if (!condition) {
            throw new ValidationException(message);
        }
    }
}
