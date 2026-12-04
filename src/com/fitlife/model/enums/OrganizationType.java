package com.fitlife.model.enums;

/**
 * Functional unit inside an enterprise. The type determines which work
 * request queue the organization owns.
 *
 * @author INFO5100 Final Project
 */
public enum OrganizationType {

    SYSTEM_ADMIN("Ecosystem Administration"),
    MEMBERSHIP("Membership & Front Desk"),
    TRAINING("Personal Training"),
    MAINTENANCE("Facility Maintenance"),
    MEDICAL_CLEARANCE("Medical Clearance"),
    PHYSIOTHERAPY("Physiotherapy & Rehab");

    private final String label;

    OrganizationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static OrganizationType fromDb(String value) {
        return EnumUtil.parse(OrganizationType.class, value, MEMBERSHIP);
    }

    @Override
    public String toString() {
        return label;
    }
}
