package com.fitlife.ui.panels;

import com.fitlife.model.Enterprise;
import com.fitlife.model.Organization;
import com.fitlife.model.enums.OrganizationType;
import com.fitlife.service.UserService;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.FormBuilder;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.util.List;
import java.util.stream.Collectors;

/**
 * System-administrator screen listing the departments inside each enterprise.
 * Every work request is addressed to one of these organizations.
 *
 * @author INFO5100 Final Project
 */
public class OrganizationPanel extends AbstractCrudPanel<Organization> {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    public OrganizationPanel() {
        super("Organizations",
                "Departments inside each enterprise. Each one owns a work-request queue.");
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Enterprise", "Organization", "Type", "Description"};
    }

    @Override
    protected Object[] row(Organization organization) {
        return new Object[]{
                organization.getId(),
                organization.getEnterpriseName(),
                organization.getName(),
                organization.getOrganizationType().getLabel(),
                organization.getDescription()
        };
    }

    @Override
    protected String createLabel() {
        return "New organization";
    }

    @Override
    protected List<Organization> loadItems() {
        List<Organization> all = userService.findAllOrganizations();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(org -> org.getQualifiedName().toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(Organization existing) {
        Organization organization = existing == null ? new Organization() : existing;
        List<Enterprise> enterprises = userService.findAllEnterprises();
        if (enterprises.isEmpty()) {
            Dialogs.warn(this, "Create an enterprise first.");
            return;
        }
        Enterprise selected = enterprises.get(0);
        for (Enterprise enterprise : enterprises) {
            if (enterprise.getId() == organization.getEnterpriseId()) {
                selected = enterprise;
                break;
            }
        }

        FormBuilder form = new FormBuilder();
        JComboBox<Enterprise> enterprise = form.addCombo("Enterprise", enterprises, selected);
        JTextField name = form.addText("Name", organization.getName());
        JComboBox<OrganizationType> type = form.addCombo("Type", OrganizationType.values(),
                organization.getOrganizationType());
        JTextField description = form.addText("Description", organization.getDescription());

        if (!form.show(this, existing == null ? "New organization" : "Edit organization")) {
            return;
        }
        Enterprise chosen = (Enterprise) enterprise.getSelectedItem();
        organization.setEnterpriseId(chosen == null ? 0 : chosen.getId());
        organization.setName(name.getText());
        organization.setOrganizationType((OrganizationType) type.getSelectedItem());
        organization.setDescription(description.getText());
        userService.saveOrganization(organization);
        refresh();
        setStatus("Saved " + organization.getName());
    }

    @Override
    protected boolean deleteItem(Organization organization) {
        return userService.deleteOrganization(organization);
    }
}
