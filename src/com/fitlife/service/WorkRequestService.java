package com.fitlife.service;

import com.fitlife.dao.OrganizationDao;
import com.fitlife.dao.WorkRequestDao;
import com.fitlife.model.MedicalRecord;
import com.fitlife.model.Organization;
import com.fitlife.model.TrainingSession;
import com.fitlife.model.UserAccount;
import com.fitlife.model.WorkRequest;
import com.fitlife.model.WorkRequestFactory;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.model.enums.Priority;
import com.fitlife.model.enums.RecordType;
import com.fitlife.model.enums.RequestStatus;
import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.SessionStatus;
import com.fitlife.util.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * The heart of the ecosystem: raising work requests, routing them to the
 * owning organization and applying the business side effects when they are
 * resolved.
 *
 * <p>The meaning of {@code relatedEntityId} depends on the request type:</p>
 * <ul>
 *   <li>{@code MEMBERSHIP} - the {@code plan_id} being requested</li>
 *   <li>{@code PERSONAL_TRAINING} - the {@code session_id} once booked</li>
 *   <li>{@code MEDICAL_CLEARANCE} / {@code PHYSIO_REFERRAL} - the member's {@code user_id}</li>
 *   <li>{@code EQUIPMENT_MAINTENANCE} - the {@code equipment_id} reported</li>
 * </ul>
 *
 * @author INFO5100 Final Project
 */
public class WorkRequestService {

    private final WorkRequestDao workRequestDao = new WorkRequestDao();
    private final OrganizationDao organizationDao = new OrganizationDao();
    private final AuditService auditService = new AuditService();

    private final MembershipService membershipService = new MembershipService();
    private final TrainingService trainingService = new TrainingService();
    private final EquipmentService equipmentService = new EquipmentService();
    private final MedicalService medicalService = new MedicalService();

    /* ------------------------------ queries ------------------------------ */

    public List<WorkRequest> findAll() {
        return workRequestDao.findAll();
    }

    public WorkRequest find(int requestId) {
        return workRequestDao.findById(requestId);
    }

    public List<WorkRequest> findQueueFor(int organizationId) {
        return workRequestDao.findByReceiverOrganization(organizationId);
    }

    public List<WorkRequest> findOpenQueueFor(int organizationId) {
        return workRequestDao.findOpenForOrganization(organizationId);
    }

    public List<WorkRequest> findRaisedBy(int userId) {
        return workRequestDao.findBySender(userId);
    }

    public List<WorkRequest> findAssignedTo(int userId) {
        return workRequestDao.findByReceiver(userId);
    }

    public List<WorkRequest> findByType(RequestType type) {
        return workRequestDao.findByType(type);
    }

    public List<WorkRequest> findCrossEnterprise() {
        return workRequestDao.findCrossEnterprise();
    }

    /* ------------------------------ creation ----------------------------- */

    /**
     * Raises a new request and routes it to the organization that owns the
     * queue for that request type.
     *
     * @param type            the kind of request
     * @param sender          the user raising it
     * @param subject         short title
     * @param message         free-text detail
     * @param priority        urgency
     * @param relatedEntityId the related record, see the class javadoc
     * @return the stored request
     */
    public WorkRequest raise(RequestType type, UserAccount sender, String subject,
                             String message, Priority priority, Integer relatedEntityId) {
        Validator.requireTrue(sender != null, "You must be signed in to raise a request.");
        Validator.requireText(subject, "Subject", 150);

        Organization target = organizationDao.findByType(type.targetOrganizationType());
        Validator.requireTrue(target != null,
                "No organization is configured to handle " + type.getLabel() + " requests.");

        WorkRequest request = WorkRequestFactory.create(type);
        request.setSubject(subject.trim());
        request.setMessage(message);
        request.setSenderUserId(sender.getId());
        request.setSenderOrgId(sender.getOrganizationId());
        request.setReceiverOrgId(target.getId());
        request.setReceiverUserId(null);
        request.setStatus(RequestStatus.PENDING);
        request.setPriority(priority == null ? Priority.MEDIUM : priority);
        request.setRelatedEntityId(relatedEntityId);

        workRequestDao.insert(request);
        auditService.record(AuditAction.CREATE, request,
                "Raised " + type.getLabel() + " request to " + target.getName()
                        + (request.isCrossEnterprise() ? " (cross-enterprise)" : ""));
        return workRequestDao.findById(request.getId());
    }

