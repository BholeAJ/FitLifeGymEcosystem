package com.fitlife.service;

import com.fitlife.dao.TrainingSessionDao;
import com.fitlife.model.TrainingSession;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.util.Validator;

import java.util.List;
import java.util.Map;

/**
 * Personal-training appointments.
 *
 * @author INFO5100 Final Project
 */
public class TrainingService {

    private final TrainingSessionDao sessionDao = new TrainingSessionDao();
    private final AuditService auditService = new AuditService();

    public List<TrainingSession> findAll() {
        return sessionDao.findAll();
    }

    public List<TrainingSession> findForTrainer(int trainerUserId) {
        return sessionDao.findByTrainer(trainerUserId);
    }

    public List<TrainingSession> findForMember(int memberUserId) {
        return sessionDao.findByMember(memberUserId);
    }

    public TrainingSession save(TrainingSession session) {
        Validator.requireTrue(session.getTrainerUserId() > 0, "Please choose a trainer.");
        Validator.requireTrue(session.getMemberUserId() > 0, "Please choose a member.");
        Validator.requireTrue(session.getSessionDate() != null,
                "Session date and time are required.");
        Validator.requireTrue(session.getDurationMinutes() > 0 && session.getDurationMinutes() <= 480,
                "Duration must be between 1 and 480 minutes.");
        if (session.isPersisted()) {
            sessionDao.update(session);
            auditService.record(AuditAction.UPDATE, session, "Training session updated");
        } else {
            sessionDao.insert(session);
            auditService.record(AuditAction.CREATE, session, "Training session booked");
        }
        return session;
    }

    public boolean delete(TrainingSession session) {
        boolean removed = sessionDao.delete(session.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, session, "Training session cancelled");
        }
        return removed;
    }

    /**
     * @return how many sessions were booked per month, for the chart
     */
    public Map<String, Integer> countByMonth() {
        return sessionDao.countByMonth();
    }
}
