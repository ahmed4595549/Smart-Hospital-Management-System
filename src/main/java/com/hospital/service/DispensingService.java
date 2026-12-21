package com.hospital.service;

import com.hospital.exception.InsufficientStockException;
import com.hospital.model.clinical.*;
import com.hospital.model.person.Pharmacist;
import com.hospital.model.pharmacy.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class DispensingService implements DispensingOperations {
    private final Inventory inventory;
    private final Map<String, Medication> medications;
    private final List<Prescription> prescriptions = new ArrayList<>();
    private final List<DispenseRecord> records = new ArrayList<>();
    private final AtomicLong ids = new AtomicLong();

    public DispensingService(Inventory inventory, Collection<Medication> medications, Collection<Prescription> prescriptions) {
        this.inventory = Objects.requireNonNull(inventory);
        this.medications = new HashMap<>();
        medications.forEach(m -> this.medications.put(m.id(), m));
        this.prescriptions.addAll(prescriptions);
    }

    public synchronized List<Prescription> getOpenPrescriptions() {
        return prescriptions.stream().filter(Prescription::isOpen).toList();
    }

    public synchronized Map<PrescriptionItem, Integer> getAvailability(Prescription p) {
        Map<PrescriptionItem, Integer> r = new LinkedHashMap<>();
        for (var i : p.getItems()) {
            Medication m = medications.get(i.getMedicationId());
            r.put(i, m == null ? 0 : Math.min(i.getRemainingQuantity(), inventory.getAvailableQuantity(m)));
        }
        return Map.copyOf(r);
    }

    public synchronized List<DispenseRecord> dispense(Prescription p, Pharmacist pharmacist) {
        if (!p.isOpen()) throw new IllegalStateException("Prescription is not open");
        List<DispenseRecord> made = new ArrayList<>();
        for (var i : p.getItems()) {
            int q = getAvailability(p).get(i);
            if (q > 0) made.add(dispenseItem(p, i, q, pharmacist));
        }
        if (made.isEmpty()) throw new InsufficientStockException("No prescribed medication is currently available");
        return List.copyOf(made);
    }

    public synchronized DispenseRecord dispenseItem(Prescription p, PrescriptionItem item, int quantity, Pharmacist pharmacist) {
        Objects.requireNonNull(pharmacist);
        if (!p.isOpen()) throw new IllegalStateException("Prescription is not open");
        if (quantity <= 0 || quantity > item.getRemainingQuantity())
            throw new IllegalArgumentException("Quantity must be positive and no greater than prescribed remainder");
        Medication m = medications.get(item.getMedicationId());
        if (m == null) throw new IllegalArgumentException("Medication not found: " + item.getMedicationId());
        inventory.dispense(m, quantity);
        p.recordDispensed(item, quantity);
        var rec = new DispenseRecord("DSP-" + ids.incrementAndGet(), p, m, pharmacist, quantity, null, "");
        records.add(rec);
        return rec;
    }

    public synchronized void reject(Prescription p, String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Rejection reason required");
        p.reject(reason);
    }

    public synchronized List<DispenseRecord> getRecords() {
        return List.copyOf(records);
    }
}
