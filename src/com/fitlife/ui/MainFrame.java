package com.fitlife.ui;

import com.fitlife.db.DBConnection;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.UserRole;
import com.fitlife.service.AuthService;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.ui.panels.AnalyticsPanel;
import com.fitlife.ui.panels.AuditTrailPanel;
import com.fitlife.ui.panels.EnterprisePanel;
import com.fitlife.ui.panels.EquipmentPanel;
import com.fitlife.ui.panels.MedicalRecordPanel;
import com.fitlife.ui.panels.MemberHomePanel;
import com.fitlife.ui.panels.MembershipPanel;
import com.fitlife.ui.panels.MembershipPlanPanel;
import com.fitlife.ui.panels.MyRequestsPanel;
import com.fitlife.ui.panels.OrganizationPanel;
import com.fitlife.ui.panels.TrainingSessionPanel;
import com.fitlife.ui.panels.UserManagementPanel;
import com.fitlife.ui.panels.WorkQueuePanel;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * The application shell: a header with the signed-in identity, a navigation
 * rail down the left and a {@link CardLayout} of screens in the middle.
 *
 * <p>The navigation is built from the signed-in user's {@link UserRole}, so a
 * member, a trainer, a physician and an administrator each see a different
 * application built from the same components.</p>
 *
 * @author INFO5100 Final Project
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    /** One entry in the navigation rail. */
    private static final class NavItem {
        private final String label;
        private final JComponent panel;

        NavItem(String label, JComponent panel) {
            this.label = label;
            this.panel = panel;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final DefaultListModel<NavItem> navModel = new DefaultListModel<>();
    private final JList<NavItem> navList = new JList<>(navModel);
    private final JLabel statusLabel = new JLabel();
    private final UserAccount user;

    public MainFrame() {
        super("FitLife Gym Ecosystem");
        this.user = AuthService.getInstance().getCurrentUser();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildNavigation(), BorderLayout.WEST);
        cards.setBackground(UITheme.BACKGROUND);
        root.add(cards, BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        buildScreensFor(user == null ? UserRole.MEMBER : user.getRole());
        if (!navModel.isEmpty()) {
            navList.setSelectedIndex(0);
        }
    }

    /* ------------------------------- header ------------------------------ */

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(UITheme.padding(12, 20, 12, 20));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel brand = new JLabel("FitLife");
        brand.setFont(new Font(UITheme.FONT_TITLE.getFamily(), Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Gym Management Ecosystem");
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(new Color(0xC6, 0xD6, 0xE4));
        left.add(brand);
        left.add(subtitle);
        header.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        if (user != null) {
            JLabel identity = new JLabel(user.getFullName() + "  |  "
                    + user.getRole().getLabel() + "  |  " + user.getEnterpriseName());
            identity.setFont(UITheme.FONT_SUBHEADING);
            identity.setForeground(Color.WHITE);
            right.add(identity);
        }
        JButton changePassword = UITheme.secondaryButton("Change password");
        changePassword.addActionListener(event -> changePassword());
        right.add(changePassword);

        JButton logout = UITheme.button("Sign out", UITheme.ACCENT);
        logout.addActionListener(event -> signOut());
        right.add(logout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JScrollPane buildNavigation() {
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
            NavItem item = navList.getSelectedValue();
            if (item == null) {
                return;
            }
            cardLayout.show(cards, item.label);
            if (item.panel instanceof Refreshable) {
                ((Refreshable) item.panel).refresh();
            }
            statusLabel.setText(statusText(item.label));
        });

        JScrollPane scroll = new JScrollPane(navList);
        scroll.setPreferredSize(new Dimension(230, 0));
        scroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER));
        scroll.getViewport().setBackground(new Color(0x1F, 0x2A, 0x36));
        return scroll;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xEA, 0xEF, 0xF4));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                UITheme.padding(6, 16, 6, 16)));
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.MUTED);
        bar.add(statusLabel, BorderLayout.WEST);

        JLabel database = new JLabel("MySQL: " + DBConnection.getInstance().describe());
        database.setFont(UITheme.FONT_SMALL);
        database.setForeground(UITheme.MUTED);
        bar.add(database, BorderLayout.EAST);
        return bar;
    }

    private String statusText(String screen) {
        return "Signed in as " + (user == null ? "?" : user.getUsername())
                + "  -  " + screen;
    }

    /* ------------------------------ screens ------------------------------ */

    private void addScreen(String label, JComponent panel) {
        NavItem item = new NavItem(label, panel);
        navModel.addElement(item);
        cards.add(panel, label);
    }

    /**
     * Builds the set of screens that the given role is allowed to see.
     *
     * @param role the signed-in user's role
     */
    private void buildScreensFor(UserRole role) {
        List<String> notes = new ArrayList<>();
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
                notes.add("Raise a Physiotherapy Referral from 'My Requests' to involve the clinic.");
                break;

            case DOCTOR:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Medical Records", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                notes.add("Clearance requests arrive here from FitLife Gym Network.");
                break;

            case PHYSIOTHERAPIST:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Assessments", new MedicalRecordPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                notes.add("Referrals arrive here from the Personal Training Studio.");
                break;

            case MAINTENANCE_STAFF:
            default:
                addScreen("Work Queue", new WorkQueuePanel(false));
                addScreen("Equipment", new EquipmentPanel(false));
                addScreen("My Requests", new MyRequestsPanel());
                break;
        }
        if (!notes.isEmpty()) {
            statusLabel.setText(notes.get(0));
        }
    }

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
}
