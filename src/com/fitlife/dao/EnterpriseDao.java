package com.fitlife.dao;

import com.fitlife.model.Enterprise;
import com.fitlife.model.enums.EnterpriseType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for the {@code enterprise} table.
 *
 * @author INFO5100 Final Project
 */
public class EnterpriseDao extends AbstractDao<Enterprise> {

    @Override
    protected String tableName() {
        return "enterprise";
    }

    @Override
    protected String idColumn() {
        return "enterprise_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT enterprise_id, name, enterprise_type, address, "
                + "contact_email, contact_phone, created_date FROM enterprise";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY name";
    }

    @Override
    protected Enterprise mapRow(ResultSet rs) throws SQLException {
        Enterprise enterprise = new Enterprise();
        enterprise.setId(rs.getInt("enterprise_id"));
        enterprise.setName(rs.getString("name"));
        enterprise.setEnterpriseType(EnterpriseType.fromDb(rs.getString("enterprise_type")));
        enterprise.setAddress(rs.getString("address"));
        enterprise.setContactEmail(rs.getString("contact_email"));
        enterprise.setContactPhone(rs.getString("contact_phone"));
        enterprise.setCreatedDate(localDateTime(rs, "created_date"));
        return enterprise;
    }

    @Override
    public Enterprise insert(Enterprise enterprise) {
        int id = executeInsert(
                "INSERT INTO enterprise (name, enterprise_type, address, contact_email, contact_phone) "
                        + "VALUES (?,?,?,?,?)",
                enterprise.getName(), enterprise.getEnterpriseType(), enterprise.getAddress(),
                enterprise.getContactEmail(), enterprise.getContactPhone());
        enterprise.setId(id);
        return enterprise;
    }

    @Override
    public boolean update(Enterprise enterprise) {
        return executeUpdate(
                "UPDATE enterprise SET name = ?, enterprise_type = ?, address = ?, "
                        + "contact_email = ?, contact_phone = ? WHERE enterprise_id = ?",
                enterprise.getName(), enterprise.getEnterpriseType(), enterprise.getAddress(),
                enterprise.getContactEmail(), enterprise.getContactPhone(), enterprise.getId()) > 0;
    }

    /**
     * @return the enterprises that take part in the business workflow,
     *         excluding the platform operator
     */
    public List<Enterprise> findOperational() {
        return query(selectSql() + " WHERE enterprise_type <> 'SYSTEM'" + orderBy());
    }
}
