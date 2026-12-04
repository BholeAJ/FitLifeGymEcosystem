package com.fitlife.model;

import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.util.EnumSet;

/**
 * A member asks the Membership &amp; Front Desk team to start, change or renew
 * a subscription. Approving the request activates the related
 * {@link Membership} row.
 *
 * <p>Stays inside the FitLife Gym Network enterprise.</p>
 *
 * @author INFO5100 Final Project
 */
public class MembershipRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    @Override
    public RequestType getRequestType() {
        return RequestType.MEMBERSHIP;
    }

    @Override
    public String getWorkflowDescription() {
        return "Member -> Membership & Front Desk: approval activates the membership "
                + "and records the payment.";
    }

    @Override
    public EnumSet<UserRole> getHandlerRoles() {
        return EnumSet.of(UserRole.GYM_ADMIN, UserRole.SYSTEM_ADMIN);
    }
}
