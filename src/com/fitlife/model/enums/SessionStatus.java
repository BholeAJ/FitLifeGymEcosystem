package com.fitlife.model.enums;

/**
 * Lifecycle state of a personal-training appointment.
 *
 * @author INFO5100 Final Project
 */
public enum SessionStatus {

    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    NO_SHOW("No show");

    private final String label;

    SessionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SessionStatus fromDb(String value) {
        return EnumUtil.parse(SessionStatus.class, value, SCHEDULED);
    }

    @Override
    public String toString() {
        return label;
    }
}
