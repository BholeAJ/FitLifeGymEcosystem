package com.fitlife.ui.components;

import com.fitlife.ui.UITheme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

/**
 * A small headline figure with a caption, used along the top of the
 * analytics dashboard.
 *
 * @author INFO5100 Final Project
 */
public class StatCard extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel valueLabel;

    /**
     * @param caption   what the number means
     * @param value     the number itself
     * @param accent    the colour of the left-hand rule
     */
    public StatCard(String caption, String value, Color accent) {
        super(new BorderLayout());
        setBackground(UITheme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 1, 1, UITheme.BORDER),
                        UITheme.padding(12, 14, 12, 14))));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        valueLabel = new JLabel(value);
        valueLabel.setFont(UITheme.FONT_TITLE);
        valueLabel.setForeground(UITheme.TEXT);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(UITheme.FONT_SMALL);
        captionLabel.setForeground(UITheme.MUTED);
        captionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        stack.add(valueLabel);
        stack.add(javax.swing.Box.createVerticalStrut(4));
        stack.add(captionLabel);

        add(stack, BorderLayout.CENTER);
        setPreferredSize(new Dimension(180, 78));
    }

    /**
     * @param value the new figure to display
     */
    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
