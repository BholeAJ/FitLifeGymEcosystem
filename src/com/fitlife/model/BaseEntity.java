package com.fitlife.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Root of the entity hierarchy.
 *
 * <p>Every persistent object has a surrogate integer primary key and a
 * creation timestamp, so those two members plus identity semantics are
 * factored out here rather than repeated in each entity.</p>
 *
 * @author INFO5100 Final Project
 */
public abstract class BaseEntity implements Serializable, Auditable {

    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDateTime createdDate;

    protected BaseEntity() {
    }

    protected BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * @return {@code true} once the row exists in the database
     */
    public boolean isPersisted() {
        return id > 0;
    }

    /**
     * @return the label shown for this record in combo boxes and tables
     */
    public abstract String getDisplayName();

    /* ----------------------------- Auditable ----------------------------- */

    @Override
    public String getAuditEntityName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getAuditEntityId() {
        return id;
    }

    /* ------------------------------ identity ----------------------------- */

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BaseEntity that = (BaseEntity) other;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass().getName(), id);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
