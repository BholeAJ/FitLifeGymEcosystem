package com.fitlife.model;

import java.math.BigDecimal;

/**
 * A subscription product offered by the gym enterprise.
 *
 * @author INFO5100 Final Project
 */
public class MembershipPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String planName;
    private BigDecimal price = BigDecimal.ZERO;
    private int durationMonths = 1;
    private String description;
    private boolean active = true;

    public MembershipPlan() {
    }

    public MembershipPlan(String planName, BigDecimal price, int durationMonths) {
        this.planName = planName;
        this.price = price;
        this.durationMonths = durationMonths;
    }

    @Override
    public String getDisplayName() {
        return planName + " ($" + price + " / " + durationMonths + " mo)";
    }

    @Override
    public String getAuditSummary() {
        return "Plan " + planName + " (#" + getId() + ")";
    }

    /**
     * @return the price expressed per month, useful for the comparison chart
     */
    public BigDecimal getMonthlyPrice() {
        if (durationMonths <= 0 || price == null) {
            return BigDecimal.ZERO;
        }
        return price.divide(BigDecimal.valueOf(durationMonths), 2, java.math.RoundingMode.HALF_UP);
    }

    /* ------------------------------ accessors ---------------------------- */

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price == null ? BigDecimal.ZERO : price;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
