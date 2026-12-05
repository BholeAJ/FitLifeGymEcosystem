package com.fitlife.dao;

import com.fitlife.model.MembershipPlan;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the {@code membership_plan} catalogue.
 *
 * @author INFO5100 Final Project
 */
public class MembershipPlanDao extends AbstractDao<MembershipPlan> {

    @Override
    protected String tableName() {
        return "membership_plan";
    }

    @Override
    protected String idColumn() {
        return "plan_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT plan_id, plan_name, price, duration_months, description, active "
                + "FROM membership_plan";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY price";
    }

    @Override
    protected MembershipPlan mapRow(ResultSet rs) throws SQLException {
        MembershipPlan plan = new MembershipPlan();
        plan.setId(rs.getInt("plan_id"));
        plan.setPlanName(rs.getString("plan_name"));
        plan.setPrice(rs.getBigDecimal("price"));
        plan.setDurationMonths(rs.getInt("duration_months"));
        plan.setDescription(rs.getString("description"));
        plan.setActive(rs.getBoolean("active"));
        return plan;
    }

    @Override
    public MembershipPlan insert(MembershipPlan plan) {
        int id = executeInsert(
                "INSERT INTO membership_plan (plan_name, price, duration_months, description, active) "
                        + "VALUES (?,?,?,?,?)",
                plan.getPlanName(), plan.getPrice(), plan.getDurationMonths(),
                plan.getDescription(), plan.isActive());
        plan.setId(id);
        return plan;
    }

    @Override
    public boolean update(MembershipPlan plan) {
        return executeUpdate(
                "UPDATE membership_plan SET plan_name = ?, price = ?, duration_months = ?, "
                        + "description = ?, active = ? WHERE plan_id = ?",
                plan.getPlanName(), plan.getPrice(), plan.getDurationMonths(),
                plan.getDescription(), plan.isActive(), plan.getId()) > 0;
    }

    /**
     * @return only the plans currently on sale
     */
    public List<MembershipPlan> findActive() {
        return query(selectSql() + " WHERE active = TRUE" + orderBy());
    }
}
