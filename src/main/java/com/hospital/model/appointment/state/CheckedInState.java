package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

public class CheckedInState extends BaseAppointmentState {
    @Override public AppointmentStatus getStatus() { return AppointmentStatus.CHECKED_IN; }
    @Override public AppointmentState startConsultation() { return new InProgressState(); }
    @Override public AppointmentState markNoShow() { return new NoShowState(); }
}
