package com.fitlife.ui.components;

import com.fitlife.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A dependency-free chart component: it paints a vertical bar chart, a
 * horizontal bar chart or a donut chart from a {@code label -> value} map
 * using plain Java2D.
 *
 * <p>Writing the renderer by hand keeps the project free of third-party
 * charting libraries, so the only external jar is the JDBC driver.</p>
 *
 * @author INFO5100 Final Project
 */
public class ChartPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** The shapes this component can draw. */
    public enum ChartType {
        /** Vertical bars, one per entry. */
        VERTICAL_BAR,
        /** Horizontal bars, better for long labels. */
        HORIZONTAL_BAR,
        /** A donut, with a legend down the right-hand side. */
        DONUT
    }

    private final ChartType chartType;
    private final String title;
    private Map<String, Integer> data = new LinkedHashMap<>();

    /**
     * @param title     the heading drawn above the plot
     * @param chartType which shape to draw
     */
    public ChartPanel(String title, ChartType chartType) {
        this.title = title;
        this.chartType = chartType;
        setBackground(UITheme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                UITheme.padding(12, 14, 12, 14)));
        setPreferredSize(new Dimension(320, 230));
        setMinimumSize(new Dimension(220, 170));
    }

    /**
     * Replaces the plotted values and repaints.
     *
     * @param data the new {@code label -> value} pairs, in display order
     */
    public void setData(Map<String, Integer> data) {
        this.data = (data == null) ? new LinkedHashMap<>() : new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            java.awt.Insets insets = getInsets();
            int x = insets.left;
            int y = insets.top;
            int width = getWidth() - insets.left - insets.right;
            int height = getHeight() - insets.top - insets.bottom;

            g.setFont(UITheme.FONT_SUBHEADING);
            g.setColor(UITheme.TEXT);
            g.drawString(title, x, y + 14);

            int plotTop = y + 28;
            int plotHeight = height - 28;
            if (plotHeight < 40 || width < 60) {
                return;
            }
            if (data.isEmpty()) {
                g.setFont(UITheme.FONT_BODY);
                g.setColor(UITheme.MUTED);
                g.drawString("No data yet", x + 8, plotTop + 24);
                return;
            }
            switch (chartType) {
                case DONUT:
                    paintDonut(g, x, plotTop, width, plotHeight);
                    break;
                case HORIZONTAL_BAR:
                    paintHorizontalBars(g, x, plotTop, width, plotHeight);
                    break;
                case VERTICAL_BAR:
                default:
                    paintVerticalBars(g, x, plotTop, width, plotHeight);
                    break;
            }
        } finally {
            g.dispose();
        }
    }

    /* ------------------------------ painters ----------------------------- */

    private void paintVerticalBars(Graphics2D g, int x, int y, int width, int height) {
        int count = data.size();
        int max = Math.max(1, maxValue());
        int axisHeight = height - 26;
        int gap = 12;
        int barWidth = Math.max(10, (width - gap * (count + 1)) / count);

        g.setColor(UITheme.BORDER);
        g.drawLine(x, y + axisHeight, x + width, y + axisHeight);

        int index = 0;
        g.setFont(UITheme.FONT_SMALL);
        FontMetrics metrics = g.getFontMetrics();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int value = entry.getValue() == null ? 0 : entry.getValue();
            int barHeight = (int) Math.round((value / (double) max) * (axisHeight - 18));
            int barX = x + gap + index * (barWidth + gap);
            int barY = y + axisHeight - barHeight;

            g.setColor(colorAt(index));
            g.fillRect(barX, barY, barWidth, Math.max(barHeight, 1));

            g.setColor(UITheme.TEXT);
            String valueText = String.valueOf(value);
            g.drawString(valueText, barX + (barWidth - metrics.stringWidth(valueText)) / 2, barY - 4);

            g.setColor(UITheme.MUTED);
            String label = truncate(metrics, entry.getKey(), barWidth + gap - 2);
            g.drawString(label, barX + (barWidth - metrics.stringWidth(label)) / 2,
                    y + axisHeight + 14);
            index++;
        }
    }

    private void paintHorizontalBars(Graphics2D g, int x, int y, int width, int height) {
        int count = data.size();
        int max = Math.max(1, maxValue());
        int gap = 8;
        int barHeight = Math.max(12, (height - gap * (count + 1)) / count);

        g.setFont(UITheme.FONT_SMALL);
        FontMetrics metrics = g.getFontMetrics();
        int labelWidth = 0;
        for (String key : data.keySet()) {
            labelWidth = Math.max(labelWidth, metrics.stringWidth(key));
        }
        labelWidth = Math.min(labelWidth + 10, width / 2);
        int trackX = x + labelWidth;
        int trackWidth = width - labelWidth - 34;

        int index = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int value = entry.getValue() == null ? 0 : entry.getValue();
            int barY = y + gap + index * (barHeight + gap);
            int barWidth = (int) Math.round((value / (double) max) * trackWidth);

            g.setColor(UITheme.MUTED);
            g.drawString(truncate(metrics, entry.getKey(), labelWidth - 6), x,
                    barY + barHeight - 3);

            g.setColor(new Color(0xEE, 0xF1, 0xF4));
            g.fillRect(trackX, barY, trackWidth, barHeight);
            g.setColor(colorAt(index));
            g.fillRect(trackX, barY, Math.max(barWidth, 2), barHeight);

            g.setColor(UITheme.TEXT);
            g.drawString(String.valueOf(value), trackX + trackWidth + 6, barY + barHeight - 3);
            index++;
        }
    }

    private void paintDonut(Graphics2D g, int x, int y, int width, int height) {
        int total = totalValue();
        if (total <= 0) {
            g.setColor(UITheme.MUTED);
            g.drawString("No data yet", x + 8, y + 24);
            return;
        }
        int diameter = Math.min(height - 10, (width * 2) / 3);
        diameter = Math.max(diameter, 40);
        int centreX = x + diameter / 2 + 6;
        int centreY = y + height / 2;

        double start = 90d;
        int index = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int value = entry.getValue() == null ? 0 : entry.getValue();
            double extent = -360d * value / total;
            g.setColor(colorAt(index));
            g.fill(new Arc2D.Double(centreX - diameter / 2.0, centreY - diameter / 2.0,
                    diameter, diameter, start, extent, Arc2D.PIE));
            start += extent;
            index++;
        }
        // punch the hole
        int inner = (int) (diameter * 0.55);
        g.setColor(getBackground());
        g.fillOval(centreX - inner / 2, centreY - inner / 2, inner, inner);

        g.setFont(UITheme.FONT_HEADING);
        g.setColor(UITheme.TEXT);
        String totalText = String.valueOf(total);
        FontMetrics headingMetrics = g.getFontMetrics();
        g.drawString(totalText, centreX - headingMetrics.stringWidth(totalText) / 2, centreY + 5);

        // legend
        g.setFont(UITheme.FONT_SMALL);
        FontMetrics metrics = g.getFontMetrics();
        int legendX = centreX + diameter / 2 + 14;
        int legendY = y + 14;
        int available = x + width - legendX;
        index = 0;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            g.setColor(colorAt(index));
            g.fillRect(legendX, legendY - 8, 9, 9);
            g.setColor(UITheme.TEXT);
            String text = entry.getKey() + " (" + entry.getValue() + ")";
            g.drawString(truncate(metrics, text, available - 14), legendX + 14, legendY);
            legendY += 16;
            index++;
            if (legendY > y + height) {
                break;
            }
        }
        g.setStroke(new BasicStroke(1f));
    }

    /* ------------------------------ helpers ------------------------------ */

    private Color colorAt(int index) {
        return UITheme.CHART_COLORS[index % UITheme.CHART_COLORS.length];
    }

    private int maxValue() {
        int max = 0;
        for (Integer value : data.values()) {
            if (value != null && value > max) {
                max = value;
            }
        }
        return max;
    }

    private int totalValue() {
        int total = 0;
        for (Integer value : data.values()) {
            if (value != null) {
                total += value;
            }
        }
        return total;
    }

    private String truncate(FontMetrics metrics, String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (maxWidth <= 8 || metrics.stringWidth(text) <= maxWidth) {
            return text;
        }
        String result = text;
        while (result.length() > 1 && metrics.stringWidth(result + "...") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "...";
    }
}
