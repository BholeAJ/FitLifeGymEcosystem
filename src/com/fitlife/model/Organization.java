package com.fitlife.model;

import com.fitlife.model.enums.OrganizationType;

/**
 * A department inside an {@link Enterprise}.
 *
 * <p>An organization owns a work-request queue: every request is addressed to
 * an organization first and is only assigned to an individual once a member of
 * that team picks it up.</p>
 *
 * @author INFO5100 Final Project
 */
public class Organization extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int enterpriseId;
    private String name;
    private OrganizationType organizationType = OrganizationType.MEMBERSHIP;
    private String description;

    /** Populated by the DAO join; not a column of its own. */
    private String enterpriseName;

    public Organization() {
    }

    public Organization(int enterpriseId, String name, OrganizationType organizationType) {
        this.enterpriseId = enterpriseId;
        this.name = name;
        this.organizationType = organizationType;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    /**
     * @return e.g. {@code FitLife Gym Network / Personal Training Studio}
     */
    public String getQualifiedName() {
        return (enterpriseName == null ? "" : enterpriseName + " / ") + name;
    }

    @Override
    public String getAuditSummary() {
        return "Organization " + name + " (#" + getId() + ")";
    }

    /**
     * Combo boxes show the enterprise as well, so the user can tell the two
     * "Front Desk" style names apart.
     *
     * @return the qualified name
     */
    @Override
    public String toString() {
        return getQualifiedName();
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(int enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public OrganizationType getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(OrganizationType organizationType) {
        this.organizationType = organizationType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEnterpriseName() {
        return enterpriseName;
    }

    public void setEnterpriseName(String enterpriseName) {
        this.enterpriseName = enterpriseName;
    }
}
