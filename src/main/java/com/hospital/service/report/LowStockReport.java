package com.hospital.service.report;

import com.hospital.model.pharmacy.*;

import java.util.*;

public class LowStockReport implements Report {
    private final Inventory inventory;

    public LowStockReport(Inventory inventory) {
        this.inventory = Objects.requireNonNull(inventory);
    }

    public String getName() {
        return "Low Stock";
    }

    public ReportResult generate(ReportCriteria c) {
        List<List<String>> rows = inventory.getLowStockItems().stream().map(s -> List.of(s.getMedication().id(), s.getMedication().name(), Integer.toString(s.getQuantity()), s.getStockStatus().name())).toList();
        return new ReportResult("Low Stock Medications", List.of("Medication ID", "Name", "Quantity", "Status"), rows);
    }
}
