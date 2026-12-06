package com.fitlife.service;

import com.fitlife.dao.AuditLogDao;
import com.fitlife.model.AuditLog;
import com.fitlife.model.Auditable;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.util.AppLogger;

import java.util.List;

/**
 * Writes the audit trail.
 *
 * <p>Every service calls {@link #record(AuditAction, Auditable, String)} after
 * a successful write, which is what the "Audit Trail" screen shows during the
 * demo to prove the CRUD operations reach MySQL.</p>
 *
 * @author INFO5100 Final Project
 */
public class AuditService {

    private final AuditLogDao auditLogDao = new AuditLogDao();

    /**
     * Records an operation performed on an entity.
     *
     * @param action  what happened
     * @param entity  the affected record
     * @param details free-text description
     */
    public void record(AuditAction action, Auditable entity, String details) {
        record(action, entity == null ? null : entity.getAuditEntityName(),
                entity == null ? null : entity.getAuditEntityId(), details);
    }

    /**
     * Records an operation that is not tied to a single entity.
     *
     * @param action     what happened
     * @param entityName the logical entity name
     * @param entityId   the affected id, may be {@code null}
     * @param details    free-text description
     */
    public void record(AuditAction action, String entityName, Integer entityId, String details) {
        try {
            UserAccount user = AuthService.getInstance().getCurrentUser();
            String username = user == null ? "system" : user.getUsername();
            auditLogDao.insert(new AuditLog(username, action, entityName, entityId, details));
        } catch (RuntimeException ex) {
            // Auditing must never break the operation it is recording.
            AppLogger.error("Could not write the audit entry", ex);
        }
    }

    /**
     * @param username the actor
     * @param action   login or logout
     */
    public void recordSession(String username, AuditAction action) {
        try {
            auditLogDao.insert(new AuditLog(username, action, "UserAccount", null,
                    action == AuditAction.LOGIN ? "Successful login" : "Signed out"));
        } catch (RuntimeException ex) {
            AppLogger.error("Could not write the session audit entry", ex);
        }
    }

    /**
     * @param limit maximum number of rows
     * @return the most recent audit entries
     */
    public List<AuditLog> recent(int limit) {
        return auditLogDao.findRecent(limit);
    }

    /**
     * @return the whole trail, newest first
     */
    public List<AuditLog> findAll() {
        return auditLogDao.findAll();
    }
}
