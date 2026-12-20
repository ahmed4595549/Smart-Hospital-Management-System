package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import com.hospital.model.person.Patient;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends Repository<Patient, String> {
    Optional<Patient> findByPhone(String phone) throws PersistenceException;
    List<Patient> search(PatientSearchCriteria criteria) throws PersistenceException;
}
