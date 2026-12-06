package com.fitlife.service;

import com.fitlife.dao.MembershipDao;
import com.fitlife.dao.MembershipPlanDao;
import com.fitlife.model.Membership;
import com.fitlife.model.MembershipPlan;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.model.enums.MembershipStatus;
import com.fitlife.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Subscriptions and the plan catalogue.
 *
 * @author INFO5100 Final Project
 */
public class MembershipService {

    private final MembershipDao membershipDao = new MembershipDao();
    private final MembershipPlanDao planDao = new MembershipPlanDao();
    private final AuditService auditService = new AuditService();

    /* ------------------------------- plans ------------------------------- */

    public List<MembershipPlan> findAllPlans() {
        return planDao.findAll();
    }

    public List<MembershipPlan> findActivePlans() {
        return planDao.findActive();
    }

    public MembershipPlan findPlan(int planId) {
        return planDao.findById(planId);
    }

    public MembershipPlan savePlan(MembershipPlan plan) {
        Validator.requireText(plan.getPlanName(), "Plan name", 80);
        Validator.requireTrue(plan.getDurationMonths() > 0,
                "Duration must be at least one month.");
        if (plan.isPersisted()) {
            planDao.update(plan);
            auditService.record(AuditAction.UPDATE, plan, "Plan updated");
        } else {
            planDao.insert(plan);
            auditService.record(AuditAction.CREATE, plan, "Plan created");
        }
        return plan;
    }

    public boolean deletePlan(MembershipPlan plan) {
        boolean removed = planDao.delete(plan.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, plan, "Plan deleted");
        }
        return removed;
    }

    /* ---------------------------- memberships ---------------------------- */

    public List<Membership> findAllMemberships() {
        return membershipDao.findAll();
    }

    public List<Membership> findMembershipsFor(int memberUserId) {
        return membershipDao.findByMember(memberUserId);
    }

    public Membership findActiveMembership(int memberUserId) {
        return membershipDao.findActiveForMember(memberUserId);
    }

    public Membership saveMembership(Membership membership) {
        Validator.requireTrue(membership.getMemberUserId() > 0, "Please choose a member.");
        Validator.requireTrue(membership.getPlanId() > 0, "Please choose a plan.");
        Validator.requireTrue(membership.getStartDate() != null, "Start date is required.");
        Validator.requireTrue(membership.getEndDate() != null, "End date is required.");
        Validator.requireTrue(!membership.getEndDate().isBefore(membership.getStartDate()),
                "The end date cannot be before the start date.");
        if (membership.isPersisted()) {
            membershipDao.update(membership);
            auditService.record(AuditAction.UPDATE, membership, "Membership updated");
        } else {
            membershipDao.insert(membership);
            auditService.record(AuditAction.CREATE, membership, "Membership created");
        }
        return membership;
    }

    public boolean deleteMembership(Membership membership) {
        boolean removed = membershipDao.delete(membership.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, membership, "Membership deleted");
        }
        return removed;
    }

    /**
     * Activates (or creates) a subscription when a membership work request is
     * approved by the front desk.
     *
     * @param memberUserId the member
     * @param planId       the chosen plan
     * @return the activated subscription
     */
    public Membership activateForMember(int memberUserId, int planId) {
        MembershipPlan plan = planDao.findById(planId);
        Validator.requireTrue(plan != null, "The requested membership plan no longer exists.");

        Membership membership = findPendingForMember(memberUserId, planId);
        if (membership == null) {
            membership = new Membership();
            membership.setMemberUserId(memberUserId);
            membership.setPlanId(planId);
            membership.setStartDate(LocalDate.now());
        }
        LocalDate start = membership.getStartDate() == null ? LocalDate.now() : membership.getStartDate();
        membership.setStartDate(start);
        membership.setEndDate(start.plusMonths(plan.getDurationMonths()));
        membership.setStatus(MembershipStatus.ACTIVE);
        membership.setAmountPaid(plan.getPrice());

        if (membership.isPersisted()) {
            membershipDao.update(membership);
            auditService.record(AuditAction.UPDATE, membership,
                    "Membership activated on plan " + plan.getPlanName());
        } else {
            membershipDao.insert(membership);
            auditService.record(AuditAction.CREATE, membership,
                    "Membership created and activated on plan " + plan.getPlanName());
        }
        return membership;
    }

    private Membership findPendingForMember(int memberUserId, int planId) {
        for (Membership membership : membershipDao.findByMember(memberUserId)) {
            if (membership.getStatus() == MembershipStatus.PENDING
                    && membership.getPlanId() == planId) {
                return membership;
            }
        }
        return null;
    }

    /* ------------------------------ reporting ---------------------------- */

    public Map<String, Integer> countByPlan() {
        return membershipDao.countByPlan();
    }

    public double totalRevenue() {
        return membershipDao.totalRevenue();
    }
}
