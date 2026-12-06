package com.fitlife.service;

import com.fitlife.dao.MedicalRecordDao;
import com.fitlife.model.MedicalRecord;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.model.enums.RecordType;
import com.fitlife.util.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Clinical records produced by the MedCheck Sports Clinic.
 *
 * @author INFO5100 Final Project
 */
public class MedicalService {

    private final MedicalRecordDao recordDao = new MedicalRecordDao();
    private final AuditService auditService = new AuditService();

    public List<MedicalRecord> findAll() {
        return recordDao.findAll();
    }

    public List<MedicalRecord> findForMember(int memberUserId) {
        return recordDao.findByMember(memberUserId);
    }

    public List<MedicalRecord> findByClinician(int clinicianUserId) {
        return recordDao.findByClinician(clinicianUserId);
    }

    public List<MedicalRecord> findByType(RecordType type) {
        return recordDao.findByType(type);
    }

    /**
     * Stores a clearance or assessment, recomputing the BMI so the stored
     * value always matches the height and weight on the record.
     *
     * @param record the record to save
     * @return the saved record
     */
    public MedicalRecord save(MedicalRecord record) {
        Validator.requireTrue(record.getMemberUserId() > 0, "Please choose a member.");
        Validator.requireTrue(record.getClinicianUserId() > 0, "Please choose a clinician.");
        record.setBmi(record.calculateBmi());
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDateTime.now());
        }
        if (record.isPersisted()) {
            recordDao.update(record);
            auditService.record(AuditAction.UPDATE, record, "Medical record updated");
        } else {
            recordDao.insert(record);
            auditService.record(AuditAction.CREATE, record,
                    "Medical record created: " + record.getClearanceStatus());
        }
        return record;
    }

    public boolean delete(MedicalRecord record) {
        boolean removed = recordDao.delete(record.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, record, "Medical record deleted");
        }
        return removed;
    }

    public Map<String, Integer> countByClearanceStatus() {
        return recordDao.countByClearanceStatus();
    }
}
