package com.fitlife.dao;

import com.fitlife.model.TrainingSession;
import com.fitlife.model.enums.SessionStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for {@code training_session}. The table references
 * {@code user_account} twice (trainer and member), so the query joins the
 * person table twice through aliases.
 *
 * @author INFO5100 Final Project
 */
public class TrainingSessionDao extends AbstractDao<TrainingSession> {

    @Override
    protected String tableName() {
        return "training_session";
    }

    @Override
    protected String idColumn() {
        return "session_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT training_session.session_id, training_session.trainer_user_id, "
                + "training_session.member_user_id, training_session.session_date, "
                + "training_session.duration_minutes, training_session.focus_area, "
                + "training_session.status, training_session.notes, "
                + "CONCAT(trainer_person.first_name, ' ', trainer_person.last_name) AS trainer_name, "
                + "CONCAT(member_person.first_name, ' ', member_person.last_name) AS member_name "
                + "FROM training_session "
                + "JOIN user_account trainer_user ON trainer_user.user_id = training_session.trainer_user_id "
                + "JOIN person trainer_person ON trainer_person.person_id = trainer_user.person_id "
                + "JOIN user_account member_user ON member_user.user_id = training_session.member_user_id "
                + "JOIN person member_person ON member_person.person_id = member_user.person_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY training_session.session_date DESC";
    }

    @Override
    protected TrainingSession mapRow(ResultSet rs) throws SQLException {
        TrainingSession session = new TrainingSession();
        session.setId(rs.getInt("session_id"));
        session.setTrainerUserId(rs.getInt("trainer_user_id"));
        session.setMemberUserId(rs.getInt("member_user_id"));
        session.setSessionDate(localDateTime(rs, "session_date"));
        session.setDurationMinutes(rs.getInt("duration_minutes"));
        session.setFocusArea(rs.getString("focus_area"));
        session.setStatus(SessionStatus.fromDb(rs.getString("status")));
        session.setNotes(rs.getString("notes"));
        session.setTrainerName(rs.getString("trainer_name"));
        session.setMemberName(rs.getString("member_name"));
        return session;
    }

    @Override
    public TrainingSession insert(TrainingSession session) {
        int id = executeInsert(
                "INSERT INTO training_session (trainer_user_id, member_user_id, session_date, "
                        + "duration_minutes, focus_area, status, notes) VALUES (?,?,?,?,?,?,?)",
                session.getTrainerUserId(), session.getMemberUserId(), session.getSessionDate(),
                session.getDurationMinutes(), session.getFocusArea(), session.getStatus(),
                session.getNotes());
        session.setId(id);
        return session;
    }

    @Override
    public boolean update(TrainingSession session) {
        return executeUpdate(
                "UPDATE training_session SET trainer_user_id = ?, member_user_id = ?, "
                        + "session_date = ?, duration_minutes = ?, focus_area = ?, status = ?, "
                        + "notes = ? WHERE session_id = ?",
                session.getTrainerUserId(), session.getMemberUserId(), session.getSessionDate(),
                session.getDurationMinutes(), session.getFocusArea(), session.getStatus(),
                session.getNotes(), session.getId()) > 0;
    }

    /**
     * @param trainerUserId the trainer's account id
     * @return that trainer's appointments
     */
    public List<TrainingSession> findByTrainer(int trainerUserId) {
        return query(selectSql() + " WHERE training_session.trainer_user_id = ?" + orderBy(),
                trainerUserId);
    }

    /**
     * @param memberUserId the member's account id
     * @return that member's appointments
     */
    public List<TrainingSession> findByMember(int memberUserId) {
        return query(selectSql() + " WHERE training_session.member_user_id = ?" + orderBy(),
                memberUserId);
    }

    /**
     * @return how many sessions are booked in each of the last six months,
     *         oldest first, as {@code yyyy-MM -> count}
     */
    public java.util.Map<String, Integer> countByMonth() {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(session_date, '%Y-%m') AS ym, COUNT(*) AS total "
                + "FROM training_session "
                + "GROUP BY ym ORDER BY ym";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("ym"), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate sessions: " + ex.getMessage(), ex);
        }
        return counts;
    }
}
