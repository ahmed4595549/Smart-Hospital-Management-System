package com.hospital.model.appointment.state;

import com.hospital.exception.InvalidStatusTransitionException;
import com.hospital.model.appointment.AppointmentStatus;

// State pattern
public interface AppointmentState {
    AppointmentStatus getStatus();

    AppointmentState checkIn() throws InvalidStatusTransitionException;
    AppointmentState startConsultation() throws InvalidStatusTransitionException;
    AppointmentState complete() throws InvalidStatusTransitionException;
    AppointmentState cancel() throws InvalidStatusTransitionException;
    AppointmentState markNoShow() throws InvalidStatusTransitionException;

    boolean canCheckIn();
    boolean canCancel();
    boolean canReschedule();
}
