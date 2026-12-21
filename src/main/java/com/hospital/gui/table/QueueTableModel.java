package com.hospital.gui.table;

import com.hospital.model.queue.QueueEntry;

public class QueueTableModel extends ListTableModel<QueueEntry> {
    public static final int STATUS_COLUMN = 4;

    public QueueTableModel() {
        super("Token", "Patient", "Doctor", "Priority", "Status", "Waiting (min)", "Calls");
    }

    @Override
    protected Object valueFor(QueueEntry e, int column) {
        switch (column) {
            case 0: return e.getToken();
            case 1: return e.getAppointment().getPatient().getFullName();
            case 2: return e.getDoctor().getFullName();
            case 3: return pretty(e.getPriority().name());
            case 4: return pretty(e.getStatus().name());
            case 5: return e.getWaitMinutes();
            case 6: return e.getCallAttempts();
            default: return "";
        }
    }

    static String pretty(String enumName) {
        String lower = enumName.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
