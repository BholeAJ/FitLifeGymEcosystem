package com.fitlife.dao;

import com.fitlife.model.Organization;
import com.fitlife.model.enums.OrganizationType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the {@code organization} table. Every query joins
 * {@code enterprise} so the UI can display the owning business.
 *
 * @author INFO5100 Final Project
 */
public class OrganizationDao extends AbstractDao<Organization> {

    @Override
    protected String tableName() {
        return "organization";
    }

    @Override
    protected String idColumn() {
        return "organization_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT organization.organization_id, organization.enterprise_id, "
                + "organization.name, organization.org_type, organization.description, "
                + "organization.created_date, enterprise.name AS enterprise_name "
                + "FROM organization "
                + "JOIN enterprise ON enterprise.enterprise_id = organization.enterprise_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY enterprise.name, organization.name";
    }

    @Override
    protected Organization mapRow(ResultSet rs) throws SQLException {
        Organization organization = new Organization();
        organization.setId(rs.getInt("organization_id"));
        organization.setEnterpriseId(rs.getInt("enterprise_id"));
        organization.setName(rs.getString("name"));
        organization.setOrganizationType(OrganizationType.fromDb(rs.getString("org_type")));
        organization.setDescription(rs.getString("description"));
        organization.setCreatedDate(localDateTime(rs, "created_date"));
        organization.setEnterpriseName(rs.getString("enterprise_name"));
        return organization;
    }

    @Override
    public Organization insert(Organization organization) {
        int id = executeInsert(
                "INSERT INTO organization (enterprise_id, name, org_type, description) "
                        + "VALUES (?,?,?,?)",
                organization.getEnterpriseId(), organization.getName(),
                organization.getOrganizationType(), organization.getDescription());
        organization.setId(id);
        return organization;
    }

    @Override
    public boolean update(Organization organization) {
        return executeUpdate(
                "UPDATE organization SET enterprise_id = ?, name = ?, org_type = ?, "
                        + "description = ? WHERE organization_id = ?",
                organization.getEnterpriseId(), organization.getName(),
                organization.getOrganizationType(), organization.getDescription(),
                organization.getId()) > 0;
    }

    /**
     * @param enterpriseId the owning enterprise
     * @return its departments
     */
    public List<Organization> findByEnterprise(int enterpriseId) {
        return query(selectSql() + " WHERE organization.enterprise_id = ?" + orderBy(), enterpriseId);
    }

    /**
     * @param type the functional type
     * @return the first organization of that type, or {@code null}
     */
    public Organization findByType(OrganizationType type) {
        return queryOne(selectSql() + " WHERE organization.org_type = ?" + orderBy(), type);
    }
}
