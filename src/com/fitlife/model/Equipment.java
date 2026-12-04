package com.fitlife.model;

import com.fitlife.model.enums.EquipmentStatus;

import java.time.LocalDate;

/**
 * A machine on the gym floor, owned by one {@link Organization}.
 *
 * @author INFO5100 Final Project
 */
public class Equipment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int organizationId;
    private String name;
    private String category;
    private String serialNo;
    private LocalDate purchaseDate;
    private EquipmentStatus status = EquipmentStatus.OPERATIONAL;
    private LocalDate lastServiceDate;

    /* ---- populated by DAO joins ---- */
    private String organizationName;

    @Override
    public String getDisplayName() {
        return name + " [" + serialNo + "]";
    }

    @Override
    public String getAuditSummary() {
        return "Equipment " + getDisplayName() + " (#" + getId() + ")";
    }

    /**
     * @return days since the last service, or {@code -1} when never serviced
     */
    public long getDaysSinceService() {
        if (lastServiceDate == null) {
            return -1;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(lastServiceDate, LocalDate.now());
    }

    /**
     * @return {@code true} when the machine has not been serviced for more
     *         than 120 days
     */
    public boolean isServiceOverdue() {
        return getDaysSinceService() > 120;
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public LocalDate getLastServiceDate() {
        return lastServiceDate;
    }

    public void setLastServiceDate(LocalDate lastServiceDate) {
        this.lastServiceDate = lastServiceDate;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
}
