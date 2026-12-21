package com.hospital.gui.table;

import com.hospital.model.hospital.Department;

public class DepartmentTableModel extends ListTableModel<Department> {
    public static final int STATUS_COLUMN = 2;

    public DepartmentTableModel() {
        super("ID", "Name", "Status");
    }

    @Override
    protected Object valueFor(Department d, int column) {
        switch (column) {
            case 0: return d.getId();
            case 1: return d.getName();
            case 2: return d.isActive() ? "Active" : "Inactive";
            default: return "";
        }
    }
}
