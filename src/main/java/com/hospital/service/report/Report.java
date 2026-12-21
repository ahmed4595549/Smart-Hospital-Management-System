package com.hospital.service.report;

public interface Report {
    String getName();

    ReportResult generate(ReportCriteria criteria);
}
