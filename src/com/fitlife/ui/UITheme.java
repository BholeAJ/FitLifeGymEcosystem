package com.fitlife.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * One place for every colour, font and widget style in the application.
 *
 * <p>Keeping the look and feel here means the screens contain layout and
 * behaviour only, and a change of palette is a one-file change.</p>
 *
 * @author INFO5100 Final Project
 */
public final class UITheme {

    /* ------------------------------ palette ------------------------------ */

    public static final Color PRIMARY = new Color(0x18, 0x3D, 0x5D);
    public static final Color PRIMARY_LIGHT = new Color(0x27, 0x5B, 0x86);
    public static final Color ACCENT = new Color(0xE8, 0x6A, 0x17);
    public static final Color BACKGROUND = new Color(0xF4, 0xF6, 0xF8);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x1E, 0x24, 0x2B);
    public static final Color MUTED = new Color(0x6B, 0x75, 0x80);
    public static final Color BORDER = new Color(0xDD, 0xE2, 0xE8);
    public static final Color SUCCESS = new Color(0x1E, 0x7A, 0x3C);
    public static final Color DANGER = new Color(0xB3, 0x26, 0x1E);
    public static final Color WARNING = new Color(0xB4, 0x6A, 0x00);
    public static final Color INFO = new Color(0x1B, 0x5E, 0xA8);
    public static final Color TABLE_STRIPE = new Color(0xF7, 0xF9, 0xFB);

    /** Categorical colours used by the charts, in order. */
    public static final Color[] CHART_COLORS = {
            new Color(0x1B, 0x5E, 0xA8), new Color(0xE8, 0x6A, 0x17),
            new Color(0x1E, 0x7A, 0x3C), new Color(0x8E, 0x44, 0xAD),
            new Color(0x16, 0xA0, 0x85), new Color(0xB3, 0x26, 0x1E),
            new Color(0xB4, 0x6A, 0x00), new Color(0x34, 0x49, 0x5E)
    };

    /* ------------------------------- fonts ------------------------------- */

    private static final String FAMILY = pickFamily(
            "Segoe UI", "Inter", "Roboto", "Helvetica Neue", "DejaVu Sans", Font.SANS_SERIF);

    public static final Font FONT_TITLE = new Font(FAMILY, Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font(FAMILY, Font.BOLD, 16);
    public static final Font FONT_SUBHEADING = new Font(FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(FAMILY, Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private UITheme() {
    }

    private static String pickFamily(String... candidates) {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : candidates) {
            if (available.contains(candidate)) {
                return candidate;
            }
        }
        return Font.SANS_SERIF;
    }

    /**
     * Applies the cross-platform look and feel plus a few global defaults.
     * Called once from {@code Main} before any window is created.
     */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // The default look and feel is perfectly usable; nothing to do.
        }
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_SUBHEADING);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("TabbedPane.font", FONT_SUBHEADING);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY);
        UIManager.put("List.font", FONT_BODY);
    }

    /* ----------------------------- components ---------------------------- */

    /**
     * @param text  the caption
     * @param color the background colour
     * @return a flat, coloured push button
     */
    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFont(FONT_SUBHEADING);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return button;
    }

    /**
     * @param text the caption
     * @return a button styled as a secondary action
     */
    public static JButton secondaryButton(String text) {
        JButton button = button(text, Color.WHITE);
        button.setForeground(PRIMARY);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        return button;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(MUTED);
        return label;
    }

    /**
     * @return a white panel with a hairline border and inner padding
     */
    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /**
     * Applies the shared table styling: row height, striping, header colours.
     *
     * @param table the table to style
     * @return the same table, for chaining
     */
    public static JTable styleTable(JTable table) {
        table.setRowHeight(26);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(Color.WHITE);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0xEA, 0xEF, 0xF4));
        header.setForeground(PRIMARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 30));
        return table;
    }

    /**
     * @param table the table to wrap
     * @return a bordered scroll pane around the table
     */
    public static JScrollPane scroll(JComponent table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(javax.swing.BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    /* ------------------- styling components built by the designer --------- */

    /**
     * Applies the flat coloured button style to a button the GUI builder
     * created.
     *
     * @param button the button to restyle
     * @param color  the background colour
     */
    public static void styleButton(JButton button, Color color) {
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFont(FONT_SUBHEADING);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void stylePrimaryButton(JButton button) {
        styleButton(button, PRIMARY);
    }

    public static void styleAccentButton(JButton button) {
        styleButton(button, ACCENT);
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER);
    }

    public static void styleSuccessButton(JButton button) {
        styleButton(button, SUCCESS);
    }

    public static void styleInfoButton(JButton button) {
        styleButton(button, INFO);
    }

    public static void styleWarningButton(JButton button) {
        styleButton(button, WARNING);
    }

    /**
     * Restyles a button as a secondary action: white with a hairline border.
     *
     * @param button the button to restyle
     */
    public static void styleSecondaryButton(JButton button) {
        styleButton(button, Color.WHITE);
        button.setForeground(PRIMARY);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
    }

    /**
     * Applies the standard screen chrome to a panel built in the designer:
     * background, outer padding, heading fonts and table styling.
     *
     * @param root     the screen panel
     * @param title    its heading label
     * @param subtitle the explanatory label under the heading
     * @param status   the label under the table
     * @param table    the data table
     */
    public static void styleScreen(JPanel root, JLabel title, JLabel subtitle,
                                   JLabel status, JTable table) {
        root.setBackground(BACKGROUND);
        root.setBorder(padding(18, 20, 18, 20));
        if (title != null) {
            title.setFont(FONT_TITLE);
            title.setForeground(PRIMARY);
        }
        if (subtitle != null) {
            subtitle.setFont(FONT_SMALL);
            subtitle.setForeground(MUTED);
        }
        if (status != null) {
            status.setFont(FONT_SMALL);
            status.setForeground(MUTED);
        }
        if (table != null) {
            styleTable(table);
        }
    }

    /**
     * Makes the given containers transparent so the screen background shows
     * through.
     *
     * @param panels the containers to clear
     */
    public static void makeTransparent(JComponent... panels) {
        for (JComponent panel : panels) {
            if (panel != null) {
                panel.setOpaque(false);
            }
        }
    }

    /**
     * Returns a border that paints a vertical gradient across the whole
     * component, with two soft decorative circles.
     *
     * <p>Delivered as a {@link Border} rather than a custom panel subclass on
     * purpose: borders are applied in hand-written code, so the GUI builder
     * never has to load a custom class to render the form.</p>
     *
     * @param top    the colour at the top edge
     * @param bottom the colour at the bottom edge
     * @return a border that fills the component
     */
    public static Border gradientBackground(Color top, Color bottom) {
        return new javax.swing.border.AbstractBorder() {
            private static final long serialVersionUID = 1L;

            @Override
            public void paintBorder(java.awt.Component component, java.awt.Graphics graphics,
                                    int x, int y, int width, int height) {
                java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
                try {
                    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setPaint(new java.awt.GradientPaint(x, y, top, x, y + Math.max(height, 1), bottom));
                    g.fillRect(x, y, width, height);
                    g.setColor(new Color(255, 255, 255, 28));
                    g.fillOval(x - 60, y + height - 150, 260, 260);
                    g.fillOval(x + width - 90, y - 70, 190, 190);
                } finally {
                    g.dispose();
                }
            }

            @Override
            public java.awt.Insets getBorderInsets(java.awt.Component component) {
                return new java.awt.Insets(0, 0, 0, 0);
            }

            @Override
            public boolean isBorderOpaque() {
                return true;
            }
        };
    }

    /**
     * Applies the shared scroll-pane border and viewport colour.
     *
     * @param pane the scroll pane created by the designer
     */
    public static void styleScrollPane(JScrollPane pane) {
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(Color.WHITE);
    }

    /**
     * @param columns how many cards sit in a row
     * @return a panel laid out as a grid of cards
     */
    public static JPanel cardGrid(int columns) {
        JPanel panel = new JPanel(new GridLayout(0, columns, 12, 12));
        panel.setOpaque(false);
        return panel;
    }
}
