package com.hospital.event;

import java.time.LocalDateTime;

public class ActivityEntry {
    private final LocalDateTime time;
    private final String description;

    public ActivityEntry(LocalDateTime time, String description) {
        this.time = time;
        this.description = description;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getDescription() {
        return description;
    }
}
