package com.fitlife.model.enums;

/**
 * The five kinds of work request that carry communication through the
 * ecosystem. Each constant maps to one concrete subclass of
 * {@code com.fitlife.model.WorkRequest} and knows whether the exchange
 * crosses an enterprise boundary.
 *
 * @author INFO5100 Final Project
 */
public enum RequestType {

    /** Member -> Membership & Front Desk (inside FitLife Gym Network). */
    MEMBERSHIP("Membership", false),
    /** Member -> Personal Training Studio (inside FitLife Gym Network). */
    PERSONAL_TRAINING("Personal Training", false),
    /** FitLife Gym Network -> MedCheck Sports Clinic (crosses enterprises). */
    MEDICAL_CLEARANCE("Medical Clearance", true),
    /** FitLife Gym Network -> MedCheck Sports Clinic (crosses enterprises). */
    PHYSIO_REFERRAL("Physiotherapy Referral", true),
    /** Trainer/Member -> Facility Maintenance (inside FitLife Gym Network). */
    EQUIPMENT_MAINTENANCE("Equipment Maintenance", false);

    private final String label;
    private final boolean crossEnterprise;

    RequestType(String label, boolean crossEnterprise) {
        this.label = label;
        this.crossEnterprise = crossEnterprise;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} when this request type is exchanged between two
     *         different enterprises
     */
    public boolean isCrossEnterprise() {
        return crossEnterprise;
    }

    /**
     * @return the organization type that owns the queue for this request
     */
    public OrganizationType targetOrganizationType() {
        switch (this) {
            case MEMBERSHIP:
                return OrganizationType.MEMBERSHIP;
            case PERSONAL_TRAINING:
                return OrganizationType.TRAINING;
            case MEDICAL_CLEARANCE:
                return OrganizationType.MEDICAL_CLEARANCE;
            case PHYSIO_REFERRAL:
                return OrganizationType.PHYSIOTHERAPY;
            case EQUIPMENT_MAINTENANCE:
            default:
                return OrganizationType.MAINTENANCE;
        }
    }

    public static RequestType fromDb(String value) {
        return EnumUtil.parse(RequestType.class, value, MEMBERSHIP);
    }

    @Override
    public String toString() {
        return label;
    }
}
