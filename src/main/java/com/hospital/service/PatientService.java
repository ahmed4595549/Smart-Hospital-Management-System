
package com.hospital.service;

import com.hospital.exception.DuplicatePatientException;
import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.model.person.Patient;
import com.hospital.persistence.IdGenerator;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.PatientSearchCriteria;
import com.hospital.validation.PatientValidator;
import com.hospital.validation.ValidationResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class PatientService implements PatientOperations {
    private final PatientRepository patientRepository;
    private final PatientValidator validator;
    private final IdGenerator idGenerator;

    public PatientService(PatientRepository patientRepository, PatientValidator validator, IdGenerator idGenerator) {
        this.patientRepository = patientRepository;
        this.validator = validator;
        this.idGenerator = idGenerator;
    }

    @Override
    public synchronized void register(Patient patient) throws HospitalException {
        validate(patient);
        trimTexts(patient);

        if (patientRepository.findByPhone(patient.getPhone()).isPresent()) {
            throw new DuplicatePatientException();
        }

        patient.setId(idGenerator.nextId("P"));
        patient.setRegisteredAt(LocalDateTime.now());
        patient.activate();
        patientRepository.save(patient);
    }

    @Override
    // prevents two threads from executing this method on the same object at the same time.
    public synchronized void update(Patient patient) throws HospitalException {
        validate(patient);
        trimTexts(patient);

        if (patient.getId() == null || !patientRepository.exists(patient.getId())) {
            throw new PatientNotFoundException(patient.getId());
        }

        Optional<Patient> samePhone = patientRepository.findByPhone(patient.getPhone());

        if (samePhone.isPresent() && !samePhone.get().getId().equals(patient.getId())) {
            throw new DuplicatePatientException();
        }

        patientRepository.save(patient);
    }

    @Override
    public synchronized void deactivate(Patient patient) throws HospitalException {
        if (patient == null || patient.getId() == null || !patientRepository.exists(patient.getId())) {
            throw new PatientNotFoundException(patient == null ? null : patient.getId());
        }

        patient.deactivate();
        patientRepository.save(patient);
    }

    @Override
    public Patient getById(String id) throws HospitalException {
        Optional<Patient> patient = patientRepository.findById(id);

        if (patient.isPresent()) {
            return patient.get();
        }

        throw new PatientNotFoundException(id);
    }

    @Override
    public List<Patient> search(PatientSearchCriteria criteria) {
        return patientRepository.search(criteria == null ? new PatientSearchCriteria() : criteria);
    }

    private void validate(Patient patient) throws InvalidDataException {
        ValidationResult result = validator.validate(patient);

        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
    }

    private void trimTexts(Patient patient) {
        patient.setFullName(patient.getFullName().trim());
        patient.setPhone(patient.getPhone().trim());
        patient.setAddress(patient.getAddress().trim());
    }
}
