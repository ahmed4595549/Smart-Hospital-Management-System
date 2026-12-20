package com.hospital.model.clinical;

public class PrescriptionItem {
    private final String medicationId, dosage, frequency, instructions;
    private final int quantityPrescribed;
    private int quantityDispensed;

    public PrescriptionItem(String medicationId, String dosage, String frequency, int durationDays, String instructions, int quantityPrescribed) {
        if (medicationId == null || medicationId.isBlank() || quantityPrescribed <= 0 || durationDays <= 0)
            throw new IllegalArgumentException("Invalid prescription item");
        this.medicationId = medicationId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.instructions = instructions;
        this.quantityPrescribed = quantityPrescribed;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public int getRemainingQuantity() {
        return quantityPrescribed - quantityDispensed;
    }

    public boolean isFullyDispensed() {
        return getRemainingQuantity() == 0;
    }

    public synchronized void addDispensed(int quantity) {
        if (quantity <= 0 || quantity > getRemainingQuantity())
            throw new IllegalArgumentException("Dispensed quantity exceeds prescription");
        quantityDispensed += quantity;
    }
}
