package com.hospital.service;

import com.hospital.exception.HospitalException;

import com.hospital.model.clinical.*;
import com.hospital.model.person.Pharmacist;
import com.hospital.model.pharmacy.DispenseRecord;

import java.util.*;

public interface DispensingOperations {
    List<Prescription> getOpenPrescriptions() throws HospitalException;

    Map<PrescriptionItem, Integer> getAvailability(Prescription prescription) throws HospitalException;

    List<DispenseRecord> dispense(Prescription prescription, Pharmacist pharmacist) throws HospitalException;

    DispenseRecord dispenseItem(Prescription prescription, PrescriptionItem item, int quantity, Pharmacist pharmacist) throws HospitalException;

    void reject(Prescription prescription, String reason) throws HospitalException;
}
