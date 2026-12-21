package com.hospital.model.appointment;

import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private String id;
    private final Patient patient;
    private final Doctor doctor;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String reason;
    private AppointmentState state;
    private AppointmentState state;
    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDate date, LocalTime startTime,
                       LocalTime endTime, String reason,
                       AppointmentStatus status) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
        this.state = AppointmentStateFactory.fromStatus(status);
    }

    public Appointment(String id, Patient patient, Doctor doctor,
                       LocalDate date, LocalTime startTime,
                       LocalTime endTime, String reason) {
        this(id, patient, doctor, date, startTime, endTime,
                reason, AppointmentStatus.BOOKED);
    }
    // we made here the base is booked

    public AppointmentStatus getStatus() {
        return state.getStatus();
    }
    public TimeSlot getSlot() {
        return new TimeSlot(date, startTime, endTime, false);

    }
    public boolean occupiesSlot() {
        AppointmentStatus status = state.getStatus();

        return status != AppointmentStatus.CANCELLED
                && status != AppointmentStatus.NO_SHOW;
    }
    // make sure that the time slot is occupet or we can free it from the Schedule
    public boolean canCheckIn() {
        return state.canCheckIn();
    }

    public boolean canCancel() {
        return state.canCancel();
    }

    public boolean canReschedule() {
        return state.canReschedule();
    }
    public void checkIn() throws InvalidStatusTransitionException { state = state.checkIn(); }
    public void startConsultation() throws InvalidStatusTransitionException { state = state.startConsultation(); }
    public void complete() throws InvalidStatusTransitionException { state = state.complete(); }
    public void cancel() throws InvalidStatusTransitionException { state = state.cancel(); }
    public void markNoShow() throws InvalidStatusTransitionException { state = state.markNoShow(); }

    public void reschedule(LocalDate newDate,
                           LocalTime newStart,
                           LocalTime newEnd)
            throws InvalidStatusTransitionException {

        if (!state.canReschedule()) {
            throw state.getStatus().cannot("rescheduled");
        }

        this.date = newDate;
        this.startTime = newStart;
        this.endTime = newEnd;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }

    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    public String getReason() { return reason; }



}
