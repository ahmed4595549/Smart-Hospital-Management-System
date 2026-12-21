package com.hospital.service;

import com.hospital.model.clinical.*;
import com.hospital.model.person.Pharmacist;
import com.hospital.model.pharmacy.DispenseRecord;

import java.util.*;

public interface DispensingOperations {
    List<Prescription> getOpenPrescriptions();

    Map<PrescriptionItem, Integer> getAvailability(Prescription prescription);

    List<DispenseRecord> dispense(Prescription prescription, Pharmacist pharmacist);

    DispenseRecord dispenseItem(Prescription prescription, PrescriptionItem item, int quantity, Pharmacist pharmacist);

    void reject(Prescription prescription, String reason);
}
