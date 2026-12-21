package com.hospital.gui.table;

import com.hospital.model.appointment.Appointment;
import java.time.format.DateTimeFormatter;

public class AppointmentTableModel extends ListTableModel<Appointment> {
    public static final int STATUS_COLUMN = 6;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public AppointmentTableModel() {
        super("ID", "Date", "Time", "Patient", "Doctor", "Reason", "Status");
    }

    @Override
    protected Object valueFor(Appointment a, int column) {
        switch (column) {
            case 0: return a.getId();
            case 1: return a.getDate().toString();
            case 2: return a.getStartTime().format(TIME) + " - " + a.getEndTime().format(TIME);
            case 3: return a.getPatient().getFullName();
            case 4: return a.getDoctor().getFullName();
            case 5: return a.getReason() == null ? "" : a.getReason();
            case 6: return a.getStatus().getDisplayName();
            default: return "";
        }
    }
}
