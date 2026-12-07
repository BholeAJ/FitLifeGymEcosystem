package com.fitlife.ui.panels;

import com.fitlife.model.Equipment;
import com.fitlife.model.Organization;
import com.fitlife.model.enums.EquipmentStatus;
import com.fitlife.service.EquipmentService;
import com.fitlife.service.UserService;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;
import com.fitlife.util.DateUtil;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.util.List;

/**
 * The asset register kept by Facility Maintenance.
 *
 * @author INFO5100 Final Project
 */
public class EquipmentPanel extends AbstractCrudPanel<Equipment> {

    private static final long serialVersionUID = 1L;

    private final EquipmentService equipmentService = new EquipmentService();
    private final UserService userService = new UserService();
    private final boolean readOnly;

    /**
     * @param readOnly {@code true} for roles that may look but not change
     */
    public EquipmentPanel(boolean readOnly) {
        super("Equipment Register",
                "Machines on the gym floor, their condition and when they were last serviced.",
                readOnly ? Options.readOnly() : Options.all());
        this.readOnly = readOnly;
        if (!readOnly) {
            addSelectionAction("Mark serviced", UITheme.SUCCESS, this::markServiced);
        }
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Name", "Category", "Serial no", "Owner",
                "Status", "Purchased", "Last service", "Days since"};
    }

    @Override
    protected Object[] row(Equipment equipment) {
        long days = equipment.getDaysSinceService();
        return new Object[]{
                equipment.getId(),
                equipment.getName(),
                equipment.getCategory(),
                equipment.getSerialNo(),
                equipment.getOrganizationName(),
                equipment.getStatus().getLabel(),
                DateUtil.format(equipment.getPurchaseDate()),
                DateUtil.format(equipment.getLastServiceDate()),
                days < 0 ? "never" : days + (equipment.isServiceOverdue() ? " (overdue)" : "")
        };
    }

    @Override
    protected String createLabel() {
        return "Register equipment";
    }

    @Override
    protected List<Equipment> loadItems() {
        return equipmentService.search(searchText());
    }

    @Override
    protected void showEditor(Equipment existing) {
        Equipment equipment = existing == null ? new Equipment() : existing;
        List<Organization> organizations = userService.findAllOrganizations();
        if (organizations.isEmpty()) {
            Dialogs.warn(this, "No organizations are configured yet.");
            return;
        }
        Organization selected = organizations.get(0);
        for (Organization organization : organizations) {
            if (organization.getId() == equipment.getOrganizationId()) {
                selected = organization;
                break;
            }
        }

        FormBuilder form = new FormBuilder();
        JTextField name = form.addText("Name", equipment.getName());
        JTextField category = form.addText("Category", equipment.getCategory());
        JTextField serial = form.addText("Serial number", equipment.getSerialNo());
        JComboBox<Organization> owner = form.addCombo("Owned by", organizations, selected);
        JComboBox<EquipmentStatus> status = form.addCombo("Status", EquipmentStatus.values(),
                equipment.getStatus());
        JTextField purchased = form.addText("Purchase date",
                DateUtil.format(equipment.getPurchaseDate()));
        JTextField serviced = form.addText("Last service date",
                DateUtil.format(equipment.getLastServiceDate()));
        form.addNote("Dates use the format yyyy-MM-dd.");

        if (!form.show(this, existing == null ? "Register equipment" : "Edit equipment")) {
            return;
        }
        Organization chosen = (Organization) owner.getSelectedItem();
        equipment.setName(name.getText());
        equipment.setCategory(category.getText());
        equipment.setSerialNo(serial.getText());
        equipment.setOrganizationId(chosen == null ? 0 : chosen.getId());
        equipment.setStatus((EquipmentStatus) status.getSelectedItem());
        equipment.setPurchaseDate(DateUtil.parseDate(purchased.getText()));
        equipment.setLastServiceDate(DateUtil.parseDate(serviced.getText()));
        equipmentService.save(equipment);
        refresh();
        setStatus("Saved " + equipment.getDisplayName());
    }

    @Override
    protected boolean deleteItem(Equipment equipment) {
        return equipmentService.delete(equipment);
    }

    private void markServiced(Equipment equipment) {
        equipmentService.markServiced(equipment.getId());
        refresh();
        setStatus(equipment.getDisplayName() + " returned to service.");
    }
}
