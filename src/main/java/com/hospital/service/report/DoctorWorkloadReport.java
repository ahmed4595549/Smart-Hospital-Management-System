package com.hospital.service.report;

import java.util.*;

/**
 * Workload report over doctor/visit-count rows supplied by the appointment module.
 */
public class DoctorWorkloadReport implements Report {
    private final List<List<String>> workload;

    public DoctorWorkloadReport(Collection<List<String>> rows) {
        workload = rows.stream().map(List::copyOf).toList();
    }

    public String getName() {
        return "Doctor Workload";
    }

    public ReportResult generate(ReportCriteria c) {
        return new ReportResult("Doctor Workload", List.of("Doctor ID", "Doctor", "Appointments", "Completed"), workload);
    }
}
