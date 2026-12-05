package com.fitlife.dao;

import com.fitlife.model.AuditLog;
import com.fitlife.model.enums.AuditAction;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the {@code audit_log} table.
 *
 * @author INFO5100 Final Project
 */
public class AuditLogDao extends AbstractDao<AuditLog> {

    @Override
    protected String tableName() {
        return "audit_log";
    }

    @Override
    protected String idColumn() {
        return "log_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT log_id, username, action, entity_name, entity_id, details, log_time "
                + "FROM audit_log";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY log_time DESC, log_id DESC";
    }

    @Override
    protected AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getInt("log_id"));
        log.setUsername(rs.getString("username"));
        log.setAction(AuditAction.fromDb(rs.getString("action")));
        log.setEntityName(rs.getString("entity_name"));
        log.setEntityId(nullableInt(rs, "entity_id"));
        log.setDetails(rs.getString("details"));
        log.setLogTime(localDateTime(rs, "log_time"));
        return log;
    }

    @Override
    public AuditLog insert(AuditLog log) {
        int id = executeInsert(
                "INSERT INTO audit_log (username, action, entity_name, entity_id, details, log_time) "
                        + "VALUES (?,?,?,?,?,?)",
                log.getUsername(), log.getAction(), log.getEntityName(), log.getEntityId(),
                log.getDetails(),
                log.getLogTime() == null ? java.time.LocalDateTime.now() : log.getLogTime());
        log.setId(id);
        return log;
    }

    @Override
    public boolean update(AuditLog log) {
        // The audit trail is append-only by design.
        throw new UnsupportedOperationException("Audit log entries cannot be modified.");
    }

    /**
     * @param limit how many rows to return
     * @return the most recent entries
     */
    public List<AuditLog> findRecent(int limit) {
        return query(selectSql() + orderBy() + " LIMIT ?", Math.max(1, limit));
    }

    /**
     * @param username the actor
     * @return that user's activity
     */
    public List<AuditLog> findByUser(String username) {
        return query(selectSql() + " WHERE username = ?" + orderBy(), username);
    }
}
