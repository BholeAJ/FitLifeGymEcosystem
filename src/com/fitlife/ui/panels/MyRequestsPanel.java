package com.fitlife.ui.panels;

import com.fitlife.model.Equipment;
import com.fitlife.model.MembershipPlan;
import com.fitlife.model.UserAccount;
import com.fitlife.model.WorkRequest;
import com.fitlife.model.enums.Priority;
import com.fitlife.model.enums.RequestType;
import com.fitlife.model.enums.UserRole;
import com.fitlife.service.EquipmentService;
import com.fitlife.service.MembershipService;
import com.fitlife.service.UserService;
import com.fitlife.service.WorkRequestService;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/**
 * The requests the signed-in user has raised, plus the form for raising a new
 * one.
 *
 * <p>Which request types a user may raise depends on their role, which is how
 * the application keeps the communication hierarchy sensible: a member can ask
 * for a membership or a session, a trainer can refer a member to the clinic or
 * report a broken machine, and the front desk can ask the clinic for a medical
 * clearance.</p>
 *
 * @author INFO5100 Final Project
 */
public class MyRequestsPanel extends AbstractCrudPanel<WorkRequest> {

    private static final long serialVersionUID = 1L;

    private final WorkRequestService workRequestService = new WorkRequestService();
    private final MembershipService membershipService = new MembershipService();
    private final EquipmentService equipmentService = new EquipmentService();
    private final UserService userService = new UserService();

