package com.fitlife.ui;

import com.fitlife.dao.DataAccessException;
import com.fitlife.db.DBConnection;
import com.fitlife.model.UserAccount;
import com.fitlife.service.AuthService;
import com.fitlife.ui.components.Dialogs;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * The sign-in window: a branded panel on the left, the credentials form on
 * the right.
 *
 * @author INFO5100 Final Project
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame() {
        super("FitLife Gym Ecosystem - Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 500);
        setMinimumSize(new Dimension(760, 460));
        setLocationRelativeTo(null);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.CARD);
        content.add(buildBrandPanel(), BorderLayout.WEST);
        content.add(buildFormPanel(), BorderLayout.CENTER);
        setContentPane(content);

        getRootPane().setDefaultButton(signInButton);
    }

    /* ------------------------------ branding ----------------------------- */

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, UITheme.PRIMARY,
                        0, getHeight(), UITheme.PRIMARY_LIGHT));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 28));
                g.fillOval(-60, getHeight() - 150, 260, 260);
                g.fillOval(getWidth() - 90, -70, 190, 190);
                g.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(360, 0));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new javax.swing.BoxLayout(stack, javax.swing.BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("FitLife");
        logo.setFont(new Font(UITheme.FONT_TITLE.getFamily(), Font.BOLD, 38));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Gym Management Ecosystem");
        tagline.setFont(UITheme.FONT_HEADING);
        tagline.setForeground(new Color(0xFF, 0xD8, 0xB8));
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        JLabel blurb = new JLabel("<html><div style='text-align:center;width:240px'>"
                + "FitLife Gym Network and MedCheck Sports Clinic, "
                + "working together through one work-request platform."
                + "</div></html>");
        blurb.setFont(UITheme.FONT_BODY);
        blurb.setForeground(new Color(0xDC, 0xE6, 0xF0));
        blurb.setAlignmentX(CENTER_ALIGNMENT);

        stack.add(logo);
        stack.add(javax.swing.Box.createVerticalStrut(6));
        stack.add(tagline);
        stack.add(javax.swing.Box.createVerticalStrut(22));
        stack.add(blurb);

        brand.add(stack);
        return brand;
    }

    /* -------------------------------- form ------------------------------- */

    private final JButton signInButton = UITheme.button("Sign in", UITheme.ACCENT);

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD);
        form.setBorder(UITheme.padding(30, 40, 30, 40));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(4, 0, 4, 0);

        form.add(UITheme.title("Sign in"), constraints);

        constraints.gridy++;
        form.add(UITheme.caption("Use one of the demo accounts listed below."), constraints);

        constraints.gridy++;
        constraints.insets = new Insets(16, 0, 2, 0);
        form.add(label("Username"), constraints);
        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 8, 0);
        usernameField.setPreferredSize(new Dimension(0, 32));
        form.add(usernameField, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(4, 0, 2, 0);
        form.add(label("Password"), constraints);
        constraints.gridy++;
        constraints.insets = new Insets(0, 0, 8, 0);
        passwordField.setPreferredSize(new Dimension(0, 32));
        form.add(passwordField, constraints);

        constraints.gridy++;
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setFont(UITheme.FONT_SMALL);
        form.add(errorLabel, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(10, 0, 4, 0);
        signInButton.addActionListener(event -> attemptLogin());
        form.add(signInButton, constraints);

        constraints.gridy++;
        constraints.insets = new Insets(18, 0, 0, 0);
        JPanel hint = new JPanel(new BorderLayout());
        hint.setBackground(new Color(0xF2, 0xF6, 0xFA));
        hint.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                UITheme.padding(10, 12, 10, 12)));
        JLabel accounts = new JLabel("<html><b>Demo accounts</b> &nbsp;(password: <code>pass123</code>)<br>"
                + "admin &middot; gymadmin &middot; clinicadmin<br>"
                + "member1 &middot; trainer1 &middot; doctor1 &middot; physio1 &middot; maint1</html>");
        accounts.setFont(UITheme.FONT_SMALL);
        accounts.setForeground(UITheme.MUTED);
        hint.add(accounts, BorderLayout.CENTER);
        form.add(hint, constraints);

        constraints.gridy++;
        constraints.weighty = 1;
        constraints.insets = new Insets(12, 0, 0, 0);
        constraints.anchor = GridBagConstraints.SOUTHWEST;
        form.add(UITheme.caption("Database: " + DBConnection.getInstance().describe()), constraints);

        return form;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SUBHEADING);
        label.setForeground(UITheme.TEXT);
        return label;
    }

    /* ------------------------------- actions ----------------------------- */

    private void attemptLogin() {
        errorLabel.setText(" ");
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            UserAccount user = AuthService.getInstance().login(username, password);
            SwingUtilities.invokeLater(() -> {
                MainFrame main = new MainFrame();
                main.setVisible(true);
                dispose();
            });
            passwordField.setText("");
            AppLoggerBridge.signedIn(user);
        } catch (AuthService.AuthenticationException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
        } catch (DataAccessException ex) {
            Dialogs.error(this, "The database could not be reached.\n\n" + ex.getMessage()
                    + "\n\nStart it with 'ant db-up' and try again.");
        }
    }

    /** Keeps the logging call out of the UI flow above. */
    private static final class AppLoggerBridge {
        private AppLoggerBridge() {
        }

        static void signedIn(UserAccount user) {
            com.fitlife.util.AppLogger.info("Opening the dashboard for " + user.getUsername());
        }
    }
}
