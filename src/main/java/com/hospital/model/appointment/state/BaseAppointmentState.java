package com.hospital.model.appointment.state;

import com.hospital.exception.InvalidStatusTransitionException;

// Default behaviour
public abstract class BaseAppointmentState implements AppointmentState {

    @Override
    public AppointmentState checkIn() throws InvalidStatusTransitionException {
        throw getStatus().cannot("checked in");
    }

    @Override
    public AppointmentState startConsultation() throws InvalidStatusTransitionException {
        throw getStatus().cannot("started");
    }

    @Override
    public AppointmentState complete() throws InvalidStatusTransitionException {
        throw getStatus().cannot("completed");
    }

    @Override
    public AppointmentState cancel() throws InvalidStatusTransitionException {
        throw getStatus().cannot("cancelled");
    }

    @Override
    public AppointmentState markNoShow() throws InvalidStatusTransitionException {
        throw getStatus().cannot("marked as no-show");
    }

    @Override public boolean canCheckIn() { return false; }
    @Override public boolean canCancel() { return false; }
    @Override public boolean canReschedule() { return false; }
}
