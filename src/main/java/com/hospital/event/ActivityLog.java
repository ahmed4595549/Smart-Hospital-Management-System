package com.hospital.event;

import java.util.ArrayList;
import java.util.List;

public class ActivityLog implements Observer<DomainEvent> {
    private final List<ActivityEntry> entries = new ArrayList<>();

    @Override
    public void onEvent(DomainEvent event) {
        entries.add(new ActivityEntry(event.getTimestamp(), event.getDescription()));
    }

    public List<ActivityEntry> getRecent(int limit) {
        List<ActivityEntry> recent = new ArrayList<>();
        for (int i = entries.size() - 1; i >= 0 && recent.size() < limit; i--) {
            recent.add(entries.get(i));
        }
        return recent;
    }
}
