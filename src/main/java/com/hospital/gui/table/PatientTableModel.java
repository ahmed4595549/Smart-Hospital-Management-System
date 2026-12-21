package com.hospital.gui.table;

import com.hospital.model.person.Patient;

public class PatientTableModel extends ListTableModel<Patient> {
    public static final int STATUS_COLUMN = 5;

    public PatientTableModel() {
        super("ID", "Name", "Phone", "Age", "Address", "Status");
    }

    @Override
    protected Object valueFor(Patient p, int column) {
        switch (column) {
            case 0: return p.getId();
            case 1: return p.getFullName();
            case 2: return p.getPhone();
            case 3: return p.getAge();
            case 4: return p.getAddress();
            case 5: return p.isActive() ? "Active" : "Inactive";
            default: return "";
        }
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == 3 ? Integer.class : String.class;
    }
}
