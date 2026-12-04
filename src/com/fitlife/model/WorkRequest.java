package com.fitlife.model;

import com.fitlife.model.enums.Priority;
import com.fitlife.model.enums.RequestStatus;
import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.EnumSet;

/**
 * Abstract base of the work-request hierarchy - the communication backbone of
 * the ecosystem.
 *
 * <p>A request always travels from a sender (a user in a sending
 * organization) to a receiving organization. It sits in that organization's
 * queue with no individual owner until a member of the team claims it, after
 * which it is approved, rejected or completed. Five concrete subclasses model
 * the five flows:</p>
 *
 * <table border="1">
 *   <caption>Request flows</caption>
 *   <tr><th>Subclass</th><th>From</th><th>To</th><th>Crosses enterprises</th></tr>
 *   <tr><td>{@link MembershipRequest}</td><td>Member</td><td>Front Desk</td><td>no</td></tr>
 *   <tr><td>{@link PersonalTrainingRequest}</td><td>Member</td><td>Training Studio</td><td>no</td></tr>
 *   <tr><td>{@link EquipmentMaintenanceRequest}</td><td>Trainer</td><td>Facility Maintenance</td><td>no</td></tr>
 *   <tr><td>{@link MedicalClearanceRequest}</td><td>Front Desk</td><td>Medical Clearance Dept.</td><td>yes</td></tr>
 *   <tr><td>{@link PhysioReferralRequest}</td><td>Trainer</td><td>Physiotherapy &amp; Rehab</td><td>yes</td></tr>
 * </table>
 *
 * @author INFO5100 Final Project
 */
public abstract class WorkRequest extends BaseEntity implements Approvable {

    private static final long serialVersionUID = 1L;

    private String subject;
    private String message;
    private int senderUserId;
    private Integer receiverUserId;          // null while unassigned
    private int senderOrgId;
    private int receiverOrgId;
    private RequestStatus status = RequestStatus.PENDING;
    private Priority priority = Priority.MEDIUM;
    private String resolution;
    private Integer relatedEntityId;
    private LocalDateTime updatedDate;
    private LocalDateTime resolvedDate;

    /* ---- populated by DAO joins so the tables can show names, not ids ---- */
    private String senderName;
    private String receiverName;
    private String senderOrgName;
    private String receiverOrgName;
    private String senderEnterpriseName;
    private String receiverEnterpriseName;

    /* ---------------------- subclass responsibilities -------------------- */

    /**
     * @return the discriminator stored in {@code work_request.request_type}
     */
    public abstract RequestType getRequestType();

    /**
     * @return a one-line description of the escalation path, shown in the UI
     *         and used in the presentation to explain the workflow
     */
    public abstract String getWorkflowDescription();

    /**
     * @return the roles allowed to pick this request up and resolve it
     */
    public abstract EnumSet<UserRole> getHandlerRoles();

    /* ----------------------------- behaviour ----------------------------- */

    /**
     * @param role the role of the signed-in user
     * @return {@code true} when a user holding {@code role} may action it
     */
    public boolean canBeHandledBy(UserRole role) {
        return role != null && getHandlerRoles().contains(role);
    }

    /**
     * @return {@code true} when the request is exchanged between two different
     *         enterprises
     */
    public boolean isCrossEnterprise() {
        return getRequestType().isCrossEnterprise();
    }

    /**
     * Assigns the request to an individual and moves it to
     * {@link RequestStatus#IN_PROGRESS}.
     *
     * @param actorUserId the user claiming the request
     */
    public void claim(int actorUserId) {
        this.receiverUserId = actorUserId;
        this.status = RequestStatus.IN_PROGRESS;
        this.updatedDate = LocalDateTime.now();
    }

    @Override
    public void approve(String resolution, int actorUserId) {
        transitionTo(RequestStatus.APPROVED, resolution, actorUserId);
    }

    @Override
    public void reject(String reason, int actorUserId) {
        transitionTo(RequestStatus.REJECTED, reason, actorUserId);
    }

    @Override
    public void complete(String resolution, int actorUserId) {
        transitionTo(RequestStatus.COMPLETED, resolution, actorUserId);
    }

    /**
     * Cancels a request that the sender no longer needs.
     *
     * @param reason      why it was withdrawn
     * @param actorUserId the user cancelling it
     */
    public void cancel(String reason, int actorUserId) {
        transitionTo(RequestStatus.CANCELLED, reason, actorUserId);
    }

    private void transitionTo(RequestStatus newStatus, String note, int actorUserId) {
        this.status = newStatus;
        this.resolution = note;
        this.receiverUserId = actorUserId;
        this.updatedDate = LocalDateTime.now();
        this.resolvedDate = LocalDateTime.now();
    }

    @Override
    public String getDisplayName() {
        return "#" + getId() + " " + subject;
    }

    @Override
    public String getAuditSummary() {
        return getRequestType().getLabel() + " request #" + getId() + " - " + subject;
    }

    /**
     * @return e.g. {@code FitLife Gym Network / Personal Training Studio -> MedCheck Sports Clinic / Physiotherapy & Rehab}
     */
    public String getRoutingDescription() {
        return qualify(senderEnterpriseName, senderOrgName)
                + "  ->  " + qualify(receiverEnterpriseName, receiverOrgName);
    }

    private String qualify(String enterprise, String organization) {
        if (enterprise == null && organization == null) {
            return "(unknown)";
        }
        if (enterprise == null) {
            return organization;
        }
        return enterprise + " / " + organization;
    }

    /* ------------------------------ accessors ---------------------------- */

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getSenderUserId() {
        return senderUserId;
    }

    public void setSenderUserId(int senderUserId) {
        this.senderUserId = senderUserId;
    }

    public Integer getReceiverUserId() {
        return receiverUserId;
    }

    public void setReceiverUserId(Integer receiverUserId) {
        this.receiverUserId = receiverUserId;
    }

    public int getSenderOrgId() {
        return senderOrgId;
    }

    public void setSenderOrgId(int senderOrgId) {
        this.senderOrgId = senderOrgId;
    }

    public int getReceiverOrgId() {
        return receiverOrgId;
    }

    public void setReceiverOrgId(int receiverOrgId) {
        this.receiverOrgId = receiverOrgId;
    }

    @Override
    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public Integer getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(Integer relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    public LocalDateTime getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDateTime resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getSenderOrgName() {
        return senderOrgName;
    }

    public void setSenderOrgName(String senderOrgName) {
        this.senderOrgName = senderOrgName;
    }

    public String getReceiverOrgName() {
        return receiverOrgName;
    }

    public void setReceiverOrgName(String receiverOrgName) {
        this.receiverOrgName = receiverOrgName;
    }

    public String getSenderEnterpriseName() {
        return senderEnterpriseName;
    }

    public void setSenderEnterpriseName(String senderEnterpriseName) {
        this.senderEnterpriseName = senderEnterpriseName;
    }

    public String getReceiverEnterpriseName() {
        return receiverEnterpriseName;
    }

    public void setReceiverEnterpriseName(String receiverEnterpriseName) {
        this.receiverEnterpriseName = receiverEnterpriseName;
    }
}
