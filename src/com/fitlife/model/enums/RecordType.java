package com.fitlife.model.enums;

/**
 * Kind of clinical record stored for a member.
 *
 * @author INFO5100 Final Project
 */
public enum RecordType {

    CLEARANCE("Pre-exercise clearance"),
    PHYSIO_ASSESSMENT("Physiotherapy assessment");

    private final String label;

    RecordType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static RecordType fromDb(String value) {
        return EnumUtil.parse(RecordType.class, value, CLEARANCE);
    }

    @Override
    public String toString() {
        return label;
    }
}
