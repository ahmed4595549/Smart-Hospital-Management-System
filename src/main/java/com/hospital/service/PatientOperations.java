
package com.hospital.service;

import com.hospital.exception.HospitalException;
import com.hospital.model.person.Patient;
import com.hospital.repository.PatientSearchCriteria;

import java.util.List;

public interface PatientOperations {

    void register(Patient patient) throws HospitalException;

    void update(Patient patient) throws HospitalException;

    void deactivate(Patient patient) throws HospitalException;

    Patient getById(String id) throws HospitalException;

    List<Patient> search(PatientSearchCriteria criteria) throws HospitalException;
}
