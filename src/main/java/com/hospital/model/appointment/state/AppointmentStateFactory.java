package com.hospital.model.appointment.state;

import com.hospital.model.appointment.AppointmentStatus;

public class AppointmentStateFactory {
    private AppointmentStateFactory() { }
    public static AppointmentState fromStatus(AppointmentStatus status){
        switch (status) {
            case BOOKED: return new BookedState();
            case CHECKED_IN: return new CheckedInState();
            case IN_PROGRESS: return new InProgressState();
            case COMPLETED: return new CompletedState();
            case CANCELLED: return new CancelledState();
            case NO_SHOW: return new NoShowState();
            default: throw new IllegalArgumentException("Unknown status: " + status);
        }
    }
}
