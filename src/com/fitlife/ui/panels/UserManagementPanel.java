package com.fitlife.ui.panels;

import com.fitlife.model.Organization;
import com.fitlife.model.Person;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.Gender;
import com.fitlife.model.enums.UserRole;
import com.fitlife.model.enums.UserStatus;
import com.fitlife.service.UserService;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;
import com.fitlife.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.util.List;

/**
 * Administrative screen for people and their login accounts.
 *
 * <p>Available to the System Administrator (all accounts) and to the two
 * enterprise administrators (their own enterprise only).</p>
 *
 * @author INFO5100 Final Project
 */
public class UserManagementPanel extends AbstractCrudPanel<UserAccount> {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();
    private final Integer enterpriseFilter;

    /**
     * @param enterpriseFilter show only this enterprise's accounts, or
     *                         {@code null} for every account
     */
    public UserManagementPanel(Integer enterpriseFilter) {
        super("Users & Roles",
                "People, their login accounts and the role each one plays in the ecosystem.");
        this.enterpriseFilter = enterpriseFilter;
        addSelectionAction("Reset password", UITheme.WARNING, this::resetPassword);
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Name", "Username", "Role", "Organization",
                "Enterprise", "Status", "E-mail", "Last login"};
    }

    @Override
    protected Object[] row(UserAccount user) {
        Person person = user.getPerson();
        return new Object[]{
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole().getLabel(),
                user.getOrganizationName(),
                user.getEnterpriseName(),
                user.getStatus().getLabel(),
                person == null ? "" : person.getEmail(),
                DateUtil.format(user.getLastLogin())
        };
    }

    @Override
    protected String createLabel() {
        return "New user";
    }

    @Override
    protected List<UserAccount> loadItems() {
        List<UserAccount> users = userService.searchUsers(searchText());
        if (enterpriseFilter != null) {
            users.removeIf(user -> user.getEnterpriseId() != enterpriseFilter);
        }
        return users;
    }

    @Override
    protected void showEditor(UserAccount existing) {
        boolean creating = (existing == null);
        Person person = creating ? new Person() : existing.getPerson();
        if (person == null) {
            person = new Person();
        }

        List<Organization> organizations = userService.findAllOrganizations();
        if (enterpriseFilter != null) {
            organizations.removeIf(org -> org.getEnterpriseId() != enterpriseFilter);
        }
        if (organizations.isEmpty()) {
            Dialogs.warn(this, "No organizations are configured yet.");
            return;
        }
        Organization selectedOrg = organizations.get(0);
        if (!creating) {
            for (Organization org : organizations) {
                if (org.getId() == existing.getOrganizationId()) {
                    selectedOrg = org;
                    break;
                }
            }
        }

        FormBuilder form = new FormBuilder();
        JTextField firstName = form.addText("First name", person.getFirstName());
        JTextField lastName = form.addText("Last name", person.getLastName());
        JTextField email = form.addText("E-mail", person.getEmail());
        JTextField phone = form.addText("Phone", person.getPhone());
        JTextField dob = form.addText("Date of birth", DateUtil.format(person.getDateOfBirth()));
        JComboBox<Gender> gender = form.addCombo("Gender", Gender.values(), person.getGender());
        JTextField address = form.addText("Address", person.getAddress());
        form.addNote("Login details");
        JTextField username = form.addText("Username", creating ? "" : existing.getUsername());
        JPasswordField password = creating ? form.addPassword("Password") : null;
        JComboBox<UserRole> role = form.addCombo("Role", UserRole.values(),
                creating ? UserRole.MEMBER : existing.getRole());
        JComboBox<Organization> organization =
                form.addCombo("Organization", organizations, selectedOrg);
        JComboBox<UserStatus> status = form.addCombo("Status", UserStatus.values(),
                creating ? UserStatus.ACTIVE : existing.getStatus());
        form.addNote("Dates use the format yyyy-MM-dd.");

        if (!form.show(this, creating ? "Register a new user" : "Edit user")) {
            return;
        }

        person.setFirstName(firstName.getText());
        person.setLastName(lastName.getText());
        person.setEmail(email.getText());
        person.setPhone(Validator.optionalPhone(phone.getText(), "Phone"));
        person.setDateOfBirth(DateUtil.parseDate(dob.getText()));
        person.setGender((Gender) gender.getSelectedItem());
        person.setAddress(address.getText());

        Organization chosenOrg = (Organization) organization.getSelectedItem();
        int organizationId = chosenOrg == null ? 0 : chosenOrg.getId();

        if (creating) {
            userService.registerUser(person, username.getText(),
                    new String(password.getPassword()),
                    (UserRole) role.getSelectedItem(), organizationId);
            setStatus("Registered " + person.getFullName());
        } else {
            existing.setPerson(person);
            existing.setUsername(username.getText().trim());
            existing.setRole((UserRole) role.getSelectedItem());
            existing.setStatus((UserStatus) status.getSelectedItem());
            existing.setOrganizationId(organizationId);
            userService.updateUser(existing);
            setStatus("Updated " + person.getFullName());
        }
        refresh();
    }

    @Override
    protected boolean deleteItem(UserAccount user) {
        return userService.deleteUser(user);
    }

    private void resetPassword(UserAccount user) {
        String password = Dialogs.prompt(this,
                "New password for " + user.getUsername() + " (at least 6 characters):");
        if (password == null) {
            return;
        }
        userService.resetPassword(user.getId(), password);
        Dialogs.info(this, "The password for " + user.getUsername() + " has been reset.");
    }
}
