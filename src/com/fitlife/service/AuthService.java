package com.fitlife.service;

import com.fitlife.dao.UserAccountDao;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.AuditAction;
import com.fitlife.util.AppLogger;
import com.fitlife.util.PasswordUtil;
import com.fitlife.util.Validator;

/**
 * Authentication and the signed-in session.
 *
 * <p>A singleton, because exactly one user is signed in at a time in a desktop
 * application and every screen needs to know who that is.</p>
 *
 * @author INFO5100 Final Project
 */
public final class AuthService {

    /** Raised when credentials are wrong or the account may not sign in. */
    public static class AuthenticationException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public AuthenticationException(String message) {
            super(message);
        }
    }

    private static AuthService instance;

    private final UserAccountDao userAccountDao = new UserAccountDao();
    private final AuditService auditService = new AuditService();
    private UserAccount currentUser;

    private AuthService() {
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    /**
     * Verifies credentials and starts a session.
     *
     * @param username the login name
     * @param password the plain-text password
     * @return the signed-in account
     * @throws AuthenticationException when the credentials are not accepted
     */
    public UserAccount login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Please enter both a username and a password.");
        }
        UserAccount user = userAccountDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.verify(user.getSalt(), password, user.getPasswordHash())) {
            throw new AuthenticationException("Incorrect username or password.");
        }
        if (!user.canLogin()) {
            throw new AuthenticationException(
                    "This account is " + user.getStatus().getLabel().toLowerCase()
                            + ". Please contact an administrator.");
        }
        userAccountDao.touchLastLogin(user.getId());
        this.currentUser = user;
        auditService.recordSession(user.getUsername(), AuditAction.LOGIN);
        AppLogger.info("User " + user.getUsername() + " signed in as " + user.getRole());
        return user;
    }

    /** Ends the session. */
    public void logout() {
        if (currentUser != null) {
            auditService.recordSession(currentUser.getUsername(), AuditAction.LOGOUT);
            AppLogger.info("User " + currentUser.getUsername() + " signed out.");
        }
        currentUser = null;
    }

    /**
     * @return the signed-in account, or {@code null}
     */
    public UserAccount getCurrentUser() {
        return currentUser;
    }

    /**
     * @return {@code true} when somebody is signed in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Changes the signed-in user's own password.
     *
     * @param currentPassword the existing password, for confirmation
     * @param newPassword     the replacement
     */
    public void changeOwnPassword(String currentPassword, String newPassword) {
        if (currentUser == null) {
            throw new AuthenticationException("Nobody is signed in.");
        }
        if (!PasswordUtil.verify(currentUser.getSalt(), currentPassword,
                currentUser.getPasswordHash())) {
            throw new AuthenticationException("The current password is not correct.");
        }
        Validator.requirePassword(newPassword);
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(salt, newPassword);
        userAccountDao.updatePassword(currentUser.getId(), salt, hash);
        currentUser.setSalt(salt);
        currentUser.setPasswordHash(hash);
        auditService.record(AuditAction.UPDATE, currentUser, "Password changed");
    }
}
