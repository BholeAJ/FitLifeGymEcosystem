package com.fitlife.ui.panels;

import com.fitlife.model.Membership;
import com.fitlife.model.MembershipPlan;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.MembershipStatus;
import com.fitlife.service.MembershipService;
import com.fitlife.service.UserService;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;
import com.fitlife.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Subscriptions held by members. Administrators see every subscription;
 * a member sees only their own.
 *
 * @author INFO5100 Final Project
 */
public class MembershipPanel extends AbstractCrudPanel<Membership> {

    private static final long serialVersionUID = 1L;

    private final MembershipService membershipService = new MembershipService();
    private final UserService userService = new UserService();
    private final boolean ownOnly;

    /**
     * @param ownOnly {@code true} to restrict the screen to the signed-in member
     */
    public MembershipPanel(boolean ownOnly) {
        super(ownOnly ? "My Memberships" : "Memberships",
                ownOnly ? "Your subscription history with FitLife Gym Network."
                        : "Every subscription sold by the Membership & Front Desk team.",
                ownOnly ? Options.readOnly() : Options.all());
        this.ownOnly = ownOnly;
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Member", "Plan", "Start", "End", "Status", "Paid", "Days left"};
    }

    @Override
    protected Object[] row(Membership membership) {
        return new Object[]{
                membership.getId(),
                membership.getMemberName(),
                membership.getPlanName(),
                DateUtil.format(membership.getStartDate()),
                DateUtil.format(membership.getEndDate()),
                membership.getStatus().getLabel(),
                String.format("$%,.2f", membership.getAmountPaid()),
                membership.getStatus() == MembershipStatus.ACTIVE
                        ? membership.getDaysRemaining() : "-"
        };
    }

    @Override
    protected String createLabel() {
        return "New membership";
    }

    @Override
    protected List<Membership> loadItems() {
        if (ownOnly) {
            UserAccount user = currentUser();
            return user == null
                    ? List.of() : membershipService.findMembershipsFor(user.getId());
        }
        List<Membership> all = membershipService.findAllMemberships();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(m -> (m.getMemberName() + " " + m.getPlanName()).toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(Membership existing) {
        Membership membership = existing == null ? new Membership() : existing;
        List<UserAccount> members = userService.findMembers();
        List<MembershipPlan> plans = membershipService.findAllPlans();
        if (members.isEmpty() || plans.isEmpty()) {
            Dialogs.warn(this, "At least one member and one plan must exist first.");
            return;
        }

        UserAccount selectedMember = members.get(0);
        for (UserAccount member : members) {
            if (member.getId() == membership.getMemberUserId()) {
                selectedMember = member;
                break;
            }
        }
        MembershipPlan selectedPlan = plans.get(0);
        for (MembershipPlan plan : plans) {
            if (plan.getId() == membership.getPlanId()) {
                selectedPlan = plan;
                break;
            }
        }

        FormBuilder form = new FormBuilder();
        JComboBox<UserAccount> member = form.addCombo("Member", members, selectedMember);
        JComboBox<MembershipPlan> plan = form.addCombo("Plan", plans, selectedPlan);
        JTextField start = form.addText("Start date", DateUtil.format(
                membership.getStartDate() == null ? LocalDate.now() : membership.getStartDate()));
        JTextField end = form.addText("End date", DateUtil.format(membership.getEndDate()));
        JComboBox<MembershipStatus> status = form.addCombo("Status", MembershipStatus.values(),
                membership.getStatus());
        JTextField paid = form.addText("Amount paid",
                membership.getAmountPaid() == null ? "0.00"
                        : membership.getAmountPaid().toPlainString());
        form.addNote("Leave the end date empty to derive it from the plan duration.");

        if (!form.show(this, existing == null ? "New membership" : "Edit membership")) {
            return;
        }

        UserAccount chosenMember = (UserAccount) member.getSelectedItem();
        MembershipPlan chosenPlan = (MembershipPlan) plan.getSelectedItem();
        LocalDate startDate = DateUtil.parseDate(start.getText());
        if (startDate == null) {
            startDate = LocalDate.now();
        }
        LocalDate endDate = DateUtil.parseDate(end.getText());
        if (endDate == null && chosenPlan != null) {
            endDate = startDate.plusMonths(chosenPlan.getDurationMonths());
        }

        membership.setMemberUserId(chosenMember == null ? 0 : chosenMember.getId());
        membership.setPlanId(chosenPlan == null ? 0 : chosenPlan.getId());
        membership.setStartDate(startDate);
        membership.setEndDate(endDate);
        membership.setStatus((MembershipStatus) status.getSelectedItem());
        membership.setAmountPaid(BigDecimal.valueOf(
                Validator.requirePositiveDecimal(paid.getText(), "Amount paid")));
        membershipService.saveMembership(membership);
        refresh();
        setStatus("Saved membership #" + membership.getId());
    }

    @Override
    protected boolean deleteItem(Membership membership) {
        return membershipService.deleteMembership(membership);
    }
}
