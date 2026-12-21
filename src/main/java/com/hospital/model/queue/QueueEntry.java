package com.hospital.model.queue;
import com.hospital.exception.InvalidStatusTransitionException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.person.Doctor;
import java.time.Duration;
import java.time.LocalDateTime;
public class QueueEntry {
    private final String token;
    private final Appointment appointment;
    private final Priority priority;
    private QueueStatus status;
    private final LocalDateTime checkInTime;
    private int callAttempts;
    public QueueEntry(String token, Appointment appointment, Priority priority, QueueStatus status, LocalDateTime checkInTime, int callAttempts) {
        this.token = token;
        this.appointment = appointment;
        this.priority = priority;
        this.status = status;
        this.checkInTime = checkInTime;
        this.callAttempts = callAttempts;
    }
    public QueueEntry(String token, Appointment appointment, Priority priority, LocalDateTime checkInTime) {
        this(token, appointment, priority, QueueStatus.WAITING, checkInTime, 0);
    }

    public Doctor getDoctor() {
        return appointment.getDoctor();
    }
    public void markCalled() throws InvalidStatusTransitionException {
        require(status == QueueStatus.WAITING, "called");

        status = QueueStatus.CALLED;
        callAttempts++;
    }
    public void returnToWaiting() throws InvalidStatusTransitionException {
        require(status == QueueStatus.CALLED, "returned to the waiting list");

        status = QueueStatus.WAITING;
    }
    public void markNoShow() throws InvalidStatusTransitionException {
        require(status == QueueStatus.CALLED, "marked as no-show");

        status = QueueStatus.NO_SHOW;
    }
    public void finish() throws InvalidStatusTransitionException {
        require(status == QueueStatus.IN_CONSULTATION, "finished");

        status = QueueStatus.DONE;
    }
    public long getWaitMinutes() {
        return Math.max(0, Duration.between(checkInTime, LocalDateTime.now()).toMinutes());
        // to avoid the negative  numbers( checkInTime-LocalDateTime)
    }


    private void require(boolean allowed, String action)
            throws InvalidStatusTransitionException {

        if (!allowed) {
            throw new InvalidStatusTransitionException(
                    "Queue entry " + token + " is " + status
                            + " and cannot be " + action + "."
            );
        }
    }







}
