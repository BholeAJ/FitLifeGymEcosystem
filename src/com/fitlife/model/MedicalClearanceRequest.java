package com.fitlife.model;

import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.util.EnumSet;

/**
 * <strong>Cross-enterprise request.</strong> The gym's front desk asks the
 * MedCheck Sports Clinic to certify that a member is medically fit to train.
 * A physician claims the request and publishes a {@link MedicalRecord}, which
 * the gym can then read.
 *
 * <p>This is the flow that makes the two enterprises interdependent: the gym
 * cannot legally run a high-intensity programme without the clinic's
 * clearance, and the clinic receives referrals it would not otherwise see.</p>
 *
 * @author INFO5100 Final Project
 */
public class MedicalClearanceRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    @Override
    public RequestType getRequestType() {
        return RequestType.MEDICAL_CLEARANCE;
    }

    @Override
    public String getWorkflowDescription() {
        return "FitLife Gym Network -> MedCheck Sports Clinic: a physician reviews the "
                + "member and issues a clearance record back to the gym.";
    }

    @Override
    public EnumSet<UserRole> getHandlerRoles() {
        return EnumSet.of(UserRole.DOCTOR, UserRole.CLINIC_ADMIN, UserRole.SYSTEM_ADMIN);
    }
}
