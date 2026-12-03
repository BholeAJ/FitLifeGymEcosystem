package com.fitlife.model.enums;

/**
 * Outcome of a medical assessment carried out by the healthcare enterprise.
 *
 * @author INFO5100 Final Project
 */
public enum ClearanceStatus {

    PENDING("Pending"),
    CLEARED("Cleared"),
    CLEARED_WITH_RESTRICTIONS("Cleared with restrictions"),
    NOT_CLEARED("Not cleared");

    private final String label;

    ClearanceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} when the member may train, possibly with limits
     */
    public boolean allowsTraining() {
        return this == CLEARED || this == CLEARED_WITH_RESTRICTIONS;
    }

    public static ClearanceStatus fromDb(String value) {
        return EnumUtil.parse(ClearanceStatus.class, value, PENDING);
    }

    @Override
    public String toString() {
        return label;
    }
}
