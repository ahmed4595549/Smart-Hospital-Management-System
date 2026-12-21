package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends Repository<Appointment, String> {
    List<Appointment> findByDoctorAndDate(Doctor doctor, LocalDate date) throws PersistenceException;
    List<Appointment> findByPatient(Patient patient) throws PersistenceException;
    List<Appointment> findBetween(LocalDate from, LocalDate to) throws PersistenceException;
}
