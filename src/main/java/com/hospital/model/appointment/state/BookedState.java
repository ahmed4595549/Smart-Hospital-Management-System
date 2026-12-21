package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

public class BookedState extends BaseAppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.BOOKED; }
    @Override public AppointmentState checkIn() { return new CheckedInState(); }
    @Override public AppointmentState cancel() { return new CancelledState(); }
    @Override public AppointmentState markNoShow() { return new NoShowState(); }
    @Override public boolean canCheckIn() { return true; }
    @Override public boolean canCancel() { return true; }
    @Override public boolean canReschedule() { return true; }
}

