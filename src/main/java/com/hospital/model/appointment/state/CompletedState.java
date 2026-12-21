package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

/** Final state: every action is illegal (inherited from BaseAppointmentState). */
public class CompletedState extends BaseAppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.COMPLETED; }
}
