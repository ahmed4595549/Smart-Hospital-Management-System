package com.hospital.repository;

import com.hospital.model.person.Doctor;
import com.hospital.model.hospital.Department;
import com.hospital.exception.PersistenceException;
import java.util.List;

public interface DoctorRepository extends Repository<Doctor, String> {
    List<Doctor> findByDepartment(Department department) throws PersistenceException;
}
