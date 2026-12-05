package com.fitlife.dao;

import com.fitlife.model.WorkRequest;
import com.fitlife.model.WorkRequestFactory;
import com.fitlife.model.enums.Priority;
import com.fitlife.model.enums.RequestStatus;
import com.fitlife.model.enums.RequestType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data access for {@code work_request}.
 *
 * <p>The table uses single-table inheritance: {@code request_type} is the
 * discriminator and {@link WorkRequestFactory} turns it into the right
 * subclass, so {@link #mapRow(ResultSet)} returns a polymorphic
 * {@link WorkRequest} without the DAO knowing the concrete types.</p>
 *
 * @author INFO5100 Final Project
 */
public class WorkRequestDao extends AbstractDao<WorkRequest> {

    @Override
    protected String tableName() {
        return "work_request";
    }

    @Override
    protected String idColumn() {
        return "request_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT work_request.request_id, work_request.request_type, work_request.subject, "
                + "work_request.message, work_request.sender_user_id, work_request.receiver_user_id, "
                + "work_request.sender_org_id, work_request.receiver_org_id, work_request.status, "
                + "work_request.priority, work_request.resolution, work_request.related_entity_id, "
                + "work_request.created_date, work_request.updated_date, work_request.resolved_date, "
                + "CONCAT(sender_person.first_name, ' ', sender_person.last_name) AS sender_name, "
                + "CONCAT(receiver_person.first_name, ' ', receiver_person.last_name) AS receiver_name, "
                + "sender_org.name AS sender_org_name, receiver_org.name AS receiver_org_name, "
                + "sender_ent.name AS sender_enterprise_name, receiver_ent.name AS receiver_enterprise_name "
                + "FROM work_request "
                + "JOIN user_account sender_user ON sender_user.user_id = work_request.sender_user_id "
                + "JOIN person sender_person ON sender_person.person_id = sender_user.person_id "
                + "LEFT JOIN user_account receiver_user ON receiver_user.user_id = work_request.receiver_user_id "
                + "LEFT JOIN person receiver_person ON receiver_person.person_id = receiver_user.person_id "
                + "JOIN organization sender_org ON sender_org.organization_id = work_request.sender_org_id "
                + "JOIN organization receiver_org ON receiver_org.organization_id = work_request.receiver_org_id "
                + "JOIN enterprise sender_ent ON sender_ent.enterprise_id = sender_org.enterprise_id "
                + "JOIN enterprise receiver_ent ON receiver_ent.enterprise_id = receiver_org.enterprise_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY FIELD(work_request.status,'PENDING','IN_PROGRESS','APPROVED',"
                + "'COMPLETED','REJECTED','CANCELLED'), "
                + "FIELD(work_request.priority,'URGENT','HIGH','MEDIUM','LOW'), "
                + "work_request.created_date DESC";
    }

    @Override
    protected WorkRequest mapRow(ResultSet rs) throws SQLException {
        RequestType type = RequestType.fromDb(rs.getString("request_type"));
        WorkRequest request = WorkRequestFactory.create(type);

        request.setId(rs.getInt("request_id"));
        request.setSubject(rs.getString("subject"));
        request.setMessage(rs.getString("message"));
        request.setSenderUserId(rs.getInt("sender_user_id"));
        request.setReceiverUserId(nullableInt(rs, "receiver_user_id"));
        request.setSenderOrgId(rs.getInt("sender_org_id"));
        request.setReceiverOrgId(rs.getInt("receiver_org_id"));
        request.setStatus(RequestStatus.fromDb(rs.getString("status")));
        request.setPriority(Priority.fromDb(rs.getString("priority")));
        request.setResolution(rs.getString("resolution"));
        request.setRelatedEntityId(nullableInt(rs, "related_entity_id"));
        request.setCreatedDate(localDateTime(rs, "created_date"));
        request.setUpdatedDate(localDateTime(rs, "updated_date"));
        request.setResolvedDate(localDateTime(rs, "resolved_date"));

        request.setSenderName(rs.getString("sender_name"));
        request.setReceiverName(rs.getString("receiver_name"));
        request.setSenderOrgName(rs.getString("sender_org_name"));
        request.setReceiverOrgName(rs.getString("receiver_org_name"));
        request.setSenderEnterpriseName(rs.getString("sender_enterprise_name"));
        request.setReceiverEnterpriseName(rs.getString("receiver_enterprise_name"));
        return request;
    }

    @Override
    public WorkRequest insert(WorkRequest request) {
        int id = executeInsert(
                "INSERT INTO work_request (request_type, subject, message, sender_user_id, "
                        + "receiver_user_id, sender_org_id, receiver_org_id, status, priority, "
                        + "resolution, related_entity_id) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                request.getRequestType(), request.getSubject(), request.getMessage(),
                request.getSenderUserId(), request.getReceiverUserId(), request.getSenderOrgId(),
                request.getReceiverOrgId(), request.getStatus(), request.getPriority(),
                request.getResolution(), request.getRelatedEntityId());
        request.setId(id);
        return request;
    }

    @Override
    public boolean update(WorkRequest request) {
        return executeUpdate(
                "UPDATE work_request SET subject = ?, message = ?, receiver_user_id = ?, "
                        + "status = ?, priority = ?, resolution = ?, related_entity_id = ?, "
                        + "updated_date = NOW(), resolved_date = ? WHERE request_id = ?",
                request.getSubject(), request.getMessage(), request.getReceiverUserId(),
                request.getStatus(), request.getPriority(), request.getResolution(),
                request.getRelatedEntityId(), request.getResolvedDate(), request.getId()) > 0;
    }

    /* --------------------------- queue queries --------------------------- */

    /**
     * @param organizationId the receiving organization
     * @return everything addressed to that organization
     */
    public List<WorkRequest> findByReceiverOrganization(int organizationId) {
        return query(selectSql() + " WHERE work_request.receiver_org_id = ?" + orderBy(),
                organizationId);
    }

    /**
     * @param organizationId the receiving organization
     * @return only the requests that still need attention
     */
    public List<WorkRequest> findOpenForOrganization(int organizationId) {
        return query(selectSql()
                        + " WHERE work_request.receiver_org_id = ? "
                        + "AND work_request.status IN ('PENDING','IN_PROGRESS')" + orderBy(),
                organizationId);
    }

    /**
     * @param userId the sender
     * @return the requests that user raised
     */
    public List<WorkRequest> findBySender(int userId) {
        return query(selectSql() + " WHERE work_request.sender_user_id = ?" + orderBy(), userId);
    }

    /**
     * @param userId the assignee
     * @return the requests assigned to that user
     */
    public List<WorkRequest> findByReceiver(int userId) {
        return query(selectSql() + " WHERE work_request.receiver_user_id = ?" + orderBy(), userId);
    }

    /**
     * @param type the request type
     * @return every request of that type
     */
    public List<WorkRequest> findByType(RequestType type) {
        return query(selectSql() + " WHERE work_request.request_type = ?" + orderBy(), type);
    }

    /**
     * @return only the requests exchanged between two different enterprises
     */
    public List<WorkRequest> findCrossEnterprise() {
        return query(selectSql()
                + " WHERE sender_org.enterprise_id <> receiver_org.enterprise_id" + orderBy());
    }

    /* ----------------------------- aggregates ---------------------------- */

    /**
     * @return request counts per status, for the dashboard chart
     */
    public Map<String, Integer> countByStatus() {
        return aggregate("SELECT status AS k, COUNT(*) AS total FROM work_request GROUP BY status",
                true);
    }

    /**
     * @return request counts per type, for the dashboard chart
     */
    public Map<String, Integer> countByType() {
        return aggregate("SELECT request_type AS k, COUNT(*) AS total FROM work_request "
                + "GROUP BY request_type", false);
    }

    private Map<String, Integer> aggregate(String sql, boolean statusLabels) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String key = rs.getString("k");
                String label = statusLabels
                        ? RequestStatus.fromDb(key).getLabel()
                        : RequestType.fromDb(key).getLabel();
                counts.put(label, rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate work requests: " + ex.getMessage(), ex);
        }
        return counts;
    }

    /**
     * @return the number of requests that are still open
     */
    public long countOpen() {
        return scalarLong("SELECT COUNT(*) FROM work_request "
                + "WHERE status IN ('PENDING','IN_PROGRESS')");
    }

    /**
     * @return the number of requests exchanged across the enterprise boundary
     */
    public long countCrossEnterprise() {
        return scalarLong("SELECT COUNT(*) FROM work_request "
                + "JOIN organization sender_org ON sender_org.organization_id = work_request.sender_org_id "
                + "JOIN organization receiver_org ON receiver_org.organization_id = work_request.receiver_org_id "
                + "WHERE sender_org.enterprise_id <> receiver_org.enterprise_id");
    }
}
