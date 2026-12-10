package com.fitlife.ui.components;

import com.fitlife.dao.DataAccessException;
import com.fitlife.model.BaseEntity;
import com.fitlife.model.UserAccount;
import com.fitlife.service.AuthService;
import com.fitlife.util.AppLogger;
import com.fitlife.util.Validator;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.Component;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The shared behaviour behind every table screen: the table model, loading,
 * selection handling, column sizing and error reporting.
 *
 * <p>The screens are built with the NetBeans GUI builder, and the designer
 * cannot render a form whose superclass is abstract. So instead of each screen
 * <em>extending</em> a common base class, each one <em>owns</em> one of these
 * - composition in place of inheritance - and the designer stays happy.</p>
 *
 * @param <T> the entity shown in the table
 * @author INFO5100 Final Project
 */
public class CrudSupport<T extends BaseEntity> {

    private final JPanel owner;
    private final JTable table;
    private final JLabel statusLabel;
    private final EntityTableModel<T> tableModel;
    private final Supplier<List<T>> loader;
    private JTextField searchField;

    /**
     * @param owner       the screen, used as the parent for dialogs
     * @param table       the table created by the GUI builder
     * @param statusLabel the label under the table
     * @param columns     the column headings
     * @param rowMapper   turns one entity into a row of cell values
     * @param loader      supplies the rows to display
     */
    public CrudSupport(JPanel owner, JTable table, JLabel statusLabel, String[] columns,
                       Function<T, Object[]> rowMapper, Supplier<List<T>> loader) {
        this.owner = owner;
        this.table = table;
        this.statusLabel = statusLabel;
        this.loader = loader;
        this.tableModel = new EntityTableModel<>(columns, rowMapper);

        table.setModel(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setAutoCreateRowSorter(true);
    }

    /**
     * Reloads the table whenever the search box changes.
     *
     * @param field the search field created by the GUI builder
     */
    public void attachSearch(JTextField field) {
        this.searchField = field;
        field.getDocument().addDocumentListener(new DocumentListener() {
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

    /**
     * @return the trimmed contents of the search box, or an empty string
     */
    public String searchText() {
        return (searchField == null || searchField.getText() == null)
                ? "" : searchField.getText().trim();
    }

    /** Re-reads the rows from the database and resizes the columns. */
    public void refresh() {
        guard(() -> {
            List<T> items = loader.get();
            tableModel.setItems(items);
            sizeColumns();
            setStatus(items.size() + (items.size() == 1 ? " record" : " records"));
        });
    }

    /**
     * @return the entity on the selected row, or {@code null}
     */
    public T selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getItemAt(table.convertRowIndexToModel(viewRow));
    }

    /**
     * Runs an action with the selected entity, warning when nothing is
     * selected and turning any error into a dialog.
     *
     * @param action what to do with the selection
     */
    public void withSelection(Consumer<T> action) {
        T item = selected();
        if (item == null) {
            Dialogs.warn(owner, "Please select a row first.");
            return;
        }
        guard(() -> action.accept(item));
    }

    /**
     * Asks for confirmation and then deletes the selected row.
     *
     * @param deleter performs the delete and reports whether a row went
     */
    public void confirmDelete(Predicate<T> deleter) {
        withSelection(item -> {
            if (!Dialogs.confirm(owner,
                    "Delete " + item.getDisplayName() + "?\nThis cannot be undone.")) {
                return;
            }
            if (deleter.test(item)) {
                refresh();
                setStatus("Deleted " + item.getDisplayName());
            } else {
                Dialogs.warn(owner, "Nothing was deleted.");
            }
        });
    }

    /**
     * Runs an action, turning validation and database errors into dialogs so
     * nothing escapes onto the event dispatch thread.
     *
     * @param action what to run
     */
    public void guard(Runnable action) {
        try {
            action.run();
        } catch (Validator.ValidationException ex) {
            Dialogs.warn(owner, ex.getMessage());
        } catch (DataAccessException ex) {
            AppLogger.error("Database error", ex);
            Dialogs.error(owner, "The database rejected that operation.\n\n" + ex.getMessage());
        } catch (RuntimeException ex) {
            AppLogger.error("Unexpected error", ex);
            Dialogs.error(owner, "Unexpected error: " + ex);
        }
    }

    /**
     * @param message the text shown under the table
     */
    public void setStatus(String message) {
        statusLabel.setText(message == null ? " " : message);
    }

    /**
     * @return the signed-in user
     */
    public UserAccount currentUser() {
        return AuthService.getInstance().getCurrentUser();
    }

    /**
     * @return the table model, for screens that need direct access
     */
    public EntityTableModel<T> getTableModel() {
        return tableModel;
    }

    /**
     * Widens every column to fit its header and widest value, capping very
     * long text columns so the table scrolls instead of squashing.
     */
    private void sizeColumns() {
        TableColumnModel columnModel = table.getColumnModel();
        for (int column = 0; column < columnModel.getColumnCount(); column++) {
            TableColumn tableColumn = columnModel.getColumn(column);
            int width = headerWidth(tableColumn, column);
            int rows = Math.min(table.getRowCount(), 60);
            for (int row = 0; row < rows; row++) {
                Component cell = table.prepareRenderer(
                        table.getCellRenderer(row, column), row, column);
                width = Math.max(width, cell.getPreferredSize().width + 14);
            }
            tableColumn.setPreferredWidth(Math.min(Math.max(width, 55), 320));
        }
    }

    private int headerWidth(TableColumn tableColumn, int column) {
        TableCellRenderer renderer = tableColumn.getHeaderRenderer();
        if (renderer == null) {
            renderer = table.getTableHeader().getDefaultRenderer();
        }
        Component header = renderer.getTableCellRendererComponent(
                table, tableColumn.getHeaderValue(), false, false, -1, column);
        return header.getPreferredSize().width + 18;
    }
}
