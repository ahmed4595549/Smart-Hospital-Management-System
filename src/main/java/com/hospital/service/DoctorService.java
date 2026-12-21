
package com.hospital.service;

import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.model.hospital.Department;
import com.hospital.model.hospital.WorkingSchedule;
import com.hospital.model.person.Doctor;
import com.hospital.persistence.TransactionManager;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.validation.ValidationResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserService userService;
    private final TransactionManager transactionManager;

    public DoctorService(DoctorRepository doctorRepository, DepartmentRepository departmentRepository,
                         UserService userService, TransactionManager transactionManager) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userService = userService;
        this.transactionManager = transactionManager;
    }

    /** Creates the login account (users.txt) and the doctor data (doctors.txt) in one transaction. */
    public void addDoctor(Doctor doctor, String rawPassword) throws HospitalException {
        checkDoctor(doctor);
        transactionManager.execute(() -> {
            userService.createUser(doctor, rawPassword);
            doctorRepository.save(doctor);
            return null;
        });
    }

    public void editDoctor(Doctor doctor) throws HospitalException {
        checkDoctor(doctor);
        transactionManager.execute(() -> {
            userService.updateUser(doctor);
            doctorRepository.save(doctor);
            return null;
        });
    }

    /** An inactive doctor cannot take new appointments (AppointmentService checks it). */
    public void deactivateDoctor(Doctor doctor) throws HospitalException {
        userService.deactivateUser(doctor);
    }

    public void setSchedule(Doctor doctor, WorkingSchedule schedule) throws HospitalException {
        if (schedule == null) {
            throw new InvalidDataException("The working schedule is required.");
        }
        doctor.setSchedule(schedule);
        doctorRepository.save(doctor);
    }

    public List<Doctor> getAllDoctors() {
        return sorted(doctorRepository.findAll());
    }

    public List<Doctor> getActiveDoctors() {
        List<Doctor> activeDoctors = new ArrayList<>();

        for (Doctor doctor : doctorRepository.findAll()) {
            if (doctor.isActive()) {
                activeDoctors.add(doctor);
            }
        }

        return sorted(activeDoctors);
    }

    public List<Doctor> getDoctorsByDepartment(Department department) {
        return sorted(doctorRepository.findByDepartment(department));
    }

    private List<Doctor> sorted(List<Doctor> doctors) {
        List<Doctor> sortedDoctors = new ArrayList<>(doctors);

        Collections.sort(sortedDoctors, new Comparator<Doctor>() {
            @Override
            public int compare(Doctor a, Doctor b) {
                return String.CASE_INSENSITIVE_ORDER.compare(
                        a.getFullName(), b.getFullName()
                );
            }
        });

        return sortedDoctors;
    }

    private void checkDoctor(Doctor doctor) throws InvalidDataException {
        ValidationResult result = new ValidationResult();

        if (doctor == null) {
            result.addError("Doctor data is required.");
            throw new InvalidDataException(result);
        }

        if (doctor.getSpecialty() == null || doctor.getSpecialty().trim().isEmpty()) {
            result.addError("The specialty is required.");
        }

        BigDecimal fee = doctor.getConsultationFee();

        if (fee == null || fee.signum() < 0) {
            result.addError("The consultation fee must be zero or more.");
        }

        if (doctor.getAppointmentDurationMinutes() < 5 ||
                doctor.getAppointmentDurationMinutes() > 120) {
            result.addError("The appointment duration must be between 5 and 120 minutes.");
        }

        Department department = doctor.getDepartment();

        if (department == null || department.getId() == null ||
                !departmentRepository.exists(department.getId())) {
            result.addError("Choose an existing department.");
        } else if (!department.isActive()) {
            result.addError("The department is not active.");
        }

        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
    }
}
