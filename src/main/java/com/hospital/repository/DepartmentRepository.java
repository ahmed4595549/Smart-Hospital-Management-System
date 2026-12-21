package com.hospital.repository;

import com.hospital.model.hospital.Department;
import com.hospital.exception.PersistenceException;
import java.util.Optional;

public interface DepartmentRepository extends Repository<Department, String> {
    Optional<Department> findByName(String name) throws PersistenceException;
}
