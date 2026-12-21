package com.hospital.model.queue.strategy;

import com.hospital.model.queue.QueueEntry;
import java.util.List;
import java.util.Optional;


public class FifoStrategy implements QueueOrderingStrategy {
    @Override
    public Optional<QueueEntry> selectNext(List<QueueEntry> waiting) {
        // Returns Optional to avoid NullPointerException if the entry is not found
        if (waiting.isEmpty()) {
            return Optional.empty();
        } else {
            return Optional.of(waiting.get(0));
        }
        // First come, first served
    }
}