package com.fitlife.ui.panels;

import com.fitlife.model.Membership;
import com.fitlife.model.MedicalRecord;
import com.fitlife.model.TrainingSession;
import com.fitlife.model.UserAccount;
import com.fitlife.model.WorkRequest;
import com.fitlife.service.MedicalService;
import com.fitlife.service.MembershipService;
import com.fitlife.service.TrainingService;
import com.fitlife.service.WorkRequestService;
import com.fitlife.ui.Refreshable;
import com.fitlife.ui.UITheme;
import com.fitlife.util.DateUtil;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * The landing screen for a member: subscription, clearance, next session and
 * open requests, all on one page.
 *
 * @author INFO5100 Final Project
 */
public class MemberHomePanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    private final MembershipService membershipService = new MembershipService();
    private final MedicalService medicalService = new MedicalService();
    private final TrainingService trainingService = new TrainingService();
    private final WorkRequestService workRequestService = new WorkRequestService();

    private final JLabel greeting = UITheme.title("Welcome");
    private final JTextArea membershipText = readOnlyArea();
    private final JTextArea clearanceText = readOnlyArea();
    private final JTextArea sessionsText = readOnlyArea();
    private final JTextArea requestsText = readOnlyArea();

    public MemberHomePanel() {
        super(new BorderLayout(0, 14));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(greeting, BorderLayout.NORTH);
        header.add(UITheme.caption("Your membership at a glance."), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        grid.add(card("Membership", membershipText));
        grid.add(card("Medical clearance", clearanceText));
        grid.add(card("Training sessions", sessionsText));
        grid.add(card("Open requests", requestsText));
        add(grid, BorderLayout.CENTER);
    }

    private static JTextArea readOnlyArea() {
        JTextArea area = new JTextArea(6, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT_BODY);
        area.setBackground(UITheme.CARD);
        area.setBorder(UITheme.padding(4, 2, 4, 2));
        return area;
    }

    private JPanel card(String title, JTextArea body) {
        JPanel panel = UITheme.card();
        panel.add(UITheme.heading(title), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.CARD);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refresh() {
        UserAccount user = com.fitlife.service.AuthService.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        greeting.setText("Welcome, " + user.getFullName());

        Membership membership = membershipService.findActiveMembership(user.getId());
        if (membership == null) {
            membershipText.setText("You do not have an active membership yet.\n\n"
                    + "Open 'My Requests' and raise a Membership request to join a plan.");
        } else {
            membershipText.setText("Plan: " + membership.getPlanName() + "\n"
                    + "Started: " + DateUtil.format(membership.getStartDate()) + "\n"
                    + "Renews/ends: " + DateUtil.format(membership.getEndDate()) + "\n"
                    + "Days remaining: " + membership.getDaysRemaining() + "\n"
                    + "Paid: $" + membership.getAmountPaid());
        }

        List<MedicalRecord> records = medicalService.findForMember(user.getId());
        if (records.isEmpty()) {
            clearanceText.setText("No clearance on file.\n\n"
                    + "The front desk will ask MedCheck Sports Clinic for one "
                    + "before you start a high-intensity programme.");
        } else {
            MedicalRecord latest = records.get(0);
            clearanceText.setText("Outcome: " + latest.getClearanceStatus().getLabel() + "\n"
                    + "Issued: " + DateUtil.format(latest.getRecordDate()) + "\n"
                    + "Clinician: " + latest.getClinicianName() + "\n"
                    + "BMI: " + latest.getBmi() + " (" + latest.getBmiCategory() + ")\n\n"
                    + (latest.getRecommendation() == null ? "" : latest.getRecommendation()));
        }

        List<TrainingSession> sessions = trainingService.findForMember(user.getId());
        StringBuilder sessionSummary = new StringBuilder();
        long upcoming = sessions.stream().filter(TrainingSession::isUpcoming).count();
        sessionSummary.append(sessions.size()).append(" session(s) on record, ")
                .append(upcoming).append(" still to come.\n\n");
        sessions.stream().limit(4).forEach(session -> sessionSummary
                .append(DateUtil.format(session.getSessionDate()))
                .append("  ").append(session.getFocusArea())
                .append("  with ").append(session.getTrainerName())
                .append("  [").append(session.getStatus().getLabel()).append("]\n"));
        sessionsText.setText(sessionSummary.toString());

        List<WorkRequest> requests = workRequestService.findRaisedBy(user.getId());
        StringBuilder requestSummary = new StringBuilder();
        long open = requests.stream().filter(WorkRequest::isActionable).count();
        requestSummary.append(requests.size()).append(" request(s) raised, ")
                .append(open).append(" still open.\n\n");
        requests.stream().limit(5).forEach(request -> requestSummary
                .append('#').append(request.getId()).append("  ")
                .append(request.getRequestType().getLabel()).append("  -  ")
                .append(request.getStatus().getLabel()).append('\n'));
        requestsText.setText(requestSummary.toString());
    }
}
