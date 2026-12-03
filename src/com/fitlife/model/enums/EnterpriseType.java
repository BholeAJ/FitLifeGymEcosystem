package com.fitlife.model.enums;

/**
 * Kind of enterprise participating in the ecosystem.
 *
 * @author INFO5100 Final Project
 */
public enum EnterpriseType {

    /** A gym business (FitLife Gym Network). */
    FITNESS("Fitness"),
    /** A clinical provider (MedCheck Sports Clinic). */
    HEALTHCARE("Healthcare"),
    /** The platform operator that governs the ecosystem itself. */
    SYSTEM("Platform");

    private final String label;

    EnterpriseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static EnterpriseType fromDb(String value) {
        return EnumUtil.parse(EnterpriseType.class, value, FITNESS);
    }

    @Override
    public String toString() {
        return label;
    }
}
