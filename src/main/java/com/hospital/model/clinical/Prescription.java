package com.hospital.model.clinical;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Prescription {
    private final String id;
    private final List<PrescriptionItem> items = new ArrayList<>();
    private PrescriptionStatus status = PrescriptionStatus.PENDING;

    public Prescription(String id) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Prescription id required");
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public synchronized void addItem(PrescriptionItem item) {
        if (status != PrescriptionStatus.PENDING)
            throw new IllegalStateException("Prescription is closed");
        items.add(Objects.requireNonNull(item));
    }

    public List<PrescriptionItem> getItems() {
        return List.copyOf(items);
    }

    public synchronized void recordDispensed(PrescriptionItem item, int quantity) {
        if (!items.contains(item))
            throw new IllegalArgumentException("Item is not on prescription");
        item.addDispensed(quantity);
        status = items.stream().allMatch(PrescriptionItem::isFullyDispensed) ? PrescriptionStatus.DISPENSED : PrescriptionStatus.PARTIALLY_DISPENSED;
    }

    public synchronized void reject(String reason) {
        if (status != PrescriptionStatus.PENDING)
            throw new IllegalStateException("Prescription is closed");
        status = PrescriptionStatus.REJECTED;
    }

    public boolean isOpen() {
        return status == PrescriptionStatus.PENDING || status == PrescriptionStatus.PARTIALLY_DISPENSED;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }
}
