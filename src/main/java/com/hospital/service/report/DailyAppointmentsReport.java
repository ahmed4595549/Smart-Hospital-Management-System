package com.hospital.service.report;

import java.time.*;
import java.util.*;

/**
 * Daily appointment report over rows supplied by the appointment module.
 */
public class DailyAppointmentsReport implements Report {
    private final List<List<String>> appointments;

    public DailyAppointmentsReport(Collection<List<String>> rows) {
        appointments = rows.stream().map(List::copyOf).toList();
    }

    public String getName() {
        return "Daily Appointments";
    }

    public ReportResult generate(ReportCriteria c) {
        return new ReportResult("Daily Appointments", List.of("Appointment ID", "Patient", "Doctor", "Date", "Time", "Status"), appointments.stream().filter(r -> c.from() == null || r.size() < 4 || !LocalDate.parse(r.get(3)).isBefore(c.from())).filter(r -> c.to() == null || r.size() < 4 || !LocalDate.parse(r.get(3)).isAfter(c.to())).toList());
    }
}
