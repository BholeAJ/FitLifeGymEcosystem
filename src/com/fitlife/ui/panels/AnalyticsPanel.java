package com.fitlife.ui.panels;

import com.fitlife.service.ReportService;
import com.fitlife.ui.Refreshable;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.ChartPanel;
import com.fitlife.ui.components.StatCard;
import com.fitlife.util.AppLogger;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Map;

/**
 * The analytics dashboard: six headline figures and six charts, all computed
 * by the database.
 *
 * <p>This screen is the "data visualization" work request of the brief: it
 * turns the operational tables into a picture of how the two enterprises are
 * working together.</p>
 *
 * @author INFO5100 Final Project
 */
public class AnalyticsPanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    private final ReportService reportService = new ReportService();

    private final JPanel cards = UITheme.cardGrid(6);
    private final ChartPanel requestsByStatus =
            new ChartPanel("Work requests by status", ChartPanel.ChartType.DONUT);
    private final ChartPanel requestsByType =
            new ChartPanel("Work requests by type", ChartPanel.ChartType.HORIZONTAL_BAR);
    private final ChartPanel membershipsByPlan =
            new ChartPanel("Memberships sold per plan", ChartPanel.ChartType.VERTICAL_BAR);
    private final ChartPanel usersByRole =
            new ChartPanel("Accounts by role", ChartPanel.ChartType.HORIZONTAL_BAR);
    private final ChartPanel equipmentByStatus =
            new ChartPanel("Equipment condition", ChartPanel.ChartType.DONUT);
    private final ChartPanel sessionsByMonth =
            new ChartPanel("Training sessions per month", ChartPanel.ChartType.VERTICAL_BAR);

    public AnalyticsPanel() {
        super(new BorderLayout(0, 14));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(UITheme.title("Ecosystem Dashboard"), BorderLayout.NORTH);
        titles.add(UITheme.caption(
                        "Live figures across FitLife Gym Network and MedCheck Sports Clinic."),
                BorderLayout.SOUTH);
        header.add(titles, BorderLayout.NORTH);
        cards.setBorder(UITheme.padding(10, 0, 0, 0));
        header.add(cards, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);
        grid.add(requestsByStatus);
        grid.add(requestsByType);
        grid.add(membershipsByPlan);
        grid.add(usersByRole);
        grid.add(equipmentByStatus);
        grid.add(sessionsByMonth);

        add(grid, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            cards.removeAll();
            int index = 0;
            for (Map.Entry<String, String> figure : reportService.keyFigures().entrySet()) {
                Color accent = UITheme.CHART_COLORS[index % UITheme.CHART_COLORS.length];
                cards.add(new StatCard(figure.getKey(), figure.getValue(), accent));
                index++;
            }
            cards.revalidate();
            cards.repaint();

            requestsByStatus.setData(reportService.workRequestsByStatus());
            requestsByType.setData(reportService.workRequestsByType());
            membershipsByPlan.setData(reportService.membershipsByPlan());
            usersByRole.setData(reportService.usersByRole());
            equipmentByStatus.setData(reportService.equipmentByStatus());
            sessionsByMonth.setData(reportService.sessionsByMonth());
        } catch (RuntimeException ex) {
            AppLogger.error("Could not refresh the dashboard", ex);
            com.fitlife.ui.components.Dialogs.error(this,
                    "The dashboard could not be refreshed.\n\n" + ex.getMessage());
        }
    }
}
