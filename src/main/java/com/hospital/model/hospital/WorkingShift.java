package com.hospital.model.hospital;

import java.time.LocalTime;

public class WorkingShift {
    private final LocalTime start;
    private final LocalTime end;
    public WorkingShift(LocalTime start, LocalTime end) {
        if (!isValid(start, end)) {
            throw new IllegalArgumentException(
                    "A shift must start before it ends."
            );
        }
        this.start = start;
        this.end = end;
    }
    public static boolean isValid(LocalTime start, LocalTime end) {
        return start != null
                && end != null
                && start.isBefore(end);
    }
    public boolean contains(LocalTime periodStart, LocalTime periodEnd) {
        return !periodStart.isBefore(start)
                && !periodEnd.isAfter(end)
                && periodStart.isBefore(periodEnd);
        // to make sure that is the whole blok is inside the doctore time
    }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }



}
