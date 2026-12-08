package com.fitlife.ui.panels;

import com.fitlife.dao.DataAccessException;
import com.fitlife.model.BaseEntity;
import com.fitlife.model.UserAccount;
import com.fitlife.service.AuthService;
import com.fitlife.ui.Refreshable;
import com.fitlife.ui.UITheme;
import com.fitlife.ui.components.Dialogs;
import com.fitlife.ui.components.EntityTableModel;
import com.fitlife.util.AppLogger;
import com.fitlife.util.Validator;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Template for every table-driven screen.
 *
 * <p>The base class owns the title, the toolbar, the search box, the table and
 * the error handling. A subclass supplies the column headings, the row
 * mapper, the query and the editor dialog - typically fewer than a hundred
 * lines per screen.</p>
 *
 * <p><strong>Note for subclasses:</strong> {@link #columns()} is called while
 * the base constructor runs, so it must return a constant array and must not
 * read subclass fields. Data is loaded by {@link #refresh()}, which the main
 * window calls after construction.</p>
 *
 * @param <T> the entity shown in the table
 * @author INFO5100 Final Project
 */
public abstract class AbstractCrudPanel<T extends BaseEntity> extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;

    /**
     * Which toolbar actions a screen offers.
     *
     * <p>The flags are passed to the base constructor rather than read from
     * overridable methods: the toolbar is built while the base constructor
     * runs, at which point a subclass's own fields have not been assigned
     * yet, so an overridden method would see {@code false}/{@code null}.</p>
     */
    public static final class Options {
        private boolean create = true;
        private boolean edit = true;
        private boolean delete = true;
        private boolean search = true;

        /** @return create, edit and delete all enabled */
        public static Options all() {
            return new Options();
        }

        /** @return a view with no create, edit or delete buttons */
        public static Options readOnly() {
            return new Options().withCreate(false).withEdit(false).withDelete(false);
        }

        public Options withCreate(boolean enabled) {
            this.create = enabled;
            return this;
        }

        public Options withEdit(boolean enabled) {
            this.edit = enabled;
            return this;
        }

        public Options withDelete(boolean enabled) {
            this.delete = enabled;
            return this;
        }

        public Options withSearch(boolean enabled) {
            this.search = enabled;
            return this;
        }
    }

    protected final EntityTableModel<T> tableModel;
    protected final JTable table;
    protected final JTextField searchField = new JTextField(16);
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JLabel statusLabel = UITheme.caption(" ");
    private final Options options;

    /**
     * @param title    the screen heading
     * @param subtitle one line of explanation under the heading
     */
    protected AbstractCrudPanel(String title, String subtitle) {
        this(title, subtitle, Options.all());
    }

    /**
     * @param title    the screen heading
     * @param subtitle one line of explanation under the heading
     * @param options  which toolbar actions to offer
     */
    protected AbstractCrudPanel(String title, String subtitle, Options options) {
        super(new BorderLayout(0, 12));
        this.options = options == null ? Options.all() : options;
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(18, 20, 18, 20));

        add(buildHeader(title, subtitle), BorderLayout.NORTH);

        tableModel = new EntityTableModel<>(columns(), this::row);
        table = UITheme.styleTable(new JTable(tableModel));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(UITheme.scroll(table), BorderLayout.CENTER);

        add(statusLabel, BorderLayout.SOUTH);
    }

    private JPanel buildHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(UITheme.title(title), BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isBlank()) {
            titles.add(UITheme.caption(subtitle), BorderLayout.SOUTH);
        }
        header.add(titles, BorderLayout.NORTH);

        toolbar.setOpaque(false);
        toolbar.setBorder(UITheme.padding(10, 0, 0, 0));
        buildToolbar();

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setOpaque(false);
        if (supportsSearch()) {
            searchBox.add(UITheme.caption("Search"));
            searchBox.add(searchField);
            searchField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    refresh();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    refresh();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    refresh();
                }
            });
        }

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(toolbar, BorderLayout.WEST);
        bar.add(searchBox, BorderLayout.EAST);
        header.add(bar, BorderLayout.SOUTH);
        return header;
    }

    private void buildToolbar() {
        if (supportsCreate()) {
            JButton add = UITheme.button(createLabel(), UITheme.PRIMARY);
            add.addActionListener(event -> guard(() -> showEditor(null)));
            toolbar.add(add);
        }
        if (supportsEdit()) {
            JButton edit = UITheme.secondaryButton("Edit");
            edit.addActionListener(event -> withSelection(item -> showEditor(item)));
            toolbar.add(edit);
        }
        if (supportsDelete()) {
            JButton delete = UITheme.button("Delete", UITheme.DANGER);
            delete.addActionListener(event -> withSelection(this::confirmDelete));
            toolbar.add(delete);
        }
        JButton refresh = UITheme.secondaryButton("Refresh");
        refresh.addActionListener(event -> refresh());
        toolbar.add(refresh);
        toolbar.add(Box.createHorizontalStrut(4));
    }

    /* ---------------------- subclass responsibilities -------------------- */

    /**
     * @return the column headings; must be a constant, see the class javadoc
     */
    protected abstract String[] columns();

    /**
     * @param item the entity
     * @return one row of cell values, in column order
     */
    protected abstract Object[] row(T item);

    /**
     * @return the rows to display, honouring {@link #searchText()}
     */
    protected abstract List<T> loadItems();

    /**
     * Opens the create/edit dialog.
     *
     * @param existing the record to edit, or {@code null} to create one
     */
    protected void showEditor(T existing) {
        Dialogs.info(this, "This screen is read-only.");
    }

    /**
     * @param item the record to remove
     * @return {@code true} when it was deleted
     */
    protected boolean deleteItem(T item) {
        return false;
    }

    private boolean supportsCreate() {
        return options.create;
    }

    private boolean supportsEdit() {
        return options.edit;
    }

    private boolean supportsDelete() {
        return options.delete;
    }

    private boolean supportsSearch() {
        return options.search;
    }

    /**
     * @return the caption of the create button
     */
    protected String createLabel() {
        return "New";
    }

    /* ------------------------------ helpers ------------------------------ */

    /**
     * Adds a screen-specific button to the toolbar.
     *
     * @param label  the caption
     * @param color  the background colour
     * @param action what to run; receives the selected row, which may be {@code null}
     * @return the button, so the caller can keep a reference
     */
    protected JButton addToolbarAction(String label, Color color, java.util.function.Consumer<T> action) {
        JButton button = UITheme.button(label, color);
        button.addActionListener(event -> guard(() -> action.accept(selected())));
        toolbar.add(button);
        toolbar.revalidate();
        return button;
    }

    /**
     * Adds a toolbar button that requires a selected row.
     *
     * @param label  the caption
     * @param color  the background colour
     * @param action what to run with the selected entity
     * @return the button
     */
    protected JButton addSelectionAction(String label, Color color, java.util.function.Consumer<T> action) {
        JButton button = UITheme.button(label, color);
        button.addActionListener(event -> withSelection(action));
        toolbar.add(button);
        toolbar.revalidate();
        return button;
    }

    /**
     * @return the entity on the selected row, or {@code null}
     */
    protected T selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getItemAt(table.convertRowIndexToModel(viewRow));
    }

    /**
     * Runs an action with the selected entity, warning the user when nothing
     * is selected and reporting any error in a dialog.
     *
     * @param action what to do with the selection
     */
    protected void withSelection(java.util.function.Consumer<T> action) {
        T item = selected();
        if (item == null) {
            Dialogs.warn(this, "Please select a row first.");
            return;
        }
        guard(() -> action.accept(item));
    }

    /**
     * Runs an action, turning validation and database errors into dialogs so
     * an exception can never reach the event dispatch thread uncaught.
     *
     * @param action what to run
     */
    protected void guard(Runnable action) {
        try {
            action.run();
        } catch (Validator.ValidationException ex) {
            Dialogs.warn(this, ex.getMessage());
        } catch (DataAccessException ex) {
            AppLogger.error("Database error", ex);
            Dialogs.error(this, "The database rejected that operation.\n\n" + ex.getMessage());
        } catch (RuntimeException ex) {
            AppLogger.error("Unexpected error", ex);
            Dialogs.error(this, "Unexpected error: " + ex);
        }
    }

    private void confirmDelete(T item) {
        if (!Dialogs.confirm(this, "Delete " + item.getDisplayName() + "?\nThis cannot be undone.")) {
            return;
        }
        if (deleteItem(item)) {
            refresh();
            setStatus("Deleted " + item.getDisplayName());
        } else {
            Dialogs.warn(this, "Nothing was deleted.");
        }
    }

    /**
     * @return the trimmed contents of the search box
     */
    protected String searchText() {
        return searchField.getText() == null ? "" : searchField.getText().trim();
    }

    /**
     * @return the signed-in user
     */
    protected UserAccount currentUser() {
        return AuthService.getInstance().getCurrentUser();
    }

    /**
     * @param message the text shown under the table
     */
    protected void setStatus(String message) {
        statusLabel.setText(message == null ? " " : message);
    }

    @Override
    public void refresh() {
        guard(() -> {
            List<T> items = loadItems();
            tableModel.setItems(items);
            sizeColumns();
            setStatus(items.size() + (items.size() == 1 ? " record" : " records"));
        });
    }

    /**
     * Widens every column to fit its header and the widest value currently in
     * it, so nothing is silently truncated. Very wide text columns are capped
     * and the table scrolls horizontally instead.
     */
    private void sizeColumns() {
        javax.swing.table.TableColumnModel columnModel = table.getColumnModel();
        for (int column = 0; column < columnModel.getColumnCount(); column++) {
            javax.swing.table.TableColumn tableColumn = columnModel.getColumn(column);
            int width = headerWidth(tableColumn, column);
            int rowsToMeasure = Math.min(table.getRowCount(), 60);
            for (int row = 0; row < rowsToMeasure; row++) {
                java.awt.Component cell = table.prepareRenderer(
                        table.getCellRenderer(row, column), row, column);
                width = Math.max(width, cell.getPreferredSize().width + 14);
            }
            tableColumn.setPreferredWidth(Math.min(Math.max(width, 55), 320));
        }
    }

    private int headerWidth(javax.swing.table.TableColumn tableColumn, int column) {
        javax.swing.table.TableCellRenderer renderer = tableColumn.getHeaderRenderer();
        if (renderer == null) {
            renderer = table.getTableHeader().getDefaultRenderer();
        }
        java.awt.Component header = renderer.getTableCellRendererComponent(
                table, tableColumn.getHeaderValue(), false, false, -1, column);
        return header.getPreferredSize().width + 18;
    }
}
