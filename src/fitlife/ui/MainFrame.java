package fitlife.ui;

import fitlife.db.DBConnection;
import fitlife.model.UserAccount;
import fitlife.model.enums.UserRole;
import fitlife.service.AuthService;
import fitlife.ui.components.Dialogs;
import fitlife.ui.components.FormBuilder;
import fitlife.ui.panels.AnalyticsPanel;
import fitlife.ui.panels.AuditTrailPanel;
import fitlife.ui.panels.EnterprisePanel;
import fitlife.ui.panels.EquipmentPanel;
import fitlife.ui.panels.MedicalRecordPanel;
import fitlife.ui.panels.MemberHomePanel;
import fitlife.ui.panels.MembershipPanel;
import fitlife.ui.panels.MembershipPlanPanel;
import fitlife.ui.panels.MyRequestsPanel;
import fitlife.ui.panels.OrganizationPanel;
import fitlife.ui.panels.TrainingSessionPanel;
import fitlife.ui.panels.UserManagementPanel;
import fitlife.ui.panels.WorkQueuePanel;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The application shell: a header with the signed-in identity, a navigation
 * rail down the left and a {@link CardLayout} of screens in the middle.
 *
 * <p>Built with the NetBeans GUI builder: the window chrome lives in
 * {@code MainFrame.form} and is editable in the Design tab. The screens
 * themselves are added to the card panel at run time, because which ones a
 * user sees depends on their {@link UserRole}.</p>
 *
 * @author INFO5100 Final Project
 */
public class MainFrame extends javax.swing.JFrame {

    private static final long serialVersionUID = 1L;

    /**
     * The navigation rail holds plain screen names, because the GUI builder
     * generates {@code JList<String>} from the form and would overwrite any
     * other type parameter. The label-to-screen mapping lives here instead.
     */
    private final DefaultListModel<String> navModel = new DefaultListModel<>();
    private final Map<String, JComponent> screens = new LinkedHashMap<>();
    private final UserAccount user;

    /** Creates the main window for the signed-in user. */
    public MainFrame() {
        this.user = AuthService.getInstance().getCurrentUser();
        initComponents();
        applyTheme();
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        navList.setModel(navModel);
        buildScreensFor(user == null ? UserRole.MEMBER : user.getRole());
        if (!navModel.isEmpty()) {
            navList.setSelectedIndex(0);
        }
    }

    /* ------------------------------- styling ----------------------------- */

