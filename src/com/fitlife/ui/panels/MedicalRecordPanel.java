package com.fitlife.ui.panels;

import com.fitlife.model.MedicalRecord;
import com.fitlife.model.UserAccount;
import com.fitlife.model.enums.ClearanceStatus;
import com.fitlife.model.enums.RecordType;
import com.fitlife.service.MedicalService;
import com.fitlife.service.UserService;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;
import com.fitlife.util.Validator;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Clinical records held by MedCheck Sports Clinic.
 *
 * <p>Clinicians maintain them; a member sees only their own, which is how the
 * gym side of the ecosystem learns what a member is cleared to do.</p>
 *
 * @author INFO5100 Final Project
 */
public class MedicalRecordPanel extends AbstractCrudPanel<MedicalRecord> {

    private static final long serialVersionUID = 1L;

    private final MedicalService medicalService = new MedicalService();
    private final UserService userService = new UserService();
    private final boolean ownOnly;

    /**
     * @param ownOnly {@code true} to show only the signed-in member's records
     */
    public MedicalRecordPanel(boolean ownOnly) {
        super(ownOnly ? "My Medical Records" : "Medical Records",
                ownOnly
                        ? "Clearances and assessments issued for you by MedCheck Sports Clinic."
                        : "Clearances and physiotherapy assessments issued to gym members.",
                ownOnly ? Options.readOnly() : Options.all());
        this.ownOnly = ownOnly;
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Date", "Member", "Clinician", "Type", "Outcome",
                "BP", "HR", "BMI", "Band", "Findings", "Recommendation"};
    }

    @Override
    protected Object[] row(MedicalRecord record) {
        return new Object[]{
                record.getId(),
                DateUtil.format(record.getRecordDate()),
                record.getMemberName(),
                record.getClinicianName(),
                record.getRecordType().getLabel(),
                record.getClearanceStatus().getLabel(),
                record.getBloodPressure(),
                record.getHeartRate(),
                record.getBmi(),
                record.getBmiCategory(),
                record.getDiagnosis(),
                record.getRecommendation()
        };
    }

    @Override
    protected String createLabel() {
        return "New record";
    }

    @Override
    protected List<MedicalRecord> loadItems() {
        UserAccount user = currentUser();
        List<MedicalRecord> records = ownOnly && user != null
                ? medicalService.findForMember(user.getId())
                : medicalService.findAll();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return records;
        }
        return records.stream()
                .filter(record -> (record.getMemberName() + " " + record.getClinicianName()
                        + " " + record.getDiagnosis()).toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(MedicalRecord existing) {
        MedicalRecord record = existing == null ? new MedicalRecord() : existing;
        List<UserAccount> members = userService.findMembers();
        if (members.isEmpty()) {
            Dialogs.warn(this, "There are no members to record an assessment for.");
            return;
        }
        UserAccount selectedMember = members.get(0);
        for (UserAccount member : members) {
            if (member.getId() == record.getMemberUserId()) {
                selectedMember = member;
                break;
            }
        }

        FormBuilder form = new FormBuilder();
        JComboBox<UserAccount> member = form.addCombo("Member", members, selectedMember);
        JComboBox<RecordType> type = form.addCombo("Record type", RecordType.values(),
                record.getRecordType());
        JComboBox<ClearanceStatus> outcome = form.addCombo("Outcome", ClearanceStatus.values(),
                record.getClearanceStatus());
        JTextField bloodPressure = form.addText("Blood pressure", record.getBloodPressure());
        JTextField heartRate = form.addText("Heart rate (bpm)",
                record.getHeartRate() == null ? "" : String.valueOf(record.getHeartRate()));
        JTextField height = form.addText("Height (cm)",
                record.getHeightCm() == null ? "" : record.getHeightCm().toPlainString());
        JTextField weight = form.addText("Weight (kg)",
                record.getWeightKg() == null ? "" : record.getWeightKg().toPlainString());
        JTextField diagnosis = form.addText("Findings", record.getDiagnosis());
        JTextArea recommendation = form.addTextArea("Recommendation",
                record.getRecommendation(), 3);
        form.addNote("BMI is recalculated automatically from height and weight.");

        if (!form.show(this, existing == null ? "New medical record" : "Edit medical record")) {
            return;
        }
        UserAccount chosen = (UserAccount) member.getSelectedItem();
        record.setMemberUserId(chosen == null ? 0 : chosen.getId());
        record.setClinicianUserId(currentUser() == null ? 0 : currentUser().getId());
        record.setRecordType((RecordType) type.getSelectedItem());
        record.setClearanceStatus((ClearanceStatus) outcome.getSelectedItem());
        record.setBloodPressure(bloodPressure.getText());
        record.setHeartRate(Validator.optionalInt(heartRate.getText(), "Heart rate"));
        Double heightValue = Validator.optionalDecimal(height.getText(), "Height");
        Double weightValue = Validator.optionalDecimal(weight.getText(), "Weight");
        record.setHeightCm(heightValue == null ? null : BigDecimal.valueOf(heightValue));
        record.setWeightKg(weightValue == null ? null : BigDecimal.valueOf(weightValue));
        record.setDiagnosis(diagnosis.getText());
        record.setRecommendation(recommendation.getText());
        medicalService.save(record);
        refresh();
        setStatus("Saved medical record #" + record.getId());
    }

    @Override
    protected boolean deleteItem(MedicalRecord record) {
        return medicalService.delete(record);
    }
}
