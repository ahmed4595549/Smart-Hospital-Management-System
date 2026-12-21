package com.hospital.gui.table;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Shared base: a table model that shows a list of rows. Each child only defines columns and cell values. */
public abstract class ListTableModel<T> extends AbstractTableModel {
    private final String[] columns;
    private List<T> rows = new ArrayList<>();

    protected ListTableModel(String... columns) {
        this.columns = columns;
    }

    protected abstract Object valueFor(T row, int column);

    public void setRows(List<T> newRows) {
        this.rows = newRows == null ? new ArrayList<>() : new ArrayList<>(newRows);
        fireTableDataChanged();
    }

    /** Returns the row at a model index, or null when the index is out of range. */
    public T getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public boolean isCellEditable(int row, int column) { return false; }

    @Override
    public Object getValueAt(int row, int column) {
        T item = getRow(row);
        return item == null ? "" : valueFor(item, column);
    }
}
