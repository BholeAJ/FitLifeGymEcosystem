package com.fitlife.model;

import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.util.EnumSet;

/**
 * <strong>Cross-enterprise request.</strong> A trainer refers an injured
 * member to the clinic's Physiotherapy &amp; Rehab team. The physiotherapist
 * records an assessment and returns a return-to-training recommendation.
 *
 * @author INFO5100 Final Project
 */
public class PhysioReferralRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    @Override
    public RequestType getRequestType() {
        return RequestType.PHYSIO_REFERRAL;
    }

    @Override
    public String getWorkflowDescription() {
        return "Personal Training Studio -> MedCheck Physiotherapy & Rehab: the "
                + "physiotherapist assesses the injury and returns a rehab plan.";
    }

    @Override
    public EnumSet<UserRole> getHandlerRoles() {
        return EnumSet.of(UserRole.PHYSIOTHERAPIST, UserRole.CLINIC_ADMIN, UserRole.SYSTEM_ADMIN);
    }
}
