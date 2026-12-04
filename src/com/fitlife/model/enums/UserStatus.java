package com.fitlife.model.enums;

/**
 * Lifecycle state of a login account.
 *
 * @author INFO5100 Final Project
 */
public enum UserStatus {

    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended");

    private final String label;

    UserStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} when the account is allowed to sign in
     */
    public boolean canLogin() {
        return this == ACTIVE;
    }

    public static UserStatus fromDb(String value) {
        return EnumUtil.parse(UserStatus.class, value, ACTIVE);
    }

    @Override
    public String toString() {
        return label;
    }
}
