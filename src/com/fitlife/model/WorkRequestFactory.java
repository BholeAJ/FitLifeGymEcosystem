package com.fitlife.model;

import com.fitlife.model.enums.RequestType;

/**
 * Factory that turns the {@code request_type} discriminator stored in the
 * database into the matching {@link WorkRequest} subclass.
 *
 * <p>Centralising the mapping keeps the DAO free of {@code switch} statements
 * and means a new request type only has to be registered here and in
 * {@link RequestType}.</p>
 *
 * @author INFO5100 Final Project
 */
public final class WorkRequestFactory {

    private WorkRequestFactory() {
    }

    /**
     * @param type the request type
     * @return a new, empty instance of the matching subclass
     */
    public static WorkRequest create(RequestType type) {
        if (type == null) {
            throw new IllegalArgumentException("Request type must not be null");
        }
        switch (type) {
            case MEMBERSHIP:
                return new MembershipRequest();
            case PERSONAL_TRAINING:
                return new PersonalTrainingRequest();
            case MEDICAL_CLEARANCE:
                return new MedicalClearanceRequest();
            case PHYSIO_REFERRAL:
                return new PhysioReferralRequest();
            case EQUIPMENT_MAINTENANCE:
                return new EquipmentMaintenanceRequest();
            default:
                throw new IllegalArgumentException("Unsupported request type: " + type);
        }
    }

    /**
     * @param typeName the value read from {@code work_request.request_type}
     * @return a new instance of the matching subclass
     */
    public static WorkRequest create(String typeName) {
        return create(RequestType.fromDb(typeName));
    }
}
