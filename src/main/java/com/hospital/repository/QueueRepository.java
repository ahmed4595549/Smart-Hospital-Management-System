package com.hospital.repository;

import com.hospital.exception.PersistenceException;
import com.hospital.model.queue.QueueEntry;
import java.time.LocalDate;
import java.util.List;

public interface QueueRepository extends Repository<QueueEntry, String> {
    List<QueueEntry> findByDate(LocalDate date) throws PersistenceException;
}
