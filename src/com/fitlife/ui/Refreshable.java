package com.fitlife.ui;

/**
 * Implemented by every screen that reads from the database, so the main
 * window can reload a panel the moment the user navigates to it.
 *
 * @author INFO5100 Final Project
 */
public interface Refreshable {

    /** Re-reads the panel's data from the database and repaints it. */
    void refresh();
}
