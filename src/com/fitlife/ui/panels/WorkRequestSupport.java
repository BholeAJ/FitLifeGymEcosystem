package com.fitlife.ui.panels;

import com.fitlife.model.WorkRequest;
import com.fitlife.ui.UITheme;
import com.fitlife.util.DateUtil;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.Dimension;

/**
 * Shared read-only presentation of a work request, used by both the queue
 * screen and the "my requests" screen.
 *
 * @author INFO5100 Final Project
 */
final class WorkRequestSupport {

    private WorkRequestSupport() {
    }

    /**
     * @param request the request to describe
     * @return a multi-line summary suitable for a details dialog
     */
    static String describe(WorkRequest request) {
        StringBuilder text = new StringBuilder();
        text.append("Request #").append(request.getId())
                .append("   (").append(request.getRequestType().getLabel()).append(")\n");
        text.append("Subject      : ").append(request.getSubject()).append('\n');
        text.append("Status       : ").append(request.getStatus().getLabel())
                .append("     Priority: ").append(request.getPriority().getLabel()).append('\n');
        text.append("Raised by    : ").append(request.getSenderName())
                .append("  (").append(request.getSenderOrgName()).append(")\n");
        text.append("Assigned to  : ")
                .append(request.getReceiverName() == null
                        ? "unassigned - still in the " + request.getReceiverOrgName() + " queue"
                        : request.getReceiverName())
                .append('\n');
        text.append("Routing      : ").append(request.getRoutingDescription()).append('\n');
        text.append("Scope        : ")
                .append(request.isCrossEnterprise()
                        ? "CROSS-ENTERPRISE exchange" : "within a single enterprise")
                .append('\n');
        text.append("Workflow     : ").append(request.getWorkflowDescription()).append('\n');
        text.append("Created      : ").append(DateUtil.format(request.getCreatedDate())).append('\n');
        if (request.getUpdatedDate() != null) {
            text.append("Last updated : ").append(DateUtil.format(request.getUpdatedDate())).append('\n');
        }
        if (request.getResolvedDate() != null) {
            text.append("Resolved     : ").append(DateUtil.format(request.getResolvedDate())).append('\n');
        }
        if (request.getRelatedEntityId() != null) {
            text.append("Related id   : ").append(request.getRelatedEntityId()).append('\n');
        }
        text.append('\n').append("Message:\n")
                .append(request.getMessage() == null ? "(none)" : request.getMessage()).append('\n');
        if (request.getResolution() != null && !request.getResolution().isBlank()) {
            text.append('\n').append("Resolution:\n").append(request.getResolution()).append('\n');
        }
        return text.toString();
    }

    /**
     * Shows the summary in a modal dialog.
     *
     * @param parent  the owning component
     * @param request the request to display
     */
    static void showDetails(Component parent, WorkRequest request) {
        JTextArea area = new JTextArea(describe(request));
        area.setEditable(false);
        area.setFont(UITheme.FONT_MONO);
        area.setBackground(UITheme.CARD);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(620, 380));
        JOptionPane.showMessageDialog(parent, scroll,
                "Work request #" + request.getId(), JOptionPane.PLAIN_MESSAGE);
    }
}
