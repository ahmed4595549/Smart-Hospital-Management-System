package com.hospital.model.appointment;
import com.hospital.exception.InvalidStatusTransitionException;

public enum AppointmentStatus {
    BOOKED("booked"),
    CHECKED_IN("checked-in"),
    IN_PROGRESS("in-progress"),
    COMPLETED("completed"),
    CANCELLED("cancelled"),
    NO_SHOW("no-show");
    private final String displayName;

    AppointmentStatus(String displayName) {
        this.displayName = displayName;
    }
    public String getDisplayName() { return displayName; }

    public InvalidStatusTransitionException cannot(String action) {
        return new InvalidStatusTransitionException(
                "Appointment in '%s' status cannot be %s.".formatted(displayName, action)
        );
    }



}
