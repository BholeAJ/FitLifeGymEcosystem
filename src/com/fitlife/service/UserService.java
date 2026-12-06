package com.fitlife.service;

import com.fitlife.dao.EnterpriseDao;
import com.fitlife.dao.OrganizationDao;
import com.fitlife.dao.PersonDao;
import com.fitlife.dao.UserAccountDao;
import com.fitlife.model.Enterprise;
import com.fitlife.model.Organization;
import com.fitlife.model.Person;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.model.enums.UserRole;
import com.fitlife.util.PasswordUtil;
import com.fitlife.util.Validator;

import java.util.List;
import java.util.Map;

/**
 * Creating and maintaining people, accounts, organizations and enterprises.
 *
 * <p>Registering a user touches two tables, so the orchestration lives here
 * rather than in the UI: the {@link Person} row is written first and its
 * generated key is used for the {@link UserAccount} row.</p>
 *
 * @author INFO5100 Final Project
 */
public class UserService {

    private final PersonDao personDao = new PersonDao();
    private final UserAccountDao userAccountDao = new UserAccountDao();
    private final OrganizationDao organizationDao = new OrganizationDao();
    private final EnterpriseDao enterpriseDao = new EnterpriseDao();
    private final AuditService auditService = new AuditService();

    /* ------------------------------ queries ------------------------------ */

    public List<UserAccount> findAllUsers() {
        return userAccountDao.findAll();
    }

    public UserAccount findUser(int userId) {
        return userAccountDao.findById(userId);
    }

    public List<UserAccount> findUsers(UserRole... roles) {
        return userAccountDao.findByRoles(roles);
    }

    public List<UserAccount> findMembers() {
        return userAccountDao.findByRoles(UserRole.MEMBER);
    }

    public List<UserAccount> findUsersInOrganization(int organizationId) {
        return userAccountDao.findByOrganization(organizationId);
    }

    public List<UserAccount> searchUsers(String text) {
        return (text == null || text.isBlank())
                ? userAccountDao.findAll() : userAccountDao.search(text);
    }

    public List<Person> findAllPeople() {
        return personDao.findAll();
    }

    public List<Organization> findAllOrganizations() {
        return organizationDao.findAll();
    }

    public List<Organization> findOrganizations(int enterpriseId) {
        return organizationDao.findByEnterprise(enterpriseId);
    }

    public List<Enterprise> findAllEnterprises() {
        return enterpriseDao.findAll();
    }

    public Map<String, Integer> countUsersByRole() {
        return userAccountDao.countByRole();
    }

    /* ----------------------------- user CRUD ----------------------------- */

    /**
     * Registers a brand-new person together with their login account.
     *
     * @param person         demographic details (not yet persisted)
     * @param username       the requested login name
     * @param plainPassword  the initial password
     * @param role           the role to grant
     * @param organizationId the organization the account belongs to
     * @return the stored account, with ids populated
     */
    public UserAccount registerUser(Person person, String username, String plainPassword,
                                    UserRole role, int organizationId) {
        Validator.requireText(person.getFirstName(), "First name", 60);
        Validator.requireText(person.getLastName(), "Last name", 60);
        Validator.requireEmail(person.getEmail(), "E-mail");
        Validator.requireUsername(username);
        Validator.requirePassword(plainPassword);
        Validator.requireTrue(organizationId > 0, "Please choose an organization.");
        Validator.requireTrue(!userAccountDao.usernameExists(username),
                "The username '" + username + "' is already taken.");
        Validator.requireTrue(personDao.findByEmail(person.getEmail()) == null,
                "A person with the e-mail '" + person.getEmail() + "' already exists.");

        personDao.insert(person);
        auditService.record(AuditAction.CREATE, person, "Person registered");

        String salt = PasswordUtil.generateSalt();
        UserAccount account = new UserAccount();
        account.setPerson(person);
        account.setPersonId(person.getId());
        account.setOrganizationId(organizationId);
        account.setUsername(username.trim());
        account.setSalt(salt);
        account.setPasswordHash(PasswordUtil.hash(salt, plainPassword));
        account.setRole(role);
        userAccountDao.insert(account);
        auditService.record(AuditAction.CREATE, account,
                "Account created with role " + role.getLabel());
        return userAccountDao.findById(account.getId());
    }

    /**
     * Saves changes to an existing account and the person behind it.
     *
     * @param account the account to update; its {@code person} must be set
     * @return {@code true} when the account row changed
     */
    public boolean updateUser(UserAccount account) {
        Validator.requireUsername(account.getUsername());
        Person person = account.getPerson();
        if (person != null && person.isPersisted()) {
            Validator.requireEmail(person.getEmail(), "E-mail");
            personDao.update(person);
        }
        boolean changed = userAccountDao.update(account);
        auditService.record(AuditAction.UPDATE, account, "Account details updated");
        return changed;
    }

    /**
     * Removes an account and the person record behind it.
     *
     * @param account the account to delete
     * @return {@code true} when a row was removed
     */
    public boolean deleteUser(UserAccount account) {
        UserAccount signedIn = AuthService.getInstance().getCurrentUser();
        Validator.requireTrue(signedIn == null || signedIn.getId() != account.getId(),
                "You cannot delete the account you are signed in with.");
        boolean removed = userAccountDao.delete(account.getId());
        if (removed) {
            personDao.delete(account.getPersonId());
            auditService.record(AuditAction.DELETE, account, "Account deleted");
        }
        return removed;
    }

    /**
     * Administrative password reset.
     *
     * @param userId        the account to reset
     * @param plainPassword the new password
     */
    public void resetPassword(int userId, String plainPassword) {
        Validator.requirePassword(plainPassword);
        String salt = PasswordUtil.generateSalt();
        userAccountDao.updatePassword(userId, salt, PasswordUtil.hash(salt, plainPassword));
        auditService.record(AuditAction.UPDATE, "UserAccount", userId, "Password reset by administrator");
    }

    /* ------------------------ organization / enterprise ------------------ */

    public Enterprise saveEnterprise(Enterprise enterprise) {
        Validator.requireText(enterprise.getName(), "Enterprise name", 120);
        if (enterprise.isPersisted()) {
            enterpriseDao.update(enterprise);
            auditService.record(AuditAction.UPDATE, enterprise, "Enterprise updated");
        } else {
            enterpriseDao.insert(enterprise);
            auditService.record(AuditAction.CREATE, enterprise, "Enterprise created");
        }
        return enterprise;
    }

    public boolean deleteEnterprise(Enterprise enterprise) {
        boolean removed = new EnterpriseDao().delete(enterprise.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, enterprise, "Enterprise deleted");
        }
        return removed;
    }

    public Organization saveOrganization(Organization organization) {
        Validator.requireText(organization.getName(), "Organization name", 120);
        Validator.requireTrue(organization.getEnterpriseId() > 0,
                "Please choose the owning enterprise.");
        if (organization.isPersisted()) {
            organizationDao.update(organization);
            auditService.record(AuditAction.UPDATE, organization, "Organization updated");
        } else {
            organizationDao.insert(organization);
            auditService.record(AuditAction.CREATE, organization, "Organization created");
        }
        return organization;
    }

    public boolean deleteOrganization(Organization organization) {
        boolean removed = organizationDao.delete(organization.getId());
        if (removed) {
            auditService.record(AuditAction.DELETE, organization, "Organization deleted");
        }
        return removed;
    }
}
