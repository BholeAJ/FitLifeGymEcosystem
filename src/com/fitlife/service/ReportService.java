package com.fitlife.service;

import com.fitlife.dao.EquipmentDao;
import com.fitlife.dao.MembershipDao;
import com.fitlife.dao.UserAccountDao;
import com.fitlife.dao.WorkRequestDao;
import com.fitlife.model.enums.UserRole;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Read-only aggregations behind the analytics dashboard.
 *
 * <p>Every figure is computed by the database with {@code GROUP BY}, not in
 * Java, so the charts stay correct as the demo adds rows.</p>
 *
 * @author INFO5100 Final Project
 */
public class ReportService {

    private final UserAccountDao userAccountDao = new UserAccountDao();
    private final MembershipDao membershipDao = new MembershipDao();
    private final WorkRequestDao workRequestDao = new WorkRequestDao();
    private final EquipmentDao equipmentDao = new EquipmentDao();

    private final MembershipService membershipService = new MembershipService();
    private final TrainingService trainingService = new TrainingService();
    private final MedicalService medicalService = new MedicalService();

    /**
     * @return the headline numbers shown as cards at the top of the dashboard
     */
    public Map<String, String> keyFigures() {
        Map<String, String> figures = new LinkedHashMap<>();
        figures.put("Members", String.valueOf(
                userAccountDao.findByRoles(UserRole.MEMBER).size()));
        figures.put("Active memberships", String.valueOf(
                membershipDao.findByStatus(com.fitlife.model.enums.MembershipStatus.ACTIVE).size()));
        figures.put("Open work requests", String.valueOf(workRequestDao.countOpen()));
        figures.put("Cross-enterprise", String.valueOf(
                workRequestDao.countCrossEnterprise()));
        figures.put("Equipment items", String.valueOf(equipmentDao.count()));
        figures.put("Revenue booked", String.format("$%,.2f", membershipDao.totalRevenue()));
        return figures;
    }

    public Map<String, Integer> workRequestsByStatus() {
        return workRequestDao.countByStatus();
    }

    public Map<String, Integer> workRequestsByType() {
        return workRequestDao.countByType();
    }

    public Map<String, Integer> membershipsByPlan() {
        return membershipService.countByPlan();
    }

    public Map<String, Integer> usersByRole() {
        return userAccountDao.countByRole();
    }

    public Map<String, Integer> equipmentByStatus() {
        return equipmentDao.countByStatus();
    }

    public Map<String, Integer> sessionsByMonth() {
        return trainingService.countByMonth();
    }

    public Map<String, Integer> clearancesByOutcome() {
        return medicalService.countByClearanceStatus();
    }
}
