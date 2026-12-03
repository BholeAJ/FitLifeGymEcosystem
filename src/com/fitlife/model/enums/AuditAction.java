package com.fitlife.model.enums;

/**
 * The operations recorded in {@code audit_log}.
 *
 * @author INFO5100 Final Project
 */
public enum AuditAction {

    CREATE("Create"),
    READ("Read"),
    UPDATE("Update"),
    DELETE("Delete"),
    LOGIN("Login"),
    LOGOUT("Logout");

    private final String label;

    AuditAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AuditAction fromDb(String value) {
        return EnumUtil.parse(AuditAction.class, value, READ);
    }

    @Override
    public String toString() {
        return label;
    }
}
