package com.hospital.model.pharmacy;

import java.time.*;

public record InventoryEvent(InventoryEventType type, StockItem item, LocalDateTime timestamp) {
    public InventoryEvent(InventoryEventType type, StockItem item) {
        this(type, item, LocalDateTime.now());
    }

    public String getDescription() {
        return type + ": " + item.getMedication().name() + " (" + item.getQuantity() + ")";
    }
}
