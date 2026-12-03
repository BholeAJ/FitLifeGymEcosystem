package com.fitlife.model.enums;

/**
 * Lifecycle state of a member's subscription.
 *
 * @author INFO5100 Final Project
 */
public enum MembershipStatus {

    PENDING("Pending approval"),
    ACTIVE("Active"),
    EXPIRED("Expired"),
    CANCELLED("Cancelled");

    private final String label;

    MembershipStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static MembershipStatus fromDb(String value) {
        return EnumUtil.parse(MembershipStatus.class, value, PENDING);
    }

    @Override
    public String toString() {
        return label;
    }
}
