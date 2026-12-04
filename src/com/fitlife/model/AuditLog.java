package com.fitlife.model;

import com.fitlife.model.enums.AuditAction;

import java.time.LocalDateTime;

/**
 * One entry in the application-wide audit trail.
 *
 * <p>Every create, update and delete performed through the services writes a
 * row here, which is what the "Audit Trail" screen displays during the demo
 * to prove that the CRUD operations really reach the database.</p>
 *
 * @author INFO5100 Final Project
 */
public class AuditLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String username;
    private AuditAction action = AuditAction.READ;
    private String entityName;
    private Integer entityId;
    private String details;
    private LocalDateTime logTime;

    public AuditLog() {
    }

    public AuditLog(String username, AuditAction action, String entityName,
                    Integer entityId, String details) {
        this.username = username;
        this.action = action;
        this.entityName = entityName;
        this.entityId = entityId;
        this.details = details;
        this.logTime = LocalDateTime.now();
    }

    @Override
    public String getDisplayName() {
        return action + " " + entityName + " #" + entityId;
    }

    /* ------------------------------ accessors ---------------------------- */

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public AuditAction getAction() {
        return action;
    }

    public void setAction(AuditAction action) {
        this.action = action;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public Integer getEntityId() {
        return entityId;
    }

    public void setEntityId(Integer entityId) {
        this.entityId = entityId;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public LocalDateTime getLogTime() {
        return logTime;
    }

    public void setLogTime(LocalDateTime logTime) {
        this.logTime = logTime;
    }
}
