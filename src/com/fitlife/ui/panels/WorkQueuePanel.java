package com.fitlife.ui.panels;

import com.fitlife.model.MedicalRecord;
import com.fitlife.model.UserAccount;
import com.fitlife.model.WorkRequest;
import com.fitlife.model.enums.ClearanceStatus;
import com.fitlife.model.enums.RequestType;
import com.fitlife.service.WorkRequestService;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;
import com.fitlife.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The work queue owned by an organization.
 *
 * <p>This is where the ecosystem actually runs: a specialist claims a
 * request, resolves it, and the service layer applies the matching business
 * effect - activating a membership, booking a session, publishing a medical
 * record or returning a machine to the gym floor.</p>
 *
 * @author INFO5100 Final Project
 */
public class WorkQueuePanel extends AbstractCrudPanel<WorkRequest> {

    private static final long serialVersionUID = 1L;

    private final WorkRequestService workRequestService = new WorkRequestService();
    private final boolean allOrganizations;

    /**
     * @param allOrganizations {@code true} for the system administrator's
     *                         ecosystem-wide view, {@code false} for the
     *                         signed-in user's own organization
     */
    public WorkQueuePanel(boolean allOrganizations) {
        super(allOrganizations ? "All Work Requests" : "Work Queue",
                allOrganizations
                        ? "Every request exchanged in the ecosystem, newest and most urgent first."
                        : "Requests addressed to your organization. Claim one, then resolve it.",
                Options.readOnly());
        this.allOrganizations = allOrganizations;
        addSelectionAction("Details", UITheme.PRIMARY,
                request -> WorkRequestSupport.showDetails(this, request));
        if (!allOrganizations) {
            addSelectionAction("Claim", UITheme.INFO, this::claim);
            addSelectionAction("Resolve", UITheme.SUCCESS, this::resolve);
            addSelectionAction("Reject", UITheme.DANGER, this::reject);
        }
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Type", "Subject", "Raised by", "From", "To",
                "Scope", "Priority", "Status", "Assigned to", "Created"};
    }

    @Override
    protected Object[] row(WorkRequest request) {
        return new Object[]{
                request.getId(),
                request.getRequestType().getLabel(),
                request.getSubject(),
                request.getSenderName(),
                request.getSenderOrgName(),
                request.getReceiverOrgName(),
                request.isCrossEnterprise() ? "Cross-enterprise" : "Internal",
                request.getPriority().getLabel(),
                request.getStatus().getLabel(),
                request.getReceiverName() == null ? "(unassigned)" : request.getReceiverName(),
                DateUtil.format(request.getCreatedDate())
        };
    }

    @Override
    protected List<WorkRequest> loadItems() {
        UserAccount user = currentUser();
        List<WorkRequest> requests;
        if (allOrganizations || user == null) {
            requests = workRequestService.findAll();
        } else {
            requests = workRequestService.findQueueFor(user.getOrganizationId());
        }
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return requests;
        }
        return requests.stream()
                .filter(request -> (request.getSubject() + " "
                        + request.getRequestType().getLabel() + " "
                        + request.getSenderName()).toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    /* ----------------------------- transitions --------------------------- */

    private void claim(WorkRequest request) {
        workRequestService.claim(request, currentUser());
        refresh();
        setStatus("Request #" + request.getId() + " is now assigned to you.");
    }

    private void reject(WorkRequest request) {
        String reason = Dialogs.prompt(this, "Why is request #" + request.getId() + " rejected?");
        if (reason == null) {
            return;
        }
        workRequestService.reject(request, currentUser(), reason);
        refresh();
        setStatus("Request #" + request.getId() + " rejected.");
    }

    /**
     * Dispatches to the right resolution flow for the request's type.
     *
     * @param request the selected request
     */
    private void resolve(WorkRequest request) {
        UserAccount actor = currentUser();
        if (!request.isActionable()) {
            Dialogs.warn(this, "That request has already been resolved.");
            return;
        }
        if (!request.canBeHandledBy(actor.getRole())) {
            Dialogs.warn(this, "Your role cannot resolve "
                    + request.getRequestType().getLabel() + " requests.");
            return;
        }
        String outcome;
        switch (request.getRequestType()) {
            case MEMBERSHIP:
                outcome = workRequestService.approveMembership(request, actor);
                break;
            case PERSONAL_TRAINING:
                outcome = resolveTraining(request, actor);
                break;
            case MEDICAL_CLEARANCE:
            case PHYSIO_REFERRAL:
                outcome = resolveClinical(request, actor);
                break;
            case EQUIPMENT_MAINTENANCE:
                outcome = resolveMaintenance(request, actor);
                break;
            default:
                outcome = null;
                break;
        }
        if (outcome != null) {
            refresh();
            setStatus(outcome);
            Dialogs.info(this, "Request #" + request.getId() + " resolved.\n\n" + outcome);
        }
    }

    private String resolveTraining(WorkRequest request, UserAccount trainer) {
        FormBuilder form = new FormBuilder();
        JTextField when = form.addText("Date and time",
                DateUtil.format(LocalDateTime.now().plusDays(2).withMinute(0)));
        JSpinner minutes = form.addNumber("Duration (minutes)", 60, 15, 240, 15);
        JTextField focus = form.addText("Focus area", request.getSubject());
        form.addNote("Approving books the session in the trainer's diary.");
        if (!form.show(this, "Book the requested session")) {
            return null;
        }
        return workRequestService.approveTraining(request, trainer,
                DateUtil.parseDateTime(when.getText()),
                (Integer) minutes.getValue(), focus.getText());
    }

    private String resolveClinical(WorkRequest request, UserAccount clinician) {
        boolean clearance = request.getRequestType() == RequestType.MEDICAL_CLEARANCE;

        FormBuilder form = new FormBuilder();
        JComboBox<ClearanceStatus> outcome = form.addCombo("Outcome",
                ClearanceStatus.values(),
                clearance ? ClearanceStatus.CLEARED : ClearanceStatus.CLEARED_WITH_RESTRICTIONS);
        JTextField bloodPressure = form.addText("Blood pressure", "120/80");
        JTextField heartRate = form.addText("Resting heart rate (bpm)", "70");
        JTextField height = form.addText("Height (cm)", "175");
        JTextField weight = form.addText("Weight (kg)", "75");
        JTextField diagnosis = form.addText("Findings", "");
        JTextArea recommendation = form.addTextArea("Recommendation", "", 3);
        form.addNote(clearance
                ? "Issuing clearance publishes a record the gym can read."
                : "The assessment is returned to the referring trainer.");

        if (!form.show(this, clearance
                ? "Issue medical clearance" : "Record physiotherapy assessment")) {
            return null;
        }
        MedicalRecord record = new MedicalRecord();
        record.setClearanceStatus((ClearanceStatus) outcome.getSelectedItem());
        record.setBloodPressure(bloodPressure.getText());
        record.setHeartRate(Validator.optionalInt(heartRate.getText(), "Heart rate"));
        Double heightValue = Validator.optionalDecimal(height.getText(), "Height");
        Double weightValue = Validator.optionalDecimal(weight.getText(), "Weight");
        record.setHeightCm(heightValue == null ? null : BigDecimal.valueOf(heightValue));
        record.setWeightKg(weightValue == null ? null : BigDecimal.valueOf(weightValue));
        record.setDiagnosis(diagnosis.getText());
        record.setRecommendation(recommendation.getText());
        return workRequestService.completeClinicalRequest(request, clinician, record);
    }

    private String resolveMaintenance(WorkRequest request, UserAccount technician) {
        FormBuilder form = new FormBuilder();
        JTextArea notes = form.addTextArea("Service notes", "", 4);
        form.addNote("Completing the job returns the machine to the gym floor.");
        if (!form.show(this, "Complete maintenance job")) {
            return null;
        }
        return workRequestService.completeMaintenance(request, technician, notes.getText());
    }
}
