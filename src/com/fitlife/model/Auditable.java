package com.fitlife.model;

/**
 * Implemented by every entity whose create/update/delete operations are
 * written to {@code audit_log}.
 *
 * <p>The default methods mean a concrete entity normally inherits the correct
 * behaviour from {@link BaseEntity} and only overrides
 * {@link #getAuditSummary()} when a richer description is useful.</p>
 *
 * @author INFO5100 Final Project
 */
public interface Auditable {

    /**
     * @return the logical entity name written to the audit trail
     */
    String getAuditEntityName();

    /**
     * @return the primary key written to the audit trail
     */
    int getAuditEntityId();

    /**
     * @return a short human-readable description of the record
     */
    default String getAuditSummary() {
        return getAuditEntityName() + " #" + getAuditEntityId();
    }
}