    public MyRequestsPanel() {
        super("My Requests",
                "Requests you have raised and where each of them currently sits.",
                Options.all().withEdit(false).withDelete(false));
        addSelectionAction("Details", UITheme.PRIMARY,
                request -> WorkRequestSupport.showDetails(this, request));
        addSelectionAction("Withdraw", UITheme.DANGER, this::withdraw);
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Type", "Subject", "Sent to", "Scope",
                "Priority", "Status", "Handled by", "Created", "Resolution"};
    }

    @Override
    protected Object[] row(WorkRequest request) {
        return new Object[]{
                request.getId(),
                request.getRequestType().getLabel(),
                request.getSubject(),
                request.getReceiverEnterpriseName() + " / " + request.getReceiverOrgName(),
                request.isCrossEnterprise() ? "Cross-enterprise" : "Internal",
                request.getPriority().getLabel(),
                request.getStatus().getLabel(),
                request.getReceiverName() == null ? "(unassigned)" : request.getReceiverName(),
                DateUtil.format(request.getCreatedDate()),
                request.getResolution()
        };
    }

    @Override
    protected String createLabel() {
        return "Raise a request";
    }

    @Override
    protected List<WorkRequest> loadItems() {
        UserAccount user = currentUser();
        if (user == null) {
            return List.of();
        }
        List<WorkRequest> mine = new ArrayList<>(workRequestService.findRaisedBy(user.getId()));
        String text = searchText().toLowerCase();
        if (!text.isEmpty()) {
            mine.removeIf(request -> !(request.getSubject() + " "
                    + request.getRequestType().getLabel()).toLowerCase().contains(text));
        }
        return mine;
    }

    /* ------------------------- raising a request ------------------------- */

    @Override
    protected void showEditor(WorkRequest ignored) {
        UserAccount user = currentUser();
        if (user == null) {
            return;
        }
        List<RequestType> allowed = allowedTypes(user.getRole());
        if (allowed.isEmpty()) {
            Dialogs.info(this, "Your role does not raise work requests; it resolves them. "
                    + "Open the Work Queue to see what is waiting for you.");
            return;
        }

        JComboBox<RequestType> typeCombo =
                new JComboBox<>(allowed.toArray(new RequestType[0]));
        int choice = JOptionPane.showConfirmDialog(this, typeCombo,
                "What kind of request?", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        RequestType type = (RequestType) typeCombo.getSelectedItem();
        if (type == null) {
            return;
        }

        FormBuilder form = new FormBuilder();
        JTextField subject = form.addText("Subject", defaultSubject(type));
        JTextArea message = form.addTextArea("Details", "", 4);
        JComboBox<Priority> priority = form.addCombo("Priority", Priority.values(), Priority.MEDIUM);
        JComboBox<MembershipPlan> planCombo = null;
        JComboBox<Equipment> equipmentCombo = null;
        JComboBox<UserAccount> memberCombo = null;

        switch (type) {
            case MEMBERSHIP: {
                List<MembershipPlan> plans = membershipService.findActivePlans();
                if (plans.isEmpty()) {
                    Dialogs.warn(this, "There are no membership plans on sale at the moment.");
                    return;
                }
                planCombo = form.addCombo("Plan", plans, plans.get(0));
                break;
            }
            case EQUIPMENT_MAINTENANCE: {
                List<Equipment> equipment = equipmentService.findAll();
                if (equipment.isEmpty()) {
                    Dialogs.warn(this, "No equipment is registered yet.");
                    return;
                }
                equipmentCombo = form.addCombo("Machine", equipment, equipment.get(0));
                break;
            }
            case MEDICAL_CLEARANCE:
            case PHYSIO_REFERRAL: {
                List<UserAccount> members = userService.findMembers();
                if (members.isEmpty()) {
                    Dialogs.warn(this, "There are no members to refer.");
                    return;
                }
                memberCombo = form.addCombo("Member", members, members.get(0));
                break;
            }
            case PERSONAL_TRAINING:
            default:
                break;
        }
        form.addNote(routingHint(type));

        if (!form.show(this, "Raise a " + type.getLabel() + " request")) {
            return;
        }

        Integer relatedId = null;
        if (planCombo != null && planCombo.getSelectedItem() != null) {
            relatedId = ((MembershipPlan) planCombo.getSelectedItem()).getId();
        } else if (equipmentCombo != null && equipmentCombo.getSelectedItem() != null) {
            Equipment machine = (Equipment) equipmentCombo.getSelectedItem();
            relatedId = machine.getId();
            equipmentService.markUnderMaintenance(machine.getId());
        } else if (memberCombo != null && memberCombo.getSelectedItem() != null) {
            relatedId = ((UserAccount) memberCombo.getSelectedItem()).getId();
        }

        WorkRequest created = workRequestService.raise(type, user, subject.getText(),
                message.getText(), (Priority) priority.getSelectedItem(), relatedId);
        refresh();
        setStatus("Raised request #" + created.getId() + " to " + created.getReceiverOrgName());
        Dialogs.info(this, "Request #" + created.getId() + " sent to "
                + created.getReceiverEnterpriseName() + " / " + created.getReceiverOrgName() + ".");
    }

    private void withdraw(WorkRequest request) {
        String reason = Dialogs.prompt(this, "Why are you withdrawing request #"
                + request.getId() + "?");
        if (reason == null) {
            return;
        }
        workRequestService.cancel(request, currentUser(), reason);
        refresh();
        setStatus("Request #" + request.getId() + " withdrawn.");
    }

    /* ------------------------------ helpers ------------------------------ */

    /**
     * @param role the signed-in user's role
     * @return the request types that role is allowed to raise
     */
    static List<RequestType> allowedTypes(UserRole role) {
        List<RequestType> types = new ArrayList<>();
        switch (role) {
            case MEMBER:
                types.add(RequestType.MEMBERSHIP);
                types.add(RequestType.PERSONAL_TRAINING);
                types.add(RequestType.EQUIPMENT_MAINTENANCE);
                break;
            case TRAINER:
                types.add(RequestType.PHYSIO_REFERRAL);
                types.add(RequestType.EQUIPMENT_MAINTENANCE);
                break;
            case GYM_ADMIN:
                types.add(RequestType.MEDICAL_CLEARANCE);
                types.add(RequestType.PHYSIO_REFERRAL);
                types.add(RequestType.EQUIPMENT_MAINTENANCE);
                break;
            case MAINTENANCE_STAFF:
                types.add(RequestType.EQUIPMENT_MAINTENANCE);
                break;
            case DOCTOR:
                types.add(RequestType.PHYSIO_REFERRAL);
                break;
            case CLINIC_ADMIN:
                types.add(RequestType.MEDICAL_CLEARANCE);
                types.add(RequestType.PHYSIO_REFERRAL);
                break;
            case SYSTEM_ADMIN:
                java.util.Collections.addAll(types, RequestType.values());
                break;
            default:
                break;
        }
        return types;
    }

    private String defaultSubject(RequestType type) {
        switch (type) {
            case MEMBERSHIP:
                return "Membership enrolment request";
            case PERSONAL_TRAINING:
                return "Personal training session request";
            case MEDICAL_CLEARANCE:
                return "Pre-exercise medical clearance";
            case PHYSIO_REFERRAL:
                return "Physiotherapy referral";
            case EQUIPMENT_MAINTENANCE:
            default:
                return "Equipment fault report";
        }
    }

    private String routingHint(RequestType type) {
        return "This request will be routed to the " + type.targetOrganizationType().getLabel()
                + " team" + (type.isCrossEnterprise()
                ? " at MedCheck Sports Clinic (a different enterprise)." : ".");
    }
}
