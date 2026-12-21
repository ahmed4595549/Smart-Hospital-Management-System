package com.hospital.gui.table;

import com.hospital.model.person.Doctor;

public class DoctorTableModel extends ListTableModel<Doctor> {
    public static final int STATUS_COLUMN = 6;

    public DoctorTableModel() {
        super("ID", "Name", "Username", "Specialty", "Department", "Fee", "Status");
    }

    @Override
    protected Object valueFor(Doctor d, int column) {
        switch (column) {
            case 0: return d.getId();
            case 1: return d.getFullName();
            case 2: return d.getUsername();
            case 3: return d.getSpecialty();
            case 4: return d.getDepartment() == null ? "" : d.getDepartment().getName();
            case 5: return d.getConsultationFee().toPlainString();
            case 6: return d.isActive() ? "Active" : "Inactive";
            default: return "";
        }
    }
}
