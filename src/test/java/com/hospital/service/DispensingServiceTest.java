package com.hospital.service;

import com.hospital.exception.InsufficientStockException;
import com.hospital.model.clinical.*;
import com.hospital.model.person.Pharmacist;
import com.hospital.model.pharmacy.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DispensingServiceTest {
    @Test void dispensesPartialQuantityAndTracksRemainder() {
        Medication medication = new Medication("M1", "Medicine", "General", BigDecimal.ONE);
        Inventory inventory = new Inventory(); inventory.addMedication(medication, 3, 1);
        Prescription prescription = new Prescription("RX1");
        PrescriptionItem item = new PrescriptionItem("M1", "1", "daily", 5, "", 5); prescription.addItem(item);
        DispensingService service = new DispensingService(inventory, List.of(medication), List.of(prescription));
        var records = service.dispense(prescription, new Pharmacist("PH1", "Pharmacist"));
        assertEquals(3, records.getFirst().quantity());
        assertEquals(2, item.getRemainingQuantity());
        assertEquals(0, inventory.getAvailableQuantity(medication));
    }

    @Test void rejectsDispenseWhenNoStockAvailable() {
        Medication medication = new Medication("M1", "Medicine", "General", BigDecimal.ONE);
        Inventory inventory = new Inventory(); inventory.addMedication(medication, 0, 1);
        Prescription prescription = new Prescription("RX1"); prescription.addItem(new PrescriptionItem("M1", "1", "daily", 1, "", 1));
        DispensingService service = new DispensingService(inventory, List.of(medication), List.of(prescription));
        assertThrows(InsufficientStockException.class, () -> service.dispense(prescription, new Pharmacist("PH1", "Pharmacist")));
    }
}
