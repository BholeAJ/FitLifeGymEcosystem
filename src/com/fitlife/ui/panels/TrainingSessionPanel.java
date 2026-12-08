package com.fitlife.ui.panels;

import com.fitlife.model.TrainingSession;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.SessionStatus;
import com.fitlife.model.enums.UserRole;
import com.fitlife.service.TrainingService;
import com.fitlife.service.UserService;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;

import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Personal-training appointments.
 *
 * <p>The same screen serves three audiences: administrators see every
 * booking, a trainer sees their own diary, and a member sees the sessions
 * booked for them.</p>
 *
 * @author INFO5100 Final Project
 */
public class TrainingSessionPanel extends AbstractCrudPanel<TrainingSession> {

    private static final long serialVersionUID = 1L;

    /** Which slice of the diary the screen shows. */
    public enum Scope {
        /** Every booking in the gym. */
        ALL,
        /** Only the signed-in trainer's bookings. */
        TRAINER,
        /** Only the signed-in member's bookings. */
        MEMBER
    }

    private final TrainingService trainingService = new TrainingService();
    private final UserService userService = new UserService();
    private final Scope scope;

    /**
     * @param scope whose sessions to show
     */
    public TrainingSessionPanel(Scope scope) {
        super(scope == Scope.MEMBER ? "My Training Sessions" : "Training Sessions",
                scope == Scope.MEMBER
                        ? "Sessions your trainers have booked for you."
                        : "Coaching appointments run by the Personal Training Studio.",
                scope == Scope.MEMBER ? Options.readOnly() : Options.all());
        this.scope = scope;
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "When", "Trainer", "Member", "Focus", "Minutes", "Status", "Notes"};
    }

    @Override
    protected Object[] row(TrainingSession session) {
        return new Object[]{
                session.getId(),
                DateUtil.format(session.getSessionDate()),
                session.getTrainerName(),
                session.getMemberName(),
                session.getFocusArea(),
                session.getDurationMinutes(),
                session.getStatus().getLabel(),
                session.getNotes()
        };
    }

    @Override
    protected String createLabel() {
        return "Book session";
    }

    @Override
    protected List<TrainingSession> loadItems() {
        UserAccount user = currentUser();
        List<TrainingSession> sessions;
        switch (scope) {
            case TRAINER:
                sessions = user == null ? List.of() : trainingService.findForTrainer(user.getId());
                break;
            case MEMBER:
                sessions = user == null ? List.of() : trainingService.findForMember(user.getId());
                break;
            case ALL:
            default:
                sessions = trainingService.findAll();
                break;
        }
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return sessions;
        }
        return sessions.stream()
                .filter(session -> (String.valueOf(session.getTrainerName()) + " "
                        + session.getMemberName() + " "
                        + session.getFocusArea()).toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(TrainingSession existing) {
        TrainingSession session = existing == null ? new TrainingSession() : existing;
        List<UserAccount> trainers = userService.findUsers(UserRole.TRAINER);
        List<UserAccount> members = userService.findMembers();
        if (trainers.isEmpty() || members.isEmpty()) {
            Dialogs.warn(this, "At least one trainer and one member must exist first.");
            return;
        }

        UserAccount currentUser = currentUser();
        UserAccount selectedTrainer = trainers.get(0);
        for (UserAccount trainer : trainers) {
            boolean matchesSession = trainer.getId() == session.getTrainerUserId();
            boolean matchesSelf = existing == null && currentUser != null
                    && trainer.getId() == currentUser.getId();
            if (matchesSession || matchesSelf) {
                selectedTrainer = trainer;
                break;
            }
        }
        UserAccount selectedMember = members.get(0);
        for (UserAccount member : members) {
            if (member.getId() == session.getMemberUserId()) {
                selectedMember = member;
                break;
            }
        }

        FormBuilder form = new FormBuilder();
        JComboBox<UserAccount> trainer = form.addCombo("Trainer", trainers, selectedTrainer);
        JComboBox<UserAccount> member = form.addCombo("Member", members, selectedMember);
        JTextField when = form.addText("Date and time", DateUtil.format(
                session.getSessionDate() == null
                        ? LocalDateTime.now().plusDays(1).withMinute(0)
                        : session.getSessionDate()));
        JSpinner minutes = form.addNumber("Duration (minutes)",
                session.getDurationMinutes() <= 0 ? 60 : session.getDurationMinutes(), 15, 240, 15);
        JTextField focus = form.addText("Focus area", session.getFocusArea());
        JComboBox<SessionStatus> status = form.addCombo("Status", SessionStatus.values(),
                session.getStatus());
        JTextArea notes = form.addTextArea("Notes", session.getNotes(), 3);
        form.addNote("Date and time format: yyyy-MM-dd HH:mm");

        if (!form.show(this, existing == null ? "Book a session" : "Edit session")) {
            return;
        }
        UserAccount chosenTrainer = (UserAccount) trainer.getSelectedItem();
        UserAccount chosenMember = (UserAccount) member.getSelectedItem();
        session.setTrainerUserId(chosenTrainer == null ? 0 : chosenTrainer.getId());
        session.setMemberUserId(chosenMember == null ? 0 : chosenMember.getId());
        session.setSessionDate(DateUtil.parseDateTime(when.getText()));
        session.setDurationMinutes((Integer) minutes.getValue());
        session.setFocusArea(focus.getText());
        session.setStatus((SessionStatus) status.getSelectedItem());
        session.setNotes(notes.getText());
        trainingService.save(session);
        refresh();
        setStatus("Saved session #" + session.getId());
    }

    @Override
    protected boolean deleteItem(TrainingSession session) {
        return trainingService.delete(session);
    }
}
