package com.fitlife.ui.components;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A read-only {@link javax.swing.table.TableModel} backed by a list of
 * entities.
 *
 * <p>The caller supplies the column headings and a function that turns one
 * entity into a row, which is what lets a single abstract CRUD panel drive
 * every entity screen in the application.</p>
 *
 * @param <T> the entity type
 * @author INFO5100 Final Project
 */
public class EntityTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private final transient Function<T, Object[]> rowMapper;
    private transient List<T> items = new ArrayList<>();

    /**
     * @param columns   the column headings
     * @param rowMapper converts an entity into one row of cell values
     */
    public EntityTableModel(String[] columns, Function<T, Object[]> rowMapper) {
        this.columns = columns.clone();
        this.rowMapper = rowMapper;
    }

    /**
     * Replaces the contents and refreshes the view.
     *
     * @param items the new rows
     */
    public void setItems(List<T> items) {
        this.items = (items == null) ? new ArrayList<>() : new ArrayList<>(items);
        fireTableDataChanged();
    }

    /**
     * @param rowIndex the model row index
     * @return the entity behind that row, or {@code null}
     */
    public T getItemAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= items.size()) {
            return null;
        }
        return items.get(rowIndex);
    }

    /**
     * @return an unmodifiable view of the current rows
     */
    public List<T> getItems() {
        return java.util.Collections.unmodifiableList(items);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        T item = getItemAt(rowIndex);
        if (item == null) {
            return null;
        }
        Object[] row = rowMapper.apply(item);
        return (columnIndex < row.length) ? row[columnIndex] : null;
    }
}
