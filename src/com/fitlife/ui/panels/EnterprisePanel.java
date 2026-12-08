package com.fitlife.ui.panels;

import com.fitlife.model.Enterprise;
import com.fitlife.model.enums.EnterpriseType;
import com.fitlife.service.UserService;
import com.fitlife.util.DateUtil;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.util.List;
import java.util.stream.Collectors;

/**
 * System-administrator screen listing the businesses that take part in the
 * ecosystem.
 *
 * @author INFO5100 Final Project
 */
public class EnterprisePanel extends AbstractCrudPanel<Enterprise> {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    public EnterprisePanel() {
        super("Enterprises",
                "The independent businesses whose staff exchange work requests with each other.");
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "Name", "Type", "Address", "Contact e-mail", "Phone", "Created"};
    }

    @Override
    protected Object[] row(Enterprise enterprise) {
        return new Object[]{
                enterprise.getId(),
                enterprise.getName(),
                enterprise.getEnterpriseType().getLabel(),
                enterprise.getAddress(),
                enterprise.getContactEmail(),
                enterprise.getContactPhone(),
                DateUtil.format(enterprise.getCreatedDate())
        };
    }

    @Override
    protected String createLabel() {
        return "New enterprise";
    }

    @Override
    protected List<Enterprise> loadItems() {
        List<Enterprise> all = userService.findAllEnterprises();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(enterprise -> enterprise.getName().toLowerCase().contains(text))
                .collect(Collectors.toList());
    }

    @Override
    protected void showEditor(Enterprise existing) {
        Enterprise enterprise = existing == null ? new Enterprise() : existing;

        com.fitlife.ui.components.FormBuilder form = new com.fitlife.ui.components.FormBuilder();
        JTextField name = form.addText("Name", enterprise.getName());
        JComboBox<EnterpriseType> type = form.addCombo("Type", EnterpriseType.values(),
                enterprise.getEnterpriseType());
        JTextField address = form.addText("Address", enterprise.getAddress());
        JTextField email = form.addText("Contact e-mail", enterprise.getContactEmail());
        JTextField phone = form.addText("Contact phone", enterprise.getContactPhone());

        if (!form.show(this, existing == null ? "New enterprise" : "Edit enterprise")) {
            return;
        }
        enterprise.setName(name.getText());
        enterprise.setEnterpriseType((EnterpriseType) type.getSelectedItem());
        enterprise.setAddress(address.getText());
        enterprise.setContactEmail(email.getText());
        enterprise.setContactPhone(phone.getText());
        userService.saveEnterprise(enterprise);
        refresh();
        setStatus("Saved " + enterprise.getName());
    }

    @Override
    protected boolean deleteItem(Enterprise enterprise) {
        return userService.deleteEnterprise(enterprise);
    }
}
