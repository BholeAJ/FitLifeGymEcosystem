package com.fitlife.dao;

import com.fitlife.model.Membership;
import com.fitlife.model.enums.MembershipStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access for the {@code membership} table, joined with the member's
 * person record and the chosen plan.
 *
 * @author INFO5100 Final Project
 */
public class MembershipDao extends AbstractDao<Membership> {

    @Override
    protected String tableName() {
        return "membership";
    }

    @Override
    protected String idColumn() {
        return "membership_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT membership.membership_id, membership.member_user_id, membership.plan_id, "
                + "membership.start_date, membership.end_date, membership.status, "
                + "membership.amount_paid, membership.created_date, "
                + "CONCAT(person.first_name, ' ', person.last_name) AS member_name, "
                + "membership_plan.plan_name AS plan_name "
                + "FROM membership "
                + "JOIN user_account ON user_account.user_id = membership.member_user_id "
                + "JOIN person ON person.person_id = user_account.person_id "
                + "JOIN membership_plan ON membership_plan.plan_id = membership.plan_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY membership.start_date DESC";
    }

    @Override
    protected Membership mapRow(ResultSet rs) throws SQLException {
        Membership membership = new Membership();
        membership.setId(rs.getInt("membership_id"));
        membership.setMemberUserId(rs.getInt("member_user_id"));
        membership.setPlanId(rs.getInt("plan_id"));
        membership.setStartDate(localDate(rs, "start_date"));
        membership.setEndDate(localDate(rs, "end_date"));
        membership.setStatus(MembershipStatus.fromDb(rs.getString("status")));
        membership.setAmountPaid(rs.getBigDecimal("amount_paid"));
        membership.setCreatedDate(localDateTime(rs, "created_date"));
        membership.setMemberName(rs.getString("member_name"));
        membership.setPlanName(rs.getString("plan_name"));
        return membership;
    }

    @Override
    public Membership insert(Membership membership) {
        int id = executeInsert(
                "INSERT INTO membership (member_user_id, plan_id, start_date, end_date, "
                        + "status, amount_paid) VALUES (?,?,?,?,?,?)",
                membership.getMemberUserId(), membership.getPlanId(), membership.getStartDate(),
                membership.getEndDate(), membership.getStatus(), membership.getAmountPaid());
        membership.setId(id);
        return membership;
    }

    @Override
    public boolean update(Membership membership) {
        return executeUpdate(
                "UPDATE membership SET member_user_id = ?, plan_id = ?, start_date = ?, "
                        + "end_date = ?, status = ?, amount_paid = ? WHERE membership_id = ?",
                membership.getMemberUserId(), membership.getPlanId(), membership.getStartDate(),
                membership.getEndDate(), membership.getStatus(), membership.getAmountPaid(),
                membership.getId()) > 0;
    }

    /**
     * @param memberUserId the member's account id
     * @return the member's subscriptions, newest first
     */
    public List<Membership> findByMember(int memberUserId) {
        return query(selectSql() + " WHERE membership.member_user_id = ?" + orderBy(), memberUserId);
    }

    /**
     * @param memberUserId the member's account id
     * @return the current active subscription, or {@code null}
     */
    public Membership findActiveForMember(int memberUserId) {
        return queryOne(selectSql()
                        + " WHERE membership.member_user_id = ? AND membership.status = 'ACTIVE'"
                        + " ORDER BY membership.end_date DESC",
                memberUserId);
    }

    /**
     * @param status the state to filter on
     * @return the matching subscriptions
     */
    public List<Membership> findByStatus(MembershipStatus status) {
        return query(selectSql() + " WHERE membership.status = ?" + orderBy(), status);
    }

    /**
     * @return how many subscriptions exist per plan, for the dashboard chart
     */
    public Map<String, Integer> countByPlan() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT membership_plan.plan_name, COUNT(*) AS total "
                + "FROM membership "
                + "JOIN membership_plan ON membership_plan.plan_id = membership.plan_id "
                + "GROUP BY membership_plan.plan_name ORDER BY total DESC";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("plan_name"), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate memberships: " + ex.getMessage(), ex);
        }
        return counts;
    }

    /**
     * @return the total revenue booked against all subscriptions
     */
    public double totalRevenue() {
        String sql = "SELECT COALESCE(SUM(amount_paid), 0) FROM membership";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0d;
        } catch (SQLException ex) {
            throw new DataAccessException("Could not total revenue: " + ex.getMessage(), ex);
        }
    }
}
