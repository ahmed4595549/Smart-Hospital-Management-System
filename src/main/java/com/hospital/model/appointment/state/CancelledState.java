package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

// Final state:
public class CancelledState extends BaseAppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.CANCELLED; }
}
