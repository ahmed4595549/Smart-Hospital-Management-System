
package com.hospital.service;

import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.model.hospital.Department;
import com.hospital.persistence.IdGenerator;
import com.hospital.repository.DepartmentRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final IdGenerator idGenerator;

    public DepartmentService(DepartmentRepository departmentRepository, IdGenerator idGenerator) {
        this.departmentRepository = departmentRepository;
        this.idGenerator = idGenerator;
    }

    /** A new department is just a new row: nothing else in the system changes (PDF 4.2). */
    public synchronized Department addDepartment(String name) throws HospitalException {
        String cleanName = requireName(name);

        if (departmentRepository.findByName(cleanName).isPresent()) {
            throw new BusinessRuleException("A department with this name already exists.");
        }

        Department department = new Department(idGenerator.nextId("DEP"), cleanName, true);
        departmentRepository.save(department);
        return department;
    }

    public synchronized void renameDepartment(Department department, String newName) throws HospitalException {
        String cleanName = requireName(newName);

        if (departmentRepository.findByName(cleanName).isPresent()
                && !departmentRepository.findByName(cleanName).get().getId().equals(department.getId())) {
            throw new BusinessRuleException("A department with this name already exists.");
        }

        department.rename(cleanName);
        departmentRepository.save(department);
    }

    public synchronized void deactivateDepartment(Department department) throws HospitalException {
        department.deactivate();
        departmentRepository.save(department);
    }

    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>(departmentRepository.findAll());

        Collections.sort(departments, new Comparator<Department>() {
            @Override
            public int compare(Department a, Department b) {
                return String.CASE_INSENSITIVE_ORDER.compare(a.getName(), b.getName());
            }
        });

        return departments;
    }

    private String requireName(String name) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("The department name is required.");
        }

        return name.trim();
    }
}

