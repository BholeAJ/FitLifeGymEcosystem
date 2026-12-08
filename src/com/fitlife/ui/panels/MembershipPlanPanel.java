package com.fitlife.ui.panels;

import com.fitlife.model.MembershipPlan;
import com.fitlife.service.MembershipService;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.Validator;

import javax.swing.JCheckBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The gym's subscription catalogue.
 *
 * @author INFO5100 Final Project
 */
public class MembershipPlanPanel extends AbstractCrudPanel<MembershipPlan> {

    private static final long serialVersionUID = 1L;

    private final MembershipService membershipService = new MembershipService();

    public MembershipPlanPanel() {
        super("Membership Plans", "Products the Membership & Front Desk team can sell.");
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Plan", "Price", "Months", "Per month", "On sale", "Description"};
    }

    @Override
    protected Object[] row(MembershipPlan plan) {
        return new Object[]{
                plan.getId(),
                plan.getPlanName(),
                String.format("$%,.2f", plan.getPrice()),
                plan.getDurationMonths(),
                String.format("$%,.2f", plan.getMonthlyPrice()),
                plan.isActive() ? "Yes" : "No",
                plan.getDescription()
        };
    }

    @Override
    protected String createLabel() {
        return "New plan";
    }

    @Override
    protected List<MembershipPlan> loadItems() {
        List<MembershipPlan> all = membershipService.findAllPlans();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(plan -> plan.getPlanName().toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(MembershipPlan existing) {
        MembershipPlan plan = existing == null ? new MembershipPlan() : existing;

        FormBuilder form = new FormBuilder();
        JTextField name = form.addText("Plan name", plan.getPlanName());
        JTextField price = form.addText("Price (USD)",
                plan.getPrice() == null ? "0.00" : plan.getPrice().toPlainString());
        JSpinner months = form.addNumber("Duration (months)",
                Math.max(1, plan.getDurationMonths()), 1, 60, 1);
        JTextField description = form.addText("Description", plan.getDescription());
        JCheckBox active = form.addCheck("On sale", existing == null || plan.isActive());

        if (!form.show(this, existing == null ? "New membership plan" : "Edit membership plan")) {
            return;
        }
        plan.setPlanName(name.getText());
        plan.setPrice(BigDecimal.valueOf(
                Validator.requirePositiveDecimal(price.getText(), "Price")));
        plan.setDurationMonths((Integer) months.getValue());
        plan.setDescription(description.getText());
        plan.setActive(active.isSelected());
        membershipService.savePlan(plan);
        refresh();
        setStatus("Saved " + plan.getPlanName());
    }

    @Override
    protected boolean deleteItem(MembershipPlan plan) {
        return membershipService.deletePlan(plan);
    }
}
