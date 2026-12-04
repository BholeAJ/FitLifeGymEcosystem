package com.fitlife.model.enums;

/**
 * Null-safe conversion between database strings and enum constants.
 *
 * @author INFO5100 Final Project
 */
public final class EnumUtil {

    private EnumUtil() {
    }

    /**
     * @param type     the enum class
     * @param value    the value read from the database
     * @param fallback returned when {@code value} is null, blank or unknown
     * @param <E>      the enum type
     * @return the matching constant or {@code fallback}
     */
    public static <E extends Enum<E>> E parse(Class<E> type, String value, E fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    /**
     * @param constant an enum constant, may be {@code null}
     * @return the constant's name, or {@code null}
     */
    public static String nameOf(Enum<?> constant) {
        return constant == null ? null : constant.name();
    }
}
