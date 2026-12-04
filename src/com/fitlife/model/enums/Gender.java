package com.fitlife.model.enums;

/**
 * Gender recorded on a person's profile.
 *
 * @author INFO5100 Final Project
 */
public enum Gender {

    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other"),
    UNDISCLOSED("Prefer not to say");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Gender fromDb(String value) {
        return EnumUtil.parse(Gender.class, value, UNDISCLOSED);
    }

    @Override
    public String toString() {
        return label;
    }
}
