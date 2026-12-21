package com.hospital.service.proxy;

import com.hospital.exception.HospitalException;
import com.hospital.model.person.Patient;
import com.hospital.repository.PatientSearchCriteria;
import java.util.List;
import com.hospital.service.PatientOperations;
import com.hospital.service.Session;
import com.hospital.model.person.Permission;
import com.hospital.exception.UnauthorizedException;
import java.util.Objects;

public class AuthorizedPatientService implements PatientOperations {
    private final PatientOperations delegate;
    private final Session session;

    public AuthorizedPatientService(PatientOperations delegate, Session session) {
        this.delegate = Objects.requireNonNull(delegate);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public void register(Patient patient) throws HospitalException {
        session.require(Permission.REGISTER_PATIENT);
        delegate.register(patient);
    }

    @Override
    public void update(Patient patient) throws HospitalException {
        session.require(Permission.REGISTER_PATIENT);
        delegate.update(patient);
    }

    @Override
    public void deactivate(Patient patient) throws HospitalException {
        session.require(Permission.REGISTER_PATIENT);
        delegate.deactivate(patient);
    }

    @Override
    public Patient getById(String id) throws HospitalException {
        session.require(Permission.VIEW_PATIENTS);
        return delegate.getById(id);
    }

    @Override
    public List<Patient> search(PatientSearchCriteria criteria) throws HospitalException {
        session.require(Permission.VIEW_PATIENTS);
        return delegate.search(criteria);
    }
}