    /* ---------------------------- transitions ---------------------------- */

    /**
     * Assigns an open request to the signed-in specialist.
     *
     * @param request the request to claim
     * @param actor   the user claiming it
     */
    public void claim(WorkRequest request, UserAccount actor) {
        Validator.requireTrue(request.isActionable(),
                "This request has already been resolved.");
        Validator.requireTrue(request.canBeHandledBy(actor.getRole()),
                "Your role cannot action " + request.getRequestType().getLabel() + " requests.");
        request.claim(actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, "Claimed by " + actor.getUsername());
    }

    /**
     * Rejects a request.
     *
     * @param request the request
     * @param actor   the decision maker
     * @param reason  why it was refused
     */
    public void reject(WorkRequest request, UserAccount actor, String reason) {
        Validator.requireTrue(request.isActionable(), "This request has already been resolved.");
        Validator.requireTrue(request.canBeHandledBy(actor.getRole()),
                "Your role cannot action " + request.getRequestType().getLabel() + " requests.");
        Validator.requireText(reason, "Rejection reason", 1000);
        request.reject(reason, actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, "Rejected: " + reason);
    }

    /**
     * Cancels a request the sender no longer needs.
     *
     * @param request the request
     * @param actor   the sender
     * @param reason  why it was withdrawn
     */
    public void cancel(WorkRequest request, UserAccount actor, String reason) {
        Validator.requireTrue(request.isActionable(), "This request has already been resolved.");
        Validator.requireTrue(request.getSenderUserId() == actor.getId() || actor.isAdmin(),
                "Only the person who raised a request can withdraw it.");
        request.cancel(reason, actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, "Cancelled: " + reason);
    }

    /**
     * Approves a membership request: activates the subscription on the
     * requested plan and closes the request.
     *
     * @param request the membership request
     * @param actor   the front-desk administrator
     * @return a description of what was done, for the confirmation dialog
     */
    public String approveMembership(WorkRequest request, UserAccount actor) {
        requireType(request, RequestType.MEMBERSHIP, actor);
        Validator.requireTrue(request.getRelatedEntityId() != null,
                "This request does not name a membership plan.");
        membershipService.activateForMember(request.getSenderUserId(), request.getRelatedEntityId());
        String note = "Membership activated on plan #" + request.getRelatedEntityId() + ".";
        request.approve(note, actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, note);
        return note;
    }

    /**
     * Approves a personal-training request by booking the session.
     *
     * @param request   the training request
     * @param trainer   the trainer taking the booking
     * @param when      the agreed date and time
     * @param minutes   session length
     * @param focusArea what the session will cover
     * @return a description of what was done
     */
    public String approveTraining(WorkRequest request, UserAccount trainer,
                                  LocalDateTime when, int minutes, String focusArea) {
        requireType(request, RequestType.PERSONAL_TRAINING, trainer);
        Validator.requireTrue(when != null, "Please supply the session date and time.");

        TrainingSession session = new TrainingSession();
        session.setTrainerUserId(trainer.getId());
        session.setMemberUserId(request.getSenderUserId());
        session.setSessionDate(when);
        session.setDurationMinutes(minutes);
        session.setFocusArea(focusArea);
        session.setStatus(SessionStatus.SCHEDULED);
        trainingService.save(session);

        String note = "Session booked for " + com.fitlife.util.DateUtil.format(when)
                + " (" + minutes + " min).";
        request.setRelatedEntityId(session.getId());
        request.approve(note, trainer.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, note);
        return note;
    }

