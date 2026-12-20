package com.hospital.model.pharmacy;

import java.math.BigDecimal;

public record Medication(String id, String name, String category, BigDecimal unitPrice) {
    public Medication {
        if (id == null || name == null || unitPrice == null || unitPrice.signum() < 0)
            throw new IllegalArgumentException("Invalid medication");
    }
}
