package com.hospital.persistence;

import com.hospital.exception.PersistenceException;
import com.hospital.model.hospital.Department;
import com.hospital.persistence.serializer.DepartmentSerializer;
import com.hospital.repository.DepartmentRepository;
import java.util.Optional;

public class FileDepartmentRepository extends FileRepository<Department, String> implements DepartmentRepository {
    public FileDepartmentRepository(DataStore store) {
        super(store, new DepartmentSerializer());
    }

    protected String collectionName() { return "departments"; }
    protected String header() { return "id|name|active"; }
    protected String getId(Department department) { return department.getId(); }

    public Optional<Department> findByName(String name) throws PersistenceException {
        for (Department department : findAll()) {
            if (department.getName().equalsIgnoreCase(name)) return Optional.of(department);
        }
        return Optional.empty();
    }
}
