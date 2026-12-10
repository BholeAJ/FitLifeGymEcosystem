package com.fitlife.ui.panels;

import com.fitlife.model.Membership;
import com.fitlife.model.MedicalRecord;
import com.fitlife.model.TrainingSession;
import com.fitlife.model.UserAccount;
import com.fitlife.model.WorkRequest;
import com.fitlife.service.AuthService;
import com.fitlife.service.MedicalService;
import com.fitlife.service.MembershipService;
import com.fitlife.service.TrainingService;
import com.fitlife.service.WorkRequestService;
import com.fitlife.ui.Refreshable;
import com.fitlife.ui.UITheme;
import com.fitlife.util.DateUtil;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.util.List;

/**
 * The landing screen for a member: subscription, clearance, next session and
 * open requests, all on one page.
 *
 * <p>Built with the NetBeans GUI builder: the component tree lives in
 * {@code MemberHomePanel.form} and is editable in the Design tab.</p>
 *
 * @author INFO5100 Final Project
 */
public class MemberHomePanel extends javax.swing.JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    private final MembershipService membershipService = new MembershipService();
    private final MedicalService medicalService = new MedicalService();
    private final TrainingService trainingService = new TrainingService();
    private final WorkRequestService workRequestService = new WorkRequestService();

    /** Creates the member home screen. */
    public MemberHomePanel() {
        initComponents();
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(18, 20, 18, 20));
        UITheme.makeTransparent(headerPanel, cardsPanel);
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.PRIMARY);
        subtitleLabel.setFont(UITheme.FONT_SMALL);
        subtitleLabel.setForeground(UITheme.MUTED);
        styleCard(membershipCard, membershipScrollPane, membershipTextArea);
        styleCard(clearanceCard, clearanceScrollPane, clearanceTextArea);
        styleCard(sessionsCard, sessionsScrollPane, sessionsTextArea);
        styleCard(requestsCard, requestsScrollPane, requestsTextArea);
    }

    private void styleCard(JPanel card, JScrollPane scroll, JTextArea body) {
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                UITheme.padding(14, 16, 14, 16)));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.CARD);
        body.setFont(UITheme.FONT_BODY);
        body.setBackground(UITheme.CARD);
    }

    @Override
    public void refresh() {
        UserAccount user = AuthService.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        titleLabel.setText("Welcome, " + user.getFullName());

        Membership membership = membershipService.findActiveMembership(user.getId());
        if (membership == null) {
            membershipTextArea.setText("You do not have an active membership yet.\n\n"
                    + "Open 'My Requests' and raise a Membership request to join a plan.");
        } else {
            membershipTextArea.setText("Plan: " + membership.getPlanName() + "\n"
                    + "Started: " + DateUtil.format(membership.getStartDate()) + "\n"
                    + "Renews/ends: " + DateUtil.format(membership.getEndDate()) + "\n"
                    + "Days remaining: " + membership.getDaysRemaining() + "\n"
                    + "Paid: $" + membership.getAmountPaid());
        }

        List<MedicalRecord> records = medicalService.findForMember(user.getId());
        if (records.isEmpty()) {
            clearanceTextArea.setText("No clearance on file.\n\n"
                    + "The front desk will ask MedCheck Sports Clinic for one "
                    + "before you start a high-intensity programme.");
        } else {
            MedicalRecord latest = records.get(0);
            clearanceTextArea.setText("Outcome: " + latest.getClearanceStatus().getLabel() + "\n"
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
        sessionsTextArea.setText(sessionSummary.toString());

        List<WorkRequest> requests = workRequestService.findRaisedBy(user.getId());
        StringBuilder requestSummary = new StringBuilder();
        long open = requests.stream().filter(WorkRequest::isActionable).count();
        requestSummary.append(requests.size()).append(" request(s) raised, ")
                .append(open).append(" still open.\n\n");
        requests.stream().limit(5).forEach(request -> requestSummary
                .append('#').append(request.getId()).append("  ")
                .append(request.getRequestType().getLabel()).append("  -  ")
                .append(request.getStatus().getLabel()).append('\n'));
        requestsTextArea.setText(requestSummary.toString());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        subtitleLabel = new javax.swing.JLabel();
        cardsPanel = new javax.swing.JPanel();
        membershipCard = new javax.swing.JPanel();
        membershipTitleLabel = new javax.swing.JLabel();
        membershipScrollPane = new javax.swing.JScrollPane();
        membershipTextArea = new javax.swing.JTextArea();
        clearanceCard = new javax.swing.JPanel();
        clearanceTitleLabel = new javax.swing.JLabel();
        clearanceScrollPane = new javax.swing.JScrollPane();
        clearanceTextArea = new javax.swing.JTextArea();
        sessionsCard = new javax.swing.JPanel();
        sessionsTitleLabel = new javax.swing.JLabel();
        sessionsScrollPane = new javax.swing.JScrollPane();
        sessionsTextArea = new javax.swing.JTextArea();
        requestsCard = new javax.swing.JPanel();
        requestsTitleLabel = new javax.swing.JLabel();
        requestsScrollPane = new javax.swing.JScrollPane();
        requestsTextArea = new javax.swing.JTextArea();

        setLayout(new java.awt.BorderLayout());

        headerPanel.setLayout(new java.awt.BorderLayout());

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(24, 61, 93));
        titleLabel.setText("Welcome");
        headerPanel.add(titleLabel, java.awt.BorderLayout.NORTH);

        subtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        subtitleLabel.setForeground(new java.awt.Color(107, 117, 128));
        subtitleLabel.setText("Your membership at a glance.");
        headerPanel.add(subtitleLabel, java.awt.BorderLayout.SOUTH);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        cardsPanel.setLayout(new java.awt.GridLayout(2, 2, 14, 14));

        membershipCard.setLayout(new java.awt.BorderLayout());

        membershipTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        membershipTitleLabel.setForeground(new java.awt.Color(30, 36, 43));
        membershipTitleLabel.setText("Membership");
        membershipCard.add(membershipTitleLabel, java.awt.BorderLayout.NORTH);

        membershipTextArea.setColumns(20);
        membershipTextArea.setEditable(false);
        membershipTextArea.setLineWrap(true);
        membershipTextArea.setRows(6);
        membershipTextArea.setWrapStyleWord(true);
        membershipScrollPane.setViewportView(membershipTextArea);

        membershipCard.add(membershipScrollPane, java.awt.BorderLayout.CENTER);

        cardsPanel.add(membershipCard);

        clearanceCard.setLayout(new java.awt.BorderLayout());

        clearanceTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        clearanceTitleLabel.setForeground(new java.awt.Color(30, 36, 43));
        clearanceTitleLabel.setText("Medical clearance");
        clearanceCard.add(clearanceTitleLabel, java.awt.BorderLayout.NORTH);

        clearanceTextArea.setColumns(20);
        clearanceTextArea.setEditable(false);
        clearanceTextArea.setLineWrap(true);
        clearanceTextArea.setRows(6);
        clearanceTextArea.setWrapStyleWord(true);
        clearanceScrollPane.setViewportView(clearanceTextArea);

        clearanceCard.add(clearanceScrollPane, java.awt.BorderLayout.CENTER);

        cardsPanel.add(clearanceCard);

        sessionsCard.setLayout(new java.awt.BorderLayout());

        sessionsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        sessionsTitleLabel.setForeground(new java.awt.Color(30, 36, 43));
        sessionsTitleLabel.setText("Training sessions");
        sessionsCard.add(sessionsTitleLabel, java.awt.BorderLayout.NORTH);

        sessionsTextArea.setColumns(20);
        sessionsTextArea.setEditable(false);
        sessionsTextArea.setLineWrap(true);
        sessionsTextArea.setRows(6);
        sessionsTextArea.setWrapStyleWord(true);
        sessionsScrollPane.setViewportView(sessionsTextArea);

        sessionsCard.add(sessionsScrollPane, java.awt.BorderLayout.CENTER);

        cardsPanel.add(sessionsCard);

        requestsCard.setLayout(new java.awt.BorderLayout());

        requestsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        requestsTitleLabel.setForeground(new java.awt.Color(30, 36, 43));
        requestsTitleLabel.setText("Open requests");
        requestsCard.add(requestsTitleLabel, java.awt.BorderLayout.NORTH);

        requestsTextArea.setColumns(20);
        requestsTextArea.setEditable(false);
        requestsTextArea.setLineWrap(true);
        requestsTextArea.setRows(6);
        requestsTextArea.setWrapStyleWord(true);
        requestsScrollPane.setViewportView(requestsTextArea);

        requestsCard.add(requestsScrollPane, java.awt.BorderLayout.CENTER);

        cardsPanel.add(requestsCard);

        add(cardsPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel cardsPanel;
    private javax.swing.JPanel clearanceCard;
    private javax.swing.JScrollPane clearanceScrollPane;
    private javax.swing.JTextArea clearanceTextArea;
    private javax.swing.JLabel clearanceTitleLabel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel membershipCard;
    private javax.swing.JScrollPane membershipScrollPane;
    private javax.swing.JTextArea membershipTextArea;
    private javax.swing.JLabel membershipTitleLabel;
    private javax.swing.JPanel requestsCard;
    private javax.swing.JScrollPane requestsScrollPane;
    private javax.swing.JTextArea requestsTextArea;
    private javax.swing.JLabel requestsTitleLabel;
    private javax.swing.JPanel sessionsCard;
    private javax.swing.JScrollPane sessionsScrollPane;
    private javax.swing.JTextArea sessionsTextArea;
    private javax.swing.JLabel sessionsTitleLabel;
    private javax.swing.JLabel subtitleLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
