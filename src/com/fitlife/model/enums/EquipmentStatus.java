package com.fitlife.model.enums;

/**
 * Operational state of a piece of gym equipment.
 *
 * @author INFO5100 Final Project
 */
public enum EquipmentStatus {

    OPERATIONAL("Operational"),
    UNDER_MAINTENANCE("Under maintenance"),
    OUT_OF_SERVICE("Out of service"),
    RETIRED("Retired");

    private final String label;

    EquipmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} when members may use the machine
     */
    public boolean isUsable() {
        return this == OPERATIONAL;
    }

    public static EquipmentStatus fromDb(String value) {
        return EnumUtil.parse(EquipmentStatus.class, value, OPERATIONAL);
    }

    @Override
    public String toString() {
        return label;
    }
}
