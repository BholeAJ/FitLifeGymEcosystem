package com.fitlife.ui.panels;

import com.fitlife.model.AuditLog;
import com.fitlife.service.AuditService;
import com.fitlife.util.DateUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The append-only record of every create, update and delete performed through
 * the application - the quickest way to show during the demo that the UI
 * really is writing to MySQL.
 *
 * @author INFO5100 Final Project
 */
public class AuditTrailPanel extends AbstractCrudPanel<AuditLog> {

    private static final long serialVersionUID = 1L;

    private final AuditService auditService = new AuditService();

    public AuditTrailPanel() {
        super("Audit Trail",
                "Every database operation performed through the application, newest first.",
                Options.readOnly());
    }

    @Override
    protected String[] columns() {
        return new String[]{"ID", "When", "User", "Action", "Entity", "Record", "Details"};
    }

    @Override
    protected Object[] row(AuditLog log) {
        return new Object[]{
                log.getId(),
                DateUtil.format(log.getLogTime()),
                log.getUsername(),
                log.getAction().getLabel(),
                log.getEntityName(),
                log.getEntityId(),
                log.getDetails()
        };
    }

    @Override
    protected List<AuditLog> loadItems() {
        List<AuditLog> entries = auditService.findAll();
        String text = searchText().toLowerCase();
        if (text.isEmpty()) {
            return entries;
        }
        return entries.stream()
                .filter(log -> (log.getUsername() + " " + log.getEntityName() + " "
                        + log.getDetails()).toLowerCase().contains(text))
                .collect(Collectors.toList());
    }
}
