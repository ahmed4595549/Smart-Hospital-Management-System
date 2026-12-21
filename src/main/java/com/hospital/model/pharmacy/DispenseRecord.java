package com.hospital.model.pharmacy;

import com.hospital.model.clinical.Prescription;
import com.hospital.model.person.Pharmacist;

import java.time.*;
import java.util.*;

public record DispenseRecord(String id, Prescription prescription, Medication medication, Pharmacist pharmacist,
                             int quantity, LocalDateTime dispensedAt, String note) {
    public DispenseRecord {
        Objects.requireNonNull(id);
        Objects.requireNonNull(prescription);
        Objects.requireNonNull(medication);
        Objects.requireNonNull(pharmacist);
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        dispensedAt = dispensedAt == null ? LocalDateTime.now() : dispensedAt;
        note = note == null ? "" : note;
    }
}
