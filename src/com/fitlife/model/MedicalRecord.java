package com.fitlife.model;

import com.fitlife.model.enums.ClearanceStatus;
import com.fitlife.model.enums.RecordType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * A clinical record produced by the MedCheck Sports Clinic for a gym member.
 *
 * <p>This is the artefact that crosses the enterprise boundary: the clinic
 * creates it, the gym reads it to decide what a member is allowed to do.</p>
 *
 * @author INFO5100 Final Project
 */
public class MedicalRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private int memberUserId;
    private int clinicianUserId;
    private RecordType recordType = RecordType.CLEARANCE;
    private ClearanceStatus clearanceStatus = ClearanceStatus.PENDING;
    private String bloodPressure;
    private Integer heartRate;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private BigDecimal bmi;
    private String diagnosis;
    private String recommendation;
    private LocalDateTime recordDate;

    /* ---- populated by DAO joins ---- */
    private String memberName;
    private String clinicianName;

    @Override
    public String getDisplayName() {
        return recordType.getLabel() + " - "
                + (memberName == null ? "member #" + memberUserId : memberName);
    }

    @Override
    public String getAuditSummary() {
        return "Medical record #" + getId() + " (" + getDisplayName() + ")";
    }

    /**
     * Recalculates the BMI from the current height and weight.
     *
     * @return the BMI, or {@code null} when height or weight is missing
     */
    public BigDecimal calculateBmi() {
        if (heightCm == null || weightKg == null
                || heightCm.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal heightMetres = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal squared = heightMetres.multiply(heightMetres);
        if (squared.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return weightKg.divide(squared, 2, RoundingMode.HALF_UP);
    }

    /**
     * @return a plain-language BMI band
     */
    public String getBmiCategory() {
        BigDecimal value = bmi != null ? bmi : calculateBmi();
        if (value == null) {
            return "Unknown";
        }
        double v = value.doubleValue();
        if (v < 18.5) {
            return "Underweight";
        }
        if (v < 25.0) {
            return "Healthy";
        }
        if (v < 30.0) {
            return "Overweight";
        }
        return "Obese";
    }

    /* ------------------------------ accessors ---------------------------- */

    public int getMemberUserId() {
        return memberUserId;
    }

    public void setMemberUserId(int memberUserId) {
        this.memberUserId = memberUserId;
    }

    public int getClinicianUserId() {
        return clinicianUserId;
    }

    public void setClinicianUserId(int clinicianUserId) {
        this.clinicianUserId = clinicianUserId;
    }

    public RecordType getRecordType() {
        return recordType;
    }

    public void setRecordType(RecordType recordType) {
        this.recordType = recordType;
    }

    public ClearanceStatus getClearanceStatus() {
        return clearanceStatus;
    }

    public void setClearanceStatus(ClearanceStatus clearanceStatus) {
        this.clearanceStatus = clearanceStatus;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public BigDecimal getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(BigDecimal heightCm) {
        this.heightCm = heightCm;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public BigDecimal getBmi() {
        return bmi;
    }

    public void setBmi(BigDecimal bmi) {
        this.bmi = bmi;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public LocalDateTime getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDateTime recordDate) {
        this.recordDate = recordDate;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getClinicianName() {
        return clinicianName;
    }

    public void setClinicianName(String clinicianName) {
        this.clinicianName = clinicianName;
    }
}