    /**
     * Completes a cross-enterprise clinical request by publishing the record
     * the gym will read.
     *
     * @param request the clearance or referral request
     * @param clinician the doctor or physiotherapist
     * @param record  the assessment to store; member and clinician are filled in here
     * @return a description of what was done
     */
    public String completeClinicalRequest(WorkRequest request, UserAccount clinician,
                                          MedicalRecord record) {
        Validator.requireTrue(request.isActionable(), "This request has already been resolved.");
        Validator.requireTrue(request.canBeHandledBy(clinician.getRole()),
                "Your role cannot action " + request.getRequestType().getLabel() + " requests.");
        Validator.requireTrue(
                request.getRequestType() == RequestType.MEDICAL_CLEARANCE
                        || request.getRequestType() == RequestType.PHYSIO_REFERRAL,
                "This is not a clinical request.");

        int memberUserId = request.getRelatedEntityId() != null
                ? request.getRelatedEntityId() : request.getSenderUserId();
        record.setMemberUserId(memberUserId);
        record.setClinicianUserId(clinician.getId());
        record.setRecordType(request.getRequestType() == RequestType.MEDICAL_CLEARANCE
                ? RecordType.CLEARANCE : RecordType.PHYSIO_ASSESSMENT);
        medicalService.save(record);

        String note = record.getRecordType().getLabel() + " issued: "
                + record.getClearanceStatus().getLabel()
                + ". Medical record #" + record.getId() + " created.";
        request.complete(note, clinician.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, note);
        return note;
    }

    /**
     * Completes a maintenance request and returns the machine to the floor.
     *
     * @param request the maintenance request
     * @param actor   the technician
     * @param notes   what was done
     * @return a description of what was done
     */
    public String completeMaintenance(WorkRequest request, UserAccount actor, String notes) {
        requireType(request, RequestType.EQUIPMENT_MAINTENANCE, actor);
        Validator.requireText(notes, "Service notes", 1000);

        String note = notes;
        if (request.getRelatedEntityId() != null) {
            equipmentService.markServiced(request.getRelatedEntityId());
            note = notes + " Equipment #" + request.getRelatedEntityId()
                    + " returned to service.";
        }
        request.complete(note, actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, note);
        return note;
    }

    /**
     * Generic completion for requests with no further side effect.
     *
     * @param request    the request
     * @param actor      the handler
     * @param resolution closing note
     */
    public void complete(WorkRequest request, UserAccount actor, String resolution) {
        Validator.requireTrue(request.isActionable(), "This request has already been resolved.");
        Validator.requireTrue(request.canBeHandledBy(actor.getRole()),
                "Your role cannot action " + request.getRequestType().getLabel() + " requests.");
        Validator.requireText(resolution, "Resolution", 1000);
        request.complete(resolution, actor.getId());
        workRequestDao.update(request);
        auditService.record(AuditAction.UPDATE, request, "Completed: " + resolution);
    }

    private void requireType(WorkRequest request, RequestType expected, UserAccount actor) {
        Validator.requireTrue(request.isActionable(), "This request has already been resolved.");
        Validator.requireTrue(request.getRequestType() == expected,
                "This action only applies to " + expected.getLabel() + " requests.");
        Validator.requireTrue(request.canBeHandledBy(actor.getRole()),
                "Your role cannot action " + expected.getLabel() + " requests.");
    }

    /* ----------------------------- reporting ----------------------------- */

    public Map<String, Integer> countByStatus() {
        return workRequestDao.countByStatus();
    }

    public Map<String, Integer> countByType() {
        return workRequestDao.countByType();
    }

    public long countOpen() {
        return workRequestDao.countOpen();
    }

    public long countTotal() {
        return workRequestDao.count();
    }

    public long countCrossEnterprise() {
        return workRequestDao.countCrossEnterprise();
    }
}
