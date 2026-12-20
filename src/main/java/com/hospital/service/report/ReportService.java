package com.hospital.service.report;

import java.util.*;

public class ReportService {
    private final Map<String, Report> reports = new LinkedHashMap<>();

    public ReportService(Collection<Report> initial) {
        initial.forEach(this::register);
    }

    public synchronized void register(Report r) {
        Objects.requireNonNull(r);
        if (reports.putIfAbsent(r.getName().toLowerCase(Locale.ROOT), r) != null)
            throw new IllegalArgumentException("Duplicate report: " + r.getName());
    }

    public synchronized ReportResult run(String name, ReportCriteria criteria) {
        Report r = reports.get(name.toLowerCase(Locale.ROOT));
        if (r == null) throw new IllegalArgumentException("Unknown report: " + name);
        return r.generate(criteria);
    }

    public synchronized List<String> getReportNames() {
        return reports.values().stream().map(Report::getName).toList();
    }
}
