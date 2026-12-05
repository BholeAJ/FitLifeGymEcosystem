package com.fitlife.dao;

import com.fitlife.model.Equipment;
import com.fitlife.model.enums.EquipmentStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access for the {@code equipment} table.
 *
 * @author INFO5100 Final Project
 */
public class EquipmentDao extends AbstractDao<Equipment> {

    @Override
    protected String tableName() {
        return "equipment";
    }

    @Override
    protected String idColumn() {
        return "equipment_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT equipment.equipment_id, equipment.organization_id, equipment.name, "
                + "equipment.category, equipment.serial_no, equipment.purchase_date, "
                + "equipment.status, equipment.last_service_date, "
                + "organization.name AS organization_name "
                + "FROM equipment "
                + "JOIN organization ON organization.organization_id = equipment.organization_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY equipment.name, equipment.serial_no";
    }

    @Override
    protected Equipment mapRow(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(rs.getInt("equipment_id"));
        equipment.setOrganizationId(rs.getInt("organization_id"));
        equipment.setName(rs.getString("name"));
        equipment.setCategory(rs.getString("category"));
        equipment.setSerialNo(rs.getString("serial_no"));
        equipment.setPurchaseDate(localDate(rs, "purchase_date"));
        equipment.setStatus(EquipmentStatus.fromDb(rs.getString("status")));
        equipment.setLastServiceDate(localDate(rs, "last_service_date"));
        equipment.setOrganizationName(rs.getString("organization_name"));
        return equipment;
    }

    @Override
    public Equipment insert(Equipment equipment) {
        int id = executeInsert(
                "INSERT INTO equipment (organization_id, name, category, serial_no, "
                        + "purchase_date, status, last_service_date) VALUES (?,?,?,?,?,?,?)",
                equipment.getOrganizationId(), equipment.getName(), equipment.getCategory(),
                equipment.getSerialNo(), equipment.getPurchaseDate(), equipment.getStatus(),
                equipment.getLastServiceDate());
        equipment.setId(id);
        return equipment;
    }

    @Override
    public boolean update(Equipment equipment) {
        return executeUpdate(
                "UPDATE equipment SET organization_id = ?, name = ?, category = ?, "
                        + "serial_no = ?, purchase_date = ?, status = ?, last_service_date = ? "
                        + "WHERE equipment_id = ?",
                equipment.getOrganizationId(), equipment.getName(), equipment.getCategory(),
                equipment.getSerialNo(), equipment.getPurchaseDate(), equipment.getStatus(),
                equipment.getLastServiceDate(), equipment.getId()) > 0;
    }

    /**
     * @param status the state to filter on
     * @return the matching machines
     */
    public List<Equipment> findByStatus(EquipmentStatus status) {
        return query(selectSql() + " WHERE equipment.status = ?" + orderBy(), status);
    }

    /**
     * @param text a fragment of the name, serial number or category
     * @return the matching machines
     */
    public List<Equipment> search(String text) {
        String pattern = "%" + (text == null ? "" : text.trim()) + "%";
        return query(selectSql()
                        + " WHERE equipment.name LIKE ? OR equipment.serial_no LIKE ? "
                        + "OR equipment.category LIKE ?" + orderBy(),
                pattern, pattern, pattern);
    }

    /**
     * @return how many machines sit in each status, for the dashboard chart
     */
    public Map<String, Integer> countByStatus() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) AS total FROM equipment GROUP BY status";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(EquipmentStatus.fromDb(rs.getString("status")).getLabel(),
                        rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate equipment: " + ex.getMessage(), ex);
        }
        return counts;
    }
}
