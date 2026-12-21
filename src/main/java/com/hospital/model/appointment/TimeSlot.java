package com.hospital.model.appointment;
import java.time.LocalDate;
import java.time.LocalTime;

public class TimeSlot {
    private final LocalDate date;
    private final LocalTime start;
    private final LocalTime end;
    private final boolean available;
    public TimeSlot(LocalDate date, LocalTime start, LocalTime end, boolean available) {
        this.date = date;
        this.start = start;
        this.end = end;
        this.available = available;
    }
    public boolean overlaps(TimeSlot other) {
        return date.equals(other.date)
                && start.isBefore(other.end)
                && other.start.isBefore(end);
    }


}
