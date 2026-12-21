package com.hospital.model.queue.strategy;

import com.hospital.model.queue.QueueEntry;
import java.util.List;
import java.util.Optional;

// Strategy pattern
public interface QueueOrderingStrategy {
    Optional<QueueEntry> selectNext(List<QueueEntry> waiting);
}