    private void applyTheme() {
        getContentPane().setBackground(UITheme.BACKGROUND);
        cardsPanel.setBackground(UITheme.BACKGROUND);
        headerPanel.setBackground(UITheme.PRIMARY);
        UITheme.styleSecondaryButton(changePasswordButton);
        UITheme.styleAccentButton(signOutButton);

        if (user != null) {
            identityLabel.setText(user.getFullName() + "  |  "
                    + user.getRole().getLabel() + "  |  " + user.getEnterpriseName());
        }
        databaseLabel.setText("MySQL: " + DBConnection.getInstance().describe());

        navList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        navList.setFixedCellHeight(40);
        navList.setBackground(new Color(0x1F, 0x2A, 0x36));
        navList.setBorder(UITheme.padding(10, 0, 10, 0));
        navList.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean selected,
                                                          boolean focused) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, focused);
                label.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 12));
                label.setFont(UITheme.FONT_SUBHEADING);
                label.setForeground(selected ? Color.WHITE : new Color(0xB9, 0xC4, 0xD0));
                label.setBackground(selected ? UITheme.PRIMARY_LIGHT : new Color(0x1F, 0x2A, 0x36));
                label.setOpaque(true);
                return label;
            }
        });
        navList.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) {
                return;
            }
            // Read through Object: the Form Editor owns the declaration of
            // navList, so this must compile whatever type parameter it writes.
            Object selected = navList.getSelectedValue();
            if (selected == null) {
                return;
            }
            String label = selected.toString();
            ((CardLayout) cardsPanel.getLayout()).show(cardsPanel, label);
            JComponent screen = screens.get(label);
            if (screen instanceof Refreshable) {
                ((Refreshable) screen).refresh();
            }
            statusLabel.setText("Signed in as "
                    + (user == null ? "?" : user.getUsername()) + "  -  " + label);
        });
        navScrollPane.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));
        navScrollPane.getViewport().setBackground(new Color(0x1F, 0x2A, 0x36));
        statusPanel.setBackground(new Color(0xEA, 0xEF, 0xF4));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                UITheme.padding(6, 16, 6, 16)));
    }

    /* ------------------------------ screens ------------------------------ */

    private void addScreen(String label, JComponent panel) {
        navModel.addElement(label);
        screens.put(label, panel);
        cardsPanel.add(panel, label);
    }

    /**
     * Builds the set of screens the given role is allowed to see.
     *
     * @param role the signed-in user's role
     */
    private void buildScreensFor(UserRole role) {
        Integer enterpriseId = user == null ? null : user.getEnterpriseId();

        switch (role) {
            case SYSTEM_ADMIN:
                addScreen("Dashboard", new AnalyticsPanel());
                addScreen("Enterprises", new EnterprisePanel());
                addScreen("Organizations", new OrganizationPanel());
                addScreen("Users & Roles", new UserManagementPanel(null));
                addScreen("All Work Requests", new WorkQueuePanel(true));
                addScreen("Membership Plans", new MembershipPlanPanel());
                addScreen("Memberships", new MembershipPanel(false));
                addScreen("Equipment", new EquipmentPanel(false));
                addScreen("Training Sessions", new TrainingSessionPanel(TrainingSessionPanel.Scope.ALL));
                addScreen("Medical Records", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                addScreen("Audit Trail", new AuditTrailPanel());
                break;

            case GYM_ADMIN:
                addScreen("Dashboard", new AnalyticsPanel());
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Members & Staff", new UserManagementPanel(enterpriseId));
                addScreen("Membership Plans", new MembershipPlanPanel());
                addScreen("Memberships", new MembershipPanel(false));
                addScreen("Training Sessions", new TrainingSessionPanel(TrainingSessionPanel.Scope.ALL));
                addScreen("Equipment", new EquipmentPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                addScreen("Audit Trail", new AuditTrailPanel());
                break;

            case CLINIC_ADMIN:
                addScreen("Dashboard", new AnalyticsPanel());
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Clinic Staff", new UserManagementPanel(enterpriseId));
                addScreen("Medical Records", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                addScreen("Audit Trail", new AuditTrailPanel());
                break;

            case MEMBER:
                addScreen("My FitLife", new MemberHomePanel());
                addScreen("My Requests", new MyRequestsPanel());
                addScreen("My Memberships", new MembershipPanel(true));
                addScreen("My Sessions", new TrainingSessionPanel(TrainingSessionPanel.Scope.MEMBER));
                addScreen("My Medical Records", new MedicalRecordPanel(true));
                break;

            case TRAINER:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("My Diary", new TrainingSessionPanel(TrainingSessionPanel.Scope.TRAINER));
                addScreen("My Requests", new MyRequestsPanel());
                addScreen("Equipment", new EquipmentPanel(true));
                break;

            case DOCTOR:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Medical Records", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                break;

            case PHYSIOTHERAPIST:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Assessments", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                break;

            case MAINTENANCE_STAFF:
            default:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Equipment", new EquipmentPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                break;
        }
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
        brandPanel = new javax.swing.JPanel();
        brandLabel = new javax.swing.JLabel();
        brandSubtitleLabel = new javax.swing.JLabel();
        userPanel = new javax.swing.JPanel();
        identityLabel = new javax.swing.JLabel();
        changePasswordButton = new javax.swing.JButton();
        signOutButton = new javax.swing.JButton();
        navScrollPane = new javax.swing.JScrollPane();
        navList = new javax.swing.JList<>();
        cardsPanel = new javax.swing.JPanel();
        statusPanel = new javax.swing.JPanel();
        statusLabel = new javax.swing.JLabel();
        databaseLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FitLife Gym Ecosystem");

        headerPanel.setBackground(new java.awt.Color(24, 61, 93));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20));
        headerPanel.setLayout(new java.awt.BorderLayout());

        brandPanel.setOpaque(false);
        brandPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        brandLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        brandLabel.setForeground(new java.awt.Color(255, 255, 255));
        brandLabel.setText("FitLife");
        brandPanel.add(brandLabel);

        brandSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        brandSubtitleLabel.setForeground(new java.awt.Color(198, 214, 228));
        brandSubtitleLabel.setText("Gym Management Ecosystem");
        brandPanel.add(brandSubtitleLabel);

        headerPanel.add(brandPanel, java.awt.BorderLayout.WEST);

        userPanel.setOpaque(false);
        userPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        identityLabel.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        identityLabel.setForeground(new java.awt.Color(255, 255, 255));
        identityLabel.setText("Signed in");
        userPanel.add(identityLabel);

        changePasswordButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        changePasswordButton.setText("Change password");
        changePasswordButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                changePasswordButtonActionPerformed(evt);
            }
        });
        userPanel.add(changePasswordButton);

        signOutButton.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        signOutButton.setText("Sign out");
        signOutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signOutButtonActionPerformed(evt);
            }
        });
        userPanel.add(signOutButton);

        headerPanel.add(userPanel, java.awt.BorderLayout.EAST);

        getContentPane().add(headerPanel, java.awt.BorderLayout.NORTH);

        navScrollPane.setPreferredSize(new java.awt.Dimension(230, 400));

        navList.setBackground(new java.awt.Color(31, 42, 54));
        navScrollPane.setViewportView(navList);

        getContentPane().add(navScrollPane, java.awt.BorderLayout.WEST);

        cardsPanel.setLayout(new java.awt.CardLayout());
        getContentPane().add(cardsPanel, java.awt.BorderLayout.CENTER);

        statusPanel.setBackground(new java.awt.Color(234, 239, 244));
        statusPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        statusPanel.setLayout(new java.awt.BorderLayout());

        statusLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        statusLabel.setForeground(new java.awt.Color(107, 117, 128));
        statusLabel.setText(" ");
        statusPanel.add(statusLabel, java.awt.BorderLayout.WEST);

        databaseLabel.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        databaseLabel.setForeground(new java.awt.Color(107, 117, 128));
        databaseLabel.setText("MySQL");
        statusPanel.add(databaseLabel, java.awt.BorderLayout.EAST);

        getContentPane().add(statusPanel, java.awt.BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void changePasswordButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_changePasswordButtonActionPerformed
        changePassword();
    }//GEN-LAST:event_changePasswordButtonActionPerformed

    private void signOutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutButtonActionPerformed
        signOut();
    }//GEN-LAST:event_signOutButtonActionPerformed

    /* ------------------------------ actions ------------------------------ */

    private void changePassword() {
        FormBuilder form = new FormBuilder();
        JPasswordField current = form.addPassword("Current password");
        JPasswordField next = form.addPassword("New password");
        JPasswordField confirm = form.addPassword("Confirm new password");
        form.addNote("The new password must be at least 6 characters long.");
        if (!form.show(this, "Change password")) {
            return;
        }
        String newPassword = new String(next.getPassword());
        if (!newPassword.equals(new String(confirm.getPassword()))) {
            Dialogs.warn(this, "The two new passwords do not match.");
            return;
        }
        try {
            AuthService.getInstance().changeOwnPassword(
                    new String(current.getPassword()), newPassword);
            Dialogs.info(this, "Your password has been changed.");
        } catch (RuntimeException ex) {
            Dialogs.warn(this, ex.getMessage());
        }
    }

    private void signOut() {
        if (!Dialogs.confirm(this, "Sign out of FitLife?")) {
            return;
        }
        AuthService.getInstance().logout();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel brandLabel;
    private javax.swing.JPanel brandPanel;
    private javax.swing.JLabel brandSubtitleLabel;
    private javax.swing.JPanel cardsPanel;
    private javax.swing.JButton changePasswordButton;
    private javax.swing.JLabel databaseLabel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel identityLabel;
    private javax.swing.JList<String> navList;
    private javax.swing.JScrollPane navScrollPane;
    private javax.swing.JButton signOutButton;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JPanel userPanel;
    // End of variables declaration//GEN-END:variables
}
