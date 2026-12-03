package com.fitlife.model;

import com.fitlife.model.enums.UserRole;
import com.fitlife.model.enums.UserStatus;

import java.time.LocalDateTime;

/**
 * A login account: the link between a {@link Person}, the
 * {@link Organization} they work in and the {@link UserRole} they play.
 *
 * <p>The password is never held in clear text; only the salt and the SHA-256
 * digest produced by {@code PasswordUtil} are stored.</p>
 *
 * @author INFO5100 Final Project
 */
public class UserAccount extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int personId;
    private int organizationId;
    private String username;
    private String passwordHash;
    private String salt;
    private UserRole role = UserRole.MEMBER;
    private UserStatus status = UserStatus.ACTIVE;
    private LocalDateTime lastLogin;

    /* ---- populated by DAO joins so the UI can show names, not ids ---- */
    private Person person;
    private String organizationName;
    private int enterpriseId;
    private String enterpriseName;

    public UserAccount() {
    }

    @Override
    public String getDisplayName() {
        String name = person == null ? username : person.getFullName();
        return name + " (" + username + ")";
    }

    @Override
    public String getAuditSummary() {
        return "User " + username + " (#" + getId() + ")";
    }

    /**
     * @return the person's full name, falling back to the username
     */
    public String getFullName() {
        return person == null ? username : person.getFullName();
    }

    /**
     * @return {@code true} when this account may sign in
     */
    public boolean canLogin() {
        return status != null && status.canLogin();
    }

    /**
     * @return {@code true} for the administrative roles
     */
    public boolean isAdmin() {
        return role != null && role.isAdministrative();
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getPersonId() {
        return personId;
    }

    public void setPersonId(int personId) {
        this.personId = personId;
    }

    public int getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
        if (person != null) {
            this.personId = person.getId();
        }
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public int getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(int enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public String getEnterpriseName() {
        return enterpriseName;
    }

    public void setEnterpriseName(String enterpriseName) {
        this.enterpriseName = enterpriseName;
    }
}
