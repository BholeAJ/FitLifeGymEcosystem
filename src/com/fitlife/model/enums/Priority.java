package com.fitlife.model.enums;

/**
 * Urgency attached to a work request; drives the default sort order of the
 * work queues.
 *
 * @author INFO5100 Final Project
 */
public enum Priority {

    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4);

    private final String label;
    private final int weight;

    Priority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    public static Priority fromDb(String value) {
        return EnumUtil.parse(Priority.class, value, MEDIUM);
    }

    @Override
    public String toString() {
        return label;
    }
}
