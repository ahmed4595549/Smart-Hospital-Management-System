package com.hospital.service.report;

import java.time.*;

public record ReportCriteria(LocalDate from, LocalDate to) {
    public ReportCriteria {
        if (from != null && to != null && from.isAfter(to))
            throw new IllegalArgumentException("Start date is after end date");
    }
}
