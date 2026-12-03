package com.fitlife.model;

import com.fitlife.model.enums.EnterpriseType;

/**
 * A participating business in the ecosystem.
 *
 * <p>The solution models three: <em>FitLife Gym Network</em> (fitness),
 * <em>MedCheck Sports Clinic</em> (healthcare) and the platform operator that
 * governs the system itself. The first two exchange work requests across the
 * enterprise boundary, which is what makes the ecosystem more than a single
 * company's internal tool.</p>
 *
 * @author INFO5100 Final Project
 */
public class Enterprise extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String name;
    private EnterpriseType enterpriseType = EnterpriseType.FITNESS;
    private String address;
    private String contactEmail;
    private String contactPhone;

    public Enterprise() {
    }

    public Enterprise(String name, EnterpriseType enterpriseType) {
        this.name = name;
        this.enterpriseType = enterpriseType;
    }

    @Override
    public String getDisplayName() {
        return name;
    }

    @Override
    public String getAuditSummary() {
        return "Enterprise " + name + " (#" + getId() + ")";
    }

    /**
     * @return {@code true} for enterprises that take part in the business
     *         workflow (i.e. not the platform operator)
     */
    public boolean isOperational() {
        return enterpriseType != EnterpriseType.SYSTEM;
    }

    /* ------------------------------ accessors ---------------------------- */

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EnterpriseType getEnterpriseType() {
        return enterpriseType;
    }

    public void setEnterpriseType(EnterpriseType enterpriseType) {
        this.enterpriseType = enterpriseType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
}
