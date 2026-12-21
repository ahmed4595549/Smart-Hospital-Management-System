package com.hospital.service.proxy;

import com.hospital.exception.HospitalException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.appointment.TimeSlot;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import com.hospital.service.AppointmentOperations;
import com.hospital.service.Session;
import com.hospital.model.person.Permission;
import com.hospital.exception.UnauthorizedException;
import java.util.Objects;

public class AuthorizedAppointmentService implements AppointmentOperations {
    private final AppointmentOperations delegate;
    private final Session session;

    public AuthorizedAppointmentService(AppointmentOperations delegate, Session session) {
        this.delegate = Objects.requireNonNull(delegate);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public Appointment book(Patient patient, Doctor doctor, LocalDate date, LocalTime start, String reason) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        return delegate.book(patient, doctor, date, start, reason);
    }

    @Override
    public void reschedule(Appointment appointment, LocalDate newDate, LocalTime newStart) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        delegate.reschedule(appointment, newDate, newStart);
    }

    @Override
    public void cancel(Appointment appointment) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        delegate.cancel(appointment);
    }

    @Override
    public List<TimeSlot> getAvailableSlots(Doctor doctor, LocalDate date) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        return delegate.getAvailableSlots(doctor, date);
    }

    @Override
    public List<Appointment> getDoctorSchedule(Doctor doctor, LocalDate date) throws HospitalException {
        session.require(Permission.VIEW_SCHEDULES);
        if (session.getUser() instanceof Doctor && session.getUser() != doctor) {
            throw new UnauthorizedException("You can only view your own schedule.");
        }
        return delegate.getDoctorSchedule(doctor, date);
    }

    @Override
    public List<Appointment> getWeeklySchedule(Doctor doctor, LocalDate weekStart) throws HospitalException {
        session.require(Permission.VIEW_SCHEDULES);
        if (session.getUser() instanceof Doctor && session.getUser() != doctor) {
            throw new UnauthorizedException("You can only view your own schedule.");
        }
        return delegate.getWeeklySchedule(doctor, weekStart);
    }

    @Override
    public List<Appointment> getAppointmentsBetween(LocalDate from, LocalDate to) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        return delegate.getAppointmentsBetween(from, to);
    }

    @Override
    public List<Appointment> getAppointmentsFor(Patient patient) throws HospitalException {
        session.require(Permission.BOOK_APPOINTMENT);
        return delegate.getAppointmentsFor(patient);
    }
}
