package com.fitlife.model;

import com.fitlife.model.enums.MembershipStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A member's subscription to a {@link MembershipPlan}.
 *
 * @author INFO5100 Final Project
 */
public class Membership extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int memberUserId;
    private int planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private MembershipStatus status = MembershipStatus.PENDING;
    private BigDecimal amountPaid = BigDecimal.ZERO;

    /* ---- populated by DAO joins ---- */
    private String memberName;
    private String planName;

    @Override
    public String getDisplayName() {
        return (memberName == null ? "Member #" + memberUserId : memberName)
                + " - " + (planName == null ? "Plan #" + planId : planName);
    }

    @Override
    public String getAuditSummary() {
        return "Membership #" + getId() + " for " + getDisplayName();
    }

    /**
     * @return {@code true} when the subscription is active and not past its end date
     */
    public boolean isCurrentlyValid() {
        return status == MembershipStatus.ACTIVE
                && endDate != null
                && !endDate.isBefore(LocalDate.now());
    }

    /**
     * @return whole days until the subscription lapses; negative once expired
     */
    public long getDaysRemaining() {
        if (endDate == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getMemberUserId() {
        return memberUserId;
    }

    public void setMemberUserId(int memberUserId) {
        this.memberUserId = memberUserId;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid == null ? BigDecimal.ZERO : amountPaid;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }
}
