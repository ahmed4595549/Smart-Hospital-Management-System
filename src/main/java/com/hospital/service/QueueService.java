
package com.hospital.service;

import com.hospital.event.Observer;
import com.hospital.event.QueueEvent;
import com.hospital.event.QueueEventType;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.EntityNotFoundException;
import com.hospital.exception.HospitalException;
import com.hospital.exception.InvalidDataException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.person.Doctor;
import com.hospital.model.queue.PatientQueue;
import com.hospital.model.queue.Priority;
import com.hospital.model.queue.QueueEntry;
import com.hospital.model.queue.QueueStatus;
import com.hospital.model.queue.strategy.QueueOrderingStrategy;
import com.hospital.persistence.TransactionManager;
import com.hospital.persistence.TransactionalAction;
import com.hospital.repository.QueueRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Check-in and the live queue of every doctor. Also the Observer subject for queue events. */
public class QueueService {
    public static final int MAX_CALL_ATTEMPTS = 3;
    private static final Logger LOG = Logger.getLogger(QueueService.class.getName());

    private final AppointmentService appointmentService;
    private final QueueRepository queueRepository;
    private final TokenGenerator tokenGenerator;
    private final TransactionManager transactionManager;
    private final QueueOrderingStrategy strategy;
    private final Clock clock;

    private final Map<String, PatientQueue> queues = new HashMap<>();
    private LocalDate queuesDate;
    private final List<Observer<? super QueueEvent>> observers = new CopyOnWriteArrayList<>();

    public QueueService(AppointmentService appointmentService, QueueRepository queueRepository,
                        TokenGenerator tokenGenerator, TransactionManager transactionManager,
                        QueueOrderingStrategy strategy) {
        this(appointmentService, queueRepository, tokenGenerator, transactionManager, strategy,
                Clock.systemDefaultZone());
    }

    public QueueService(AppointmentService appointmentService, QueueRepository queueRepository,
                        TokenGenerator tokenGenerator, TransactionManager transactionManager,
                        QueueOrderingStrategy strategy, Clock clock) {
        this.appointmentService = appointmentService;
        this.queueRepository = queueRepository;
        this.tokenGenerator = tokenGenerator;
        this.transactionManager = transactionManager;
        this.strategy = strategy;
        this.clock = clock;
    }


    public QueueEntry checkIn(Appointment appointment, Priority priority) throws HospitalException {
        if (appointment == null || priority == null) {
            throw new InvalidDataException("Choose the appointment and the priority.");
        }
        if (!appointment.getDate().equals(LocalDate.now(clock))) {
            throw new BusinessRuleException("Only today's appointments can be checked in.");
        }
        QueueEntry entry = inTransaction(() -> {
            appointmentService.checkIn(appointment);
            QueueEntry created = new QueueEntry(tokenGenerator.nextToken(), appointment, priority,
                    LocalDateTime.now(clock));
            queueFor(appointment.getDoctor()).enqueue(created);
            queueRepository.save(created);
            return created;
        });
        publish(QueueEventType.ENQUEUED, entry);
        return entry;
    }

    public Optional<QueueEntry> callNext(Doctor doctor) throws HospitalException {
        Optional<QueueEntry> called = inTransaction(() -> {
            Optional<QueueEntry> next = queueFor(doctor).callNext();
            if (next.isPresent()) {
                queueRepository.save(next.get());
            }
            return next;
        });

        if (called.isPresent()) {
            publish(QueueEventType.CALLED, called.get());
        }
        return called;
    }


    public void reportNoResponse(QueueEntry entry) throws HospitalException {
        QueueEntry live = inTransaction(() -> {
            QueueEntry current = findLive(entry.getDoctor(), entry.getToken());
            queueFor(entry.getDoctor()).handleNoResponse(current);
            if (current.getStatus() == QueueStatus.NO_SHOW) {
                appointmentService.markNoShow(current.getAppointment());
            }
            queueRepository.save(current);
            return current;
        });
        publish(live.getStatus() == QueueStatus.NO_SHOW ? QueueEventType.NO_SHOW : QueueEventType.NO_RESPONSE, live);
    }

