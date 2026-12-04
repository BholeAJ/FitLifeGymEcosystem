package com.fitlife.model.enums;

import java.awt.Color;

/**
 * Workflow state of a work request.
 *
 * <p>Each constant carries the colour used by the table renderers so the
 * status badge styling lives in exactly one place.</p>
 *
 * @author INFO5100 Final Project
 */
public enum RequestStatus {

    PENDING("Pending", new Color(0xB4, 0x6A, 0x00)),
    IN_PROGRESS("In progress", new Color(0x1B, 0x5E, 0xA8)),
    APPROVED("Approved", new Color(0x1E, 0x7A, 0x3C)),
    REJECTED("Rejected", new Color(0xB3, 0x26, 0x1E)),
    COMPLETED("Completed", new Color(0x1E, 0x7A, 0x3C)),
    CANCELLED("Cancelled", new Color(0x6B, 0x6B, 0x6B));

    private final String label;
    private final transient Color color;

    RequestStatus(String label, Color color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    /**
     * @return {@code true} when the request still needs attention
     */
    public boolean isOpen() {
        return this == PENDING || this == IN_PROGRESS;
    }

    /**
     * @return {@code true} when no further transition is possible
     */
    public boolean isTerminal() {
        return !isOpen();
    }

    public static RequestStatus fromDb(String value) {
        return EnumUtil.parse(RequestStatus.class, value, PENDING);
    }

    @Override
    public String toString() {
        return label;
    }
}
