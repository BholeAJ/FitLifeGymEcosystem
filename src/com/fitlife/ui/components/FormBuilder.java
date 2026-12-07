package com.fitlife.ui.components;

import com.fitlife.ui.UITheme;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Vector;

/**
 * Builds a label/field form and shows it inside a modal dialog.
 *
 * <p>Every editor in the application is assembled with this class, which
 * keeps the dialogs short and the spacing identical everywhere.</p>
 *
 * @author INFO5100 Final Project
 */
public class FormBuilder {

    private final JPanel panel = new JPanel(new GridBagLayout());
    private int row;

    public FormBuilder() {
        panel.setBackground(UITheme.CARD);
        panel.setBorder(UITheme.padding(8, 8, 4, 8));
    }

    /**
     * Adds a labelled component.
     *
     * @param label     the caption
     * @param component the editor
     * @param <C>       the component type
     * @return the component, so the caller can read it back later
     */
    public <C extends JComponent> C addRow(String label, C component) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(6, 4, 6, 10);

        JLabel caption = new JLabel(label);
        caption.setFont(UITheme.FONT_SUBHEADING);
        caption.setForeground(UITheme.TEXT);
        panel.add(caption, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(6, 0, 6, 4);
        panel.add(component, fieldConstraints);

        row++;
        return component;
    }

    /**
     * Adds a full-width note or section heading.
     *
     * @param text the text to show
     */
    public void addNote(String text) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row++;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 2, 4);
        JLabel note = new JLabel(text);
        note.setFont(UITheme.FONT_SMALL);
        note.setForeground(UITheme.MUTED);
        panel.add(note, constraints);
    }

    public JTextField addText(String label, String value) {
        JTextField field = new JTextField(value == null ? "" : value, 24);
        return addRow(label, field);
    }

    public JPasswordField addPassword(String label) {
        return addRow(label, new JPasswordField(24));
    }

    public JTextArea addTextArea(String label, String value, int rows) {
        JTextArea area = new JTextArea(value == null ? "" : value, rows, 24);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UITheme.FONT_BODY);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new java.awt.Dimension(300, rows * 18 + 10));
        addRow(label, scroll);
        return area;
    }

    public <E> JComboBox<E> addCombo(String label, E[] values, E selected) {
        JComboBox<E> combo = new JComboBox<>(new DefaultComboBoxModel<>(values));
        if (selected != null) {
            combo.setSelectedItem(selected);
        }
        return addRow(label, combo);
    }

    public <E> JComboBox<E> addCombo(String label, List<E> values, E selected) {
        JComboBox<E> combo = new JComboBox<>(new DefaultComboBoxModel<>(new Vector<>(values)));
        if (selected != null) {
            combo.setSelectedItem(selected);
        } else if (!values.isEmpty()) {
            combo.setSelectedIndex(0);
        }
        return addRow(label, combo);
    }

    public JCheckBox addCheck(String label, boolean selected) {
        JCheckBox box = new JCheckBox("", selected);
        box.setOpaque(false);
        return addRow(label, box);
    }

    public JSpinner addNumber(String label, int value, int min, int max, int step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        return addRow(label, spinner);
    }

    /**
     * @return the assembled panel, for callers that embed it themselves
     */
    public JPanel getPanel() {
        return panel;
    }

    /**
     * Shows the form in a modal OK/Cancel dialog.
     *
     * @param parent the owning component
     * @param title  the dialog title
     * @return {@code true} when the user pressed Save
     */
    public boolean show(Component parent, String title) {
        int choice = JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION;
    }
}
