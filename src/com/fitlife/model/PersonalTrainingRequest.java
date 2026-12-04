package com.fitlife.model;

import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.util.EnumSet;

/**
 * A member asks the Personal Training Studio for a coaching session.
 * Approving the request books a {@link TrainingSession}.
 *
 * <p>Stays inside the FitLife Gym Network enterprise.</p>
 *
 * @author INFO5100 Final Project
 */
public class PersonalTrainingRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    @Override
    public RequestType getRequestType() {
        return RequestType.PERSONAL_TRAINING;
    }

    @Override
    public String getWorkflowDescription() {
        return "Member -> Personal Training Studio: a trainer claims the request "
                + "and books a session in the calendar.";
    }

    @Override
    public EnumSet<UserRole> getHandlerRoles() {
        return EnumSet.of(UserRole.TRAINER, UserRole.GYM_ADMIN, UserRole.SYSTEM_ADMIN);
    }
}
