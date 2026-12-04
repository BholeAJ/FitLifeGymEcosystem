package com.fitlife.model;

import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.util.EnumSet;

/**
 * A trainer (or member) reports a faulty machine to Facility Maintenance.
 * Completing the request updates the {@link Equipment} status and its last
 * service date.
 *
 * <p>Stays inside the FitLife Gym Network enterprise.</p>
 *
 * @author INFO5100 Final Project
 */
public class EquipmentMaintenanceRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    @Override
    public RequestType getRequestType() {
        return RequestType.EQUIPMENT_MAINTENANCE;
    }

    @Override
    public String getWorkflowDescription() {
        return "Trainer/Member -> Facility Maintenance: the technician services the "
                + "machine and returns it to the floor.";
    }

    @Override
    public EnumSet<UserRole> getHandlerRoles() {
        return EnumSet.of(UserRole.MAINTENANCE_STAFF, UserRole.GYM_ADMIN, UserRole.SYSTEM_ADMIN);
    }
}
