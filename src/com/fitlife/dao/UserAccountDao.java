package com.fitlife.dao;

import com.fitlife.model.Person;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.Gender;
import com.fitlife.model.enums.UserRole;
import com.fitlife.model.enums.UserStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.StringJoiner;

/**
 * Data access for {@code user_account}, joined with {@code person},
 * {@code organization} and {@code enterprise} so that one query returns
 * everything the screens need.
 *
 * @author INFO5100 Final Project
 */
public class UserAccountDao extends AbstractDao<UserAccount> {

    @Override
    protected String tableName() {
        return "user_account";
    }

    @Override
    protected String idColumn() {
        return "user_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT user_account.user_id, user_account.person_id, "
                + "user_account.organization_id, user_account.username, "
                + "user_account.password_hash, user_account.salt, user_account.role, "
                + "user_account.status, user_account.created_date, user_account.last_login, "
                + "person.first_name, person.last_name, person.email, person.phone, "
                + "person.date_of_birth, person.gender, person.address, "
                + "organization.name AS organization_name, organization.enterprise_id, "
                + "enterprise.name AS enterprise_name "
                + "FROM user_account "
                + "JOIN person ON person.person_id = user_account.person_id "
                + "JOIN organization ON organization.organization_id = user_account.organization_id "
                + "JOIN enterprise ON enterprise.enterprise_id = organization.enterprise_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY person.last_name, person.first_name";
    }

    @Override
    protected UserAccount mapRow(ResultSet rs) throws SQLException {
        UserAccount user = new UserAccount();
        user.setId(rs.getInt("user_id"));
        user.setPersonId(rs.getInt("person_id"));
        user.setOrganizationId(rs.getInt("organization_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSalt(rs.getString("salt"));
        user.setRole(UserRole.fromDb(rs.getString("role")));
        user.setStatus(UserStatus.fromDb(rs.getString("status")));
        user.setCreatedDate(localDateTime(rs, "created_date"));
        user.setLastLogin(localDateTime(rs, "last_login"));

        Person person = new Person();
        person.setId(rs.getInt("person_id"));
        person.setFirstName(rs.getString("first_name"));
        person.setLastName(rs.getString("last_name"));
        person.setEmail(rs.getString("email"));
        person.setPhone(rs.getString("phone"));
        person.setDateOfBirth(localDate(rs, "date_of_birth"));
        person.setGender(Gender.fromDb(rs.getString("gender")));
        person.setAddress(rs.getString("address"));
        user.setPerson(person);

        user.setOrganizationName(rs.getString("organization_name"));
        user.setEnterpriseId(rs.getInt("enterprise_id"));
        user.setEnterpriseName(rs.getString("enterprise_name"));
        return user;
    }

    @Override
    public UserAccount insert(UserAccount user) {
        int id = executeInsert(
                "INSERT INTO user_account (person_id, organization_id, username, "
                        + "password_hash, salt, role, status) VALUES (?,?,?,?,?,?,?)",
                user.getPersonId(), user.getOrganizationId(), user.getUsername(),
                user.getPasswordHash(), user.getSalt(), user.getRole(), user.getStatus());
        user.setId(id);
        return user;
    }

    @Override
    public boolean update(UserAccount user) {
        return executeUpdate(
                "UPDATE user_account SET organization_id = ?, username = ?, role = ?, "
                        + "status = ? WHERE user_id = ?",
                user.getOrganizationId(), user.getUsername(), user.getRole(),
                user.getStatus(), user.getId()) > 0;
    }

    /* --------------------------- extra finders --------------------------- */

    /**
     * @param username the login name
     * @return the account, or {@code null}
     */
    public UserAccount findByUsername(String username) {
        return queryOne(selectSql() + " WHERE user_account.username = ?", username);
    }

    /**
     * @param roles the roles to include
     * @return every account holding one of the roles
     */
    public List<UserAccount> findByRoles(UserRole... roles) {
        if (roles == null || roles.length == 0) {
            return findAll();
        }
        StringJoiner placeholders = new StringJoiner(",", "(", ")");
        Object[] params = new Object[roles.length];
        for (int i = 0; i < roles.length; i++) {
            placeholders.add("?");
            params[i] = roles[i].name();
        }
        return query(selectSql() + " WHERE user_account.role IN " + placeholders + orderBy(), params);
    }

    /**
     * @param organizationId the owning organization
     * @return its staff and members
     */
    public List<UserAccount> findByOrganization(int organizationId) {
        return query(selectSql() + " WHERE user_account.organization_id = ?" + orderBy(),
                organizationId);
    }

    /**
     * @param enterpriseId the owning enterprise
     * @return every account inside that enterprise
     */
    public List<UserAccount> findByEnterprise(int enterpriseId) {
        return query(selectSql() + " WHERE organization.enterprise_id = ?" + orderBy(), enterpriseId);
    }

    /**
     * @param text a fragment of the username, name or e-mail address
     * @return the matching accounts
     */
    public List<UserAccount> search(String text) {
        String pattern = "%" + (text == null ? "" : text.trim()) + "%";
        return query(selectSql()
                        + " WHERE user_account.username LIKE ? OR person.first_name LIKE ? "
                        + "OR person.last_name LIKE ? OR person.email LIKE ?" + orderBy(),
                pattern, pattern, pattern, pattern);
    }

    /**
     * @param username the login name to check
     * @return {@code true} when the name is already taken
     */
    public boolean usernameExists(String username) {
        return scalarLong("SELECT COUNT(*) FROM user_account WHERE username = ?", username) > 0;
    }

    /**
     * Stamps the moment of a successful sign-in.
     *
     * @param userId the account
     */
    public void touchLastLogin(int userId) {
        executeUpdate("UPDATE user_account SET last_login = ? WHERE user_id = ?",
                LocalDateTime.now(), userId);
    }

    /**
     * Replaces the stored credentials.
     *
     * @param userId the account
     * @param salt   the new salt
     * @param hash   the new digest
     * @return {@code true} when the row changed
     */
    public boolean updatePassword(int userId, String salt, String hash) {
        return executeUpdate(
                "UPDATE user_account SET salt = ?, password_hash = ? WHERE user_id = ?",
                salt, hash, userId) > 0;
    }

    /**
     * @return how many accounts hold each role, as {@code role -> count}
     */
    public java.util.Map<String, Integer> countByRole() {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        String sql = "SELECT role, COUNT(*) AS total FROM user_account GROUP BY role ORDER BY role";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(UserRole.fromDb(rs.getString("role")).getLabel(), rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate users by role: " + ex.getMessage(), ex);
        }
        return counts;
    }
}
