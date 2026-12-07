package com.fitlife.ui.components;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Thin wrappers around {@link JOptionPane} so that messages look and read the
 * same everywhere, and so no screen has to remember the option-pane constants.
 *
 * @author INFO5100 Final Project
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "FitLife",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Something went wrong",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * @param parent  the owning component
     * @param message the question
     * @return {@code true} when the user chose Yes
     */
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    /**
     * @param parent  the owning component
     * @param message the prompt
     * @return the entered text, or {@code null} when cancelled
     */
    public static String prompt(Component parent, String message) {
        return JOptionPane.showInputDialog(parent, message, "FitLife",
                JOptionPane.QUESTION_MESSAGE);
    }
}