    public void startConsultation(Appointment appointment) throws HospitalException {
        QueueEntry live = inTransaction(() -> {
            QueueEntry current = findByAppointment(appointment);
            current.startConsultation();
            appointmentService.startConsultation(appointment);
            queueRepository.save(current);
            return current;
        });
        publish(QueueEventType.STARTED, live);
    }

    public void finishConsultation(Appointment appointment) throws HospitalException {
        QueueEntry live = inTransaction(() -> {
            QueueEntry current = findByAppointment(appointment);
            current.finish();
            appointmentService.complete(appointment);
            queueRepository.save(current);
            return current;
        });
        publish(QueueEventType.DONE, live);
    }


    public List<QueueEntry> getQueue(Doctor doctor) {
        return queueFor(doctor).getAll();
    }

    public List<QueueEntry> getWaiting(Doctor doctor) {
        return queueFor(doctor).getWaiting();
    }

    public List<QueueEntry> getAllWaiting() {
        List<QueueEntry> waiting = new ArrayList<>();

        for (QueueEntry entry : queueRepository.findByDate(LocalDate.now(clock))) {
            if (entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }

        Collections.sort(waiting, new Comparator<QueueEntry>() {
            @Override
            public int compare(QueueEntry a, QueueEntry b) {
                return a.getCheckInTime().compareTo(b.getCheckInTime());
            }
        });

        return waiting;
    }

    public void addObserver(Observer<? super QueueEvent> observer) {
        observers.add(observer);
    }

    /
    private <T> T inTransaction(TransactionalAction<T> action) throws HospitalException {
        try {
            return transactionManager.execute(action);
        } catch (HospitalException | RuntimeException e) {
            synchronized (queues) {
                queues.clear();
            }
            throw e;
        }
    }

    private PatientQueue queueFor(Doctor doctor) {
        synchronized (queues) {
            LocalDate today = LocalDate.now(clock);
            if (!today.equals(queuesDate)) {
                queues.clear();
                queuesDate = today;
            }

            PatientQueue queue = queues.get(doctor.getId());

            if (queue == null) {
                queue = buildQueue(doctor.getId(), today);
                queues.put(doctor.getId(), queue);
            }

            return queue;
        }
    }

    private PatientQueue buildQueue(String doctorId, LocalDate day) {
        PatientQueue queue = new PatientQueue(strategy, MAX_CALL_ATTEMPTS);
        List<QueueEntry> saved = new ArrayList<>(queueRepository.findByDate(day));
        List<QueueEntry> doctorEntries = new ArrayList<>();

        for (QueueEntry entry : saved) {
            if (entry.getDoctor().getId().equals(doctorId)) {
                doctorEntries.add(entry);
            }
        }

        Collections.sort(doctorEntries, new Comparator<QueueEntry>() {
            @Override
            public int compare(QueueEntry a, QueueEntry b) {
                return a.getCheckInTime().compareTo(b.getCheckInTime());
            }
        });

        for (QueueEntry entry : doctorEntries) {
            queue.enqueue(entry);
        }

        return queue;
    }

    private QueueEntry findLive(Doctor doctor, String token) throws EntityNotFoundException {
        Optional<QueueEntry> entry = queueFor(doctor).findByToken(token);

        if (entry.isPresent()) {
            return entry.get();
        }

        throw new EntityNotFoundException("Queue entry " + token + " was not found.");
    }

    private QueueEntry findByAppointment(Appointment appointment) throws BusinessRuleException {
        Optional<QueueEntry> entry = queueFor(appointment.getDoctor())
                .findByAppointmentId(appointment.getId());

        if (entry.isPresent()) {
            return entry.get();
        }

        throw new BusinessRuleException("The patient has not been checked in.");
    }

    private void publish(QueueEventType type, QueueEntry entry) {
        QueueEvent event = new QueueEvent(type, entry, LocalDateTime.now(clock));
        for (Observer<? super QueueEvent> observer : observers) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "A queue observer failed", e);
            }
        }
    }
}
