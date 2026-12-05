package com.fitlife.dao;

import com.fitlife.model.MedicalRecord;
import com.fitlife.model.enums.ClearanceStatus;
import com.fitlife.model.enums.RecordType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access for {@code medical_record}, the artefact the healthcare
 * enterprise produces for the gym enterprise.
 *
 * @author INFO5100 Final Project
 */
public class MedicalRecordDao extends AbstractDao<MedicalRecord> {

    @Override
    protected String tableName() {
        return "medical_record";
    }

    @Override
    protected String idColumn() {
        return "record_id";
    }

    @Override
    protected String selectSql() {
        return "SELECT medical_record.record_id, medical_record.member_user_id, "
                + "medical_record.clinician_user_id, medical_record.record_type, "
                + "medical_record.clearance_status, medical_record.blood_pressure, "
                + "medical_record.heart_rate, medical_record.height_cm, medical_record.weight_kg, "
                + "medical_record.bmi, medical_record.diagnosis, medical_record.recommendation, "
                + "medical_record.record_date, "
                + "CONCAT(member_person.first_name, ' ', member_person.last_name) AS member_name, "
                + "CONCAT(clinician_person.first_name, ' ', clinician_person.last_name) AS clinician_name "
                + "FROM medical_record "
                + "JOIN user_account member_user ON member_user.user_id = medical_record.member_user_id "
                + "JOIN person member_person ON member_person.person_id = member_user.person_id "
                + "JOIN user_account clinician_user ON clinician_user.user_id = medical_record.clinician_user_id "
                + "JOIN person clinician_person ON clinician_person.person_id = clinician_user.person_id";
    }

    @Override
    protected String orderBy() {
        return " ORDER BY medical_record.record_date DESC";
    }

    @Override
    protected MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord record = new MedicalRecord();
        record.setId(rs.getInt("record_id"));
        record.setMemberUserId(rs.getInt("member_user_id"));
        record.setClinicianUserId(rs.getInt("clinician_user_id"));
        record.setRecordType(RecordType.fromDb(rs.getString("record_type")));
        record.setClearanceStatus(ClearanceStatus.fromDb(rs.getString("clearance_status")));
        record.setBloodPressure(rs.getString("blood_pressure"));
        record.setHeartRate(nullableInt(rs, "heart_rate"));
        record.setHeightCm(rs.getBigDecimal("height_cm"));
        record.setWeightKg(rs.getBigDecimal("weight_kg"));
        record.setBmi(rs.getBigDecimal("bmi"));
        record.setDiagnosis(rs.getString("diagnosis"));
        record.setRecommendation(rs.getString("recommendation"));
        record.setRecordDate(localDateTime(rs, "record_date"));
        record.setMemberName(rs.getString("member_name"));
        record.setClinicianName(rs.getString("clinician_name"));
        return record;
    }

    @Override
    public MedicalRecord insert(MedicalRecord record) {
        int id = executeInsert(
                "INSERT INTO medical_record (member_user_id, clinician_user_id, record_type, "
                        + "clearance_status, blood_pressure, heart_rate, height_cm, weight_kg, "
                        + "bmi, diagnosis, recommendation, record_date) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                record.getMemberUserId(), record.getClinicianUserId(), record.getRecordType(),
                record.getClearanceStatus(), record.getBloodPressure(), record.getHeartRate(),
                record.getHeightCm(), record.getWeightKg(), record.getBmi(),
                record.getDiagnosis(), record.getRecommendation(),
                record.getRecordDate() == null
                        ? java.time.LocalDateTime.now() : record.getRecordDate());
        record.setId(id);
        return record;
    }

    @Override
    public boolean update(MedicalRecord record) {
        return executeUpdate(
                "UPDATE medical_record SET member_user_id = ?, clinician_user_id = ?, "
                        + "record_type = ?, clearance_status = ?, blood_pressure = ?, "
                        + "heart_rate = ?, height_cm = ?, weight_kg = ?, bmi = ?, diagnosis = ?, "
                        + "recommendation = ? WHERE record_id = ?",
                record.getMemberUserId(), record.getClinicianUserId(), record.getRecordType(),
                record.getClearanceStatus(), record.getBloodPressure(), record.getHeartRate(),
                record.getHeightCm(), record.getWeightKg(), record.getBmi(),
                record.getDiagnosis(), record.getRecommendation(), record.getId()) > 0;
    }

    /**
     * @param memberUserId the member's account id
     * @return the member's clinical history, newest first
     */
    public List<MedicalRecord> findByMember(int memberUserId) {
        return query(selectSql() + " WHERE medical_record.member_user_id = ?" + orderBy(),
                memberUserId);
    }

    /**
     * @param clinicianUserId the doctor's or physiotherapist's account id
     * @return the records that clinician produced
     */
    public List<MedicalRecord> findByClinician(int clinicianUserId) {
        return query(selectSql() + " WHERE medical_record.clinician_user_id = ?" + orderBy(),
                clinicianUserId);
    }

    /**
     * @param type the kind of record
     * @return the matching records
     */
    public List<MedicalRecord> findByType(RecordType type) {
        return query(selectSql() + " WHERE medical_record.record_type = ?" + orderBy(), type);
    }

    /**
     * @return how many records sit in each clearance state, for the chart
     */
    public java.util.Map<String, Integer> countByClearanceStatus() {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        String sql = "SELECT clearance_status, COUNT(*) AS total "
                + "FROM medical_record GROUP BY clearance_status";
        try (java.sql.PreparedStatement ps = connection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(ClearanceStatus.fromDb(rs.getString("clearance_status")).getLabel(),
                        rs.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not aggregate medical records: " + ex.getMessage(), ex);
        }
        return counts;
    }
}
