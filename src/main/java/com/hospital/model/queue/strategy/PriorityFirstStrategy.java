package com.hospital.model.queue.strategy;

import com.hospital.model.queue.QueueEntry;
import java.util.List;
import java.util.Optional;

public class PriorityFirstStrategy implements QueueOrderingStrategy {
    @Override
    public Optional<QueueEntry> selectNext(List<QueueEntry> waiting) {
        QueueEntry best = null;
        for (QueueEntry entry : waiting) {
            if (best == null || entry.getPriority().compareTo(best.getPriority()) > 0) {
                best = entry;
            }
        }
        return Optional.ofNullable(best);
    }
}


