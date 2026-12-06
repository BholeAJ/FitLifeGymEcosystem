package com.fitlife.service;

import com.fitlife.dao.EquipmentDao;
import com.fitlife.model.Equipment;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.model.enums.EquipmentStatus;
import com.fitlife.util.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * The gym's asset register.
 *
 * @author INFO5100 Final Project
 */
public class EquipmentService {

    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final AuditService auditService = new AuditService();

    public List<Equipment> findAll() {
        return equipmentDao.findAll();
    }

    public Equipment find(int equipmentId) {
        return equipmentDao.findById(equipmentId);
    }

    public List<Equipment> search(String text) {
        return (text == null || text.isBlank()) ? equipmentDao.findAll() : equipmentDao.search(text);
    }

    public List<Equipment> findByStatus(EquipmentStatus status) {
        return equipmentDao.findByStatus(status);
    }

    public Equipment save(Equipment equipment) {
        Validator.requireText(equipment.getName(), "Equipment name", 100);
        Validator.requireText(equipment.getSerialNo(), "Serial number", 60);
        Validator.requireTrue(equipment.getOrganizationId() > 0,
                "Please choose the owning organization.");
        if (equipment.isPersisted()) {
            equipmentDao.update(equipment);
            auditService.record(AuditAction.UPDATE, equipment, "Equipment updated");
        } else {
            equipmentDao.insert(equipment);
            auditService.record(AuditAction.CREATE, equipment, "Equipment registered");
        }
        return equipment;
    }

    public boolean delete(Equipment equipment) {
        boolean removed = equipmentDao.delete(equipment.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, equipment, "Equipment removed from the register");
        }
        return removed;
    }

    /**
     * Marks a machine as serviced and returns it to the floor.
     *
     * @param equipmentId the machine
     * @return the updated record, or {@code null} when it no longer exists
     */
    public Equipment markServiced(int equipmentId) {
        Equipment equipment = equipmentDao.findById(equipmentId);
        if (equipment == null) {
            return null;
        }
        EquipmentStatus previous = equipment.getStatus();
        equipment.setStatus(EquipmentStatus.OPERATIONAL);
        equipment.setLastServiceDate(LocalDate.now());
        equipmentDao.update(equipment);
        auditService.record(AuditAction.UPDATE, equipment,
                "Serviced: status " + previous + " -> OPERATIONAL");
        return equipment;
    }

    /**
     * Takes a machine off the floor while it waits for a technician.
     *
     * @param equipmentId the machine
     */
    public void markUnderMaintenance(int equipmentId) {
        Equipment equipment = equipmentDao.findById(equipmentId);
        if (equipment == null) {
            return;
        }
        EquipmentStatus previous = equipment.getStatus();
        equipment.setStatus(EquipmentStatus.UNDER_MAINTENANCE);
        equipmentDao.update(equipment);
        auditService.record(AuditAction.UPDATE, equipment,
                "Status " + previous + " -> UNDER_MAINTENANCE");
    }

    public Map<String, Integer> countByStatus() {
        return equipmentDao.countByStatus();
    }
}
