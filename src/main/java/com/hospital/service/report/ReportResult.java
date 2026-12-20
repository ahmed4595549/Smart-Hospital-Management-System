package com.hospital.service.report;

import java.util.*;

public record ReportResult(String title, List<String> columns, List<List<String>> rows) {
    public ReportResult {
        columns = List.copyOf(columns);
        rows = rows.stream().map(List::copyOf).toList();
    }
}
