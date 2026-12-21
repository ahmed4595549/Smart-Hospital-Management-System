package com.hospital.service;
import com.hospital.exception.HospitalException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.appointment.TimeSlot;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentOperations {
    // THIS ITERFACE TO DEAL WITH THE GUI WITH THE OPRATION O THE Appointment
// Book a new appointment for a patient with a doctor
    Appointment book(Patient patient, Doctor doctor, LocalDate date, LocalTime start, String reason) throws HospitalException;
    void reschedule(Appointment appointment, LocalDate newDate, LocalTime newStart) throws HospitalException;
    // FOR THE BOOKED ONE
    void cancel(Appointment appointment) throws HospitalException;
    List<TimeSlot> getAvailableSlots(Doctor doctor, LocalDate date) throws HospitalException;

    // FOR  one doctore all slotes
    List<Appointment> getDoctorSchedule(Doctor doctor, LocalDate date) throws HospitalException;
// that occupied only
    List<Appointment> getWeeklySchedule(Doctor doctor, LocalDate weekStart) throws HospitalException;
  //   the doctor  appointments for seven days
    List<Appointment> getAppointmentsBetween(LocalDate from, LocalDate to) throws HospitalException;

    List<Appointment> getAppointmentsFor(Patient patient) throws HospitalException;


}
