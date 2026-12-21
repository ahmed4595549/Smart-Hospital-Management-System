package com.hospital.model.queue;

import java.util.ArrayList;

public class PatientQueue {
    private final QueueOrderingStrategy strategy;
    private final int maxCallAttempts;
    private final List<QueueEntry> entries = new ArrayList<>();
    private final int maxCallAttempts;
    private final List<QueueEntry> entries = new ArrayList<>();
    public PatientQueue(QueueOrderingStrategy strategy, int maxCallAttempts) {
        this.strategy = strategy;
        this.maxCallAttempts = maxCallAttempts;
    }
    public synchronized void enqueue(QueueEntry entry) {
        entries.add(entry);
    }
    public synchronized Optional<QueueEntry> callNext()
            throws InvalidStatusTransitionException {

        Optional<QueueEntry> next = strategy.selectNext(waitingInOrder());

        if (next.isPresent()) {
            next.get().markCalled();
        }

        return next;
    }
    public synchronized void handleNoResponse(QueueEntry entry)
            throws InvalidStatusTransitionException {

        if (entry.getCallAttempts() >= maxCallAttempts) {
            entry.markNoShow();
        } else {
            entry.returnToWaiting();

            if (entries.remove(entry)) {
                entries.add(entry);
            }
        }
    }
    public synchronized List<QueueEntry> getWaiting() {
        return waitingInOrder();
    }
    public synchronized List<QueueEntry> getAll() {
        return new ArrayList<>(entries);
    }
    public synchronized Optional<QueueEntry> findByToken(String token) {
        for (QueueEntry entry : entries) {
            if (entry.getToken().equals(token)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    public synchronized Optional<QueueEntry> findByAppointmentId(String appointmentId) {
        for (QueueEntry entry : entries) {
            if (entry.getAppointment().getId().equals(appointmentId)) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    private List<QueueEntry> waitingInOrder() {
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry entry : entries) {
            if (entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }
        return waiting;
    }
}




}
