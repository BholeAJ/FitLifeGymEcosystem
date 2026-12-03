package com.fitlife.model.enums;

/**
 * The role a user plays inside the ecosystem. The role decides which
 * dashboard is shown after login and which work requests the user may raise
 * or action.
 *
 * <p>Two administrative roles and six operational roles are modelled; the
 * project brief requires at least two of each kind.</p>
 *
 * @author INFO5100 Final Project
 */
public enum UserRole {

    /** Ecosystem-wide administrator (platform governance). */
    SYSTEM_ADMIN("System Administrator", true),
    /** Administrator of the FitLife Gym Network enterprise. */
    GYM_ADMIN("Gym Administrator", true),
    /** Administrator of the MedCheck Sports Clinic enterprise. */
    CLINIC_ADMIN("Clinic Administrator", true),
    /** A gym member - the subject of most of the work in the ecosystem. */
    MEMBER("Member", false),
    /** A certified personal trainer. */
    TRAINER("Personal Trainer", false),
    /** A physician who issues pre-exercise medical clearance. */
    DOCTOR("Physician", false),
    /** A physiotherapist who assesses and rehabilitates injuries. */
    PHYSIOTHERAPIST("Physiotherapist", false),
    /** Facility staff who service the gym equipment. */
    MAINTENANCE_STAFF("Maintenance Staff", false);

    private final String label;
    private final boolean administrative;

    UserRole(String label, boolean administrative) {
        this.label = label;
        this.administrative = administrative;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} for the administrative roles
     */
    public boolean isAdministrative() {
        return administrative;
    }

    /**
     * @return {@code true} when the role belongs to the healthcare enterprise
     */
    public boolean isClinical() {
        return this == DOCTOR || this == PHYSIOTHERAPIST || this == CLINIC_ADMIN;
    }

    public static UserRole fromDb(String value) {
        return EnumUtil.parse(UserRole.class, value, MEMBER);
    }

    @Override
    public String toString() {
        return label;
    }
}
