package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

public class InProgressState extends BaseAppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.IN_PROGRESS; }
    @Override public AppointmentState complete() { return new CompletedState(); }
}