package com.hospital.service.proxy;

import com.hospital.exception.HospitalException;
import com.hospital.model.clinical.*;
import com.hospital.model.person.Pharmacist;
import com.hospital.model.pharmacy.DispenseRecord;
import java.util.*;
import com.hospital.service.DispensingOperations;
import com.hospital.service.Session;
import com.hospital.model.person.Permission;
import com.hospital.exception.UnauthorizedException;
import java.util.Objects;

public class AuthorizedDispensingService implements DispensingOperations {
    private final DispensingOperations delegate;
    private final Session session;

    public AuthorizedDispensingService(DispensingOperations delegate, Session session) {
        this.delegate = Objects.requireNonNull(delegate);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public List<Prescription> getOpenPrescriptions() throws HospitalException {
        session.require(Permission.DISPENSE_MEDICATION);
        return delegate.getOpenPrescriptions();
    }

    @Override
    public Map<PrescriptionItem, Integer> getAvailability(Prescription prescription) throws HospitalException {
        session.require(Permission.DISPENSE_MEDICATION);
        return delegate.getAvailability(prescription);
    }

    @Override
    public List<DispenseRecord> dispense(Prescription prescription, Pharmacist pharmacist) throws HospitalException {
        session.require(Permission.DISPENSE_MEDICATION);
        if (session.getUser() != pharmacist) {
            throw new UnauthorizedException("Dispensing must use the logged-in pharmacist.");
        }
        return delegate.dispense(prescription, pharmacist);
    }

    @Override
    public DispenseRecord dispenseItem(Prescription prescription, PrescriptionItem item, int quantity, Pharmacist pharmacist) throws HospitalException {
        session.require(Permission.DISPENSE_MEDICATION);
        if (session.getUser() != pharmacist) {
            throw new UnauthorizedException("Dispensing must use the logged-in pharmacist.");
        }
        return delegate.dispenseItem(prescription, item, quantity, pharmacist);
    }

    @Override
    public void reject(Prescription prescription, String reason) throws HospitalException {
        session.require(Permission.DISPENSE_MEDICATION);
        delegate.reject(prescription, reason);
    }
}
