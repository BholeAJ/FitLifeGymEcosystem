package com.fitlife.model;

import com.fitlife.model.enums.SessionStatus;

import java.time.LocalDateTime;

/**
 * A booked personal-training appointment between a trainer and a member.
 *
 * @author INFO5100 Final Project
 */
public class TrainingSession extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int trainerUserId;
    private int memberUserId;
    private LocalDateTime sessionDate;
    private int durationMinutes = 60;
    private String focusArea;
    private SessionStatus status = SessionStatus.SCHEDULED;
    private String notes;

    /* ---- populated by DAO joins ---- */
    private String trainerName;
    private String memberName;

    @Override
    public String getDisplayName() {
        return (focusArea == null ? "Session" : focusArea)
                + " - " + com.fitlife.util.DateUtil.format(sessionDate);
    }

    @Override
    public String getAuditSummary() {
        return "Training session #" + getId() + " (" + getDisplayName() + ")";
    }

    /**
     * @return {@code true} when the appointment is in the future
     */
    public boolean isUpcoming() {
        return sessionDate != null && sessionDate.isAfter(LocalDateTime.now());
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getTrainerUserId() {
        return trainerUserId;
    }

    public void setTrainerUserId(int trainerUserId) {
        this.trainerUserId = trainerUserId;
    }

    public int getMemberUserId() {
        return memberUserId;
    }

    public void setMemberUserId(int memberUserId) {
        this.memberUserId = memberUserId;
    }

    public LocalDateTime getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDateTime sessionDate) {
        this.sessionDate = sessionDate;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getFocusArea() {
        return focusArea;
    }

    public void setFocusArea(String focusArea) {
        this.focusArea = focusArea;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
}
