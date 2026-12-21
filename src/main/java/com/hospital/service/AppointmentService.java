package com.hospital.service;
package com.hospital.service;

import com.hospital.exception.HospitalException;
import com.hospital.exception.InactiveDoctorException;
import com.hospital.exception.InvalidDataException;
import com.hospital.exception.OutsideWorkingHoursException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.exception.SlotNotAvailableException;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.appointment.TimeSlot;
import com.hospital.model.hospital.WorkingShift;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import com.hospital.persistence.IdGenerator;
import com.hospital.persistence.TransactionManager;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.validation.ValidationResult;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;
public class AppointmentService implements AppointmentOperations{
  //fixed service dependencies and schedule lock
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    private final IdGenerator idGenerator;
    private final TransactionManager transactionManager;

    private final Clock clock;


    private final Object scheduleLock = new Object();

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository,
                              IdGenerator idGenerator, TransactionManager transactionManager) {
        this(appointmentRepository, patientRepository, idGenerator, transactionManager, Clock.systemDefaultZone());
    }


    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository,
                              IdGenerator idGenerator, TransactionManager transactionManager, Clock clock) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.idGenerator = idGenerator;
        this.transactionManager = transactionManager;
        this.clock = clock;
    }
    @Override
    public Appointment book(Patient patient, Doctor doctor, LocalDate date, LocalTime start, String reason)
            throws HospitalException {
        ValidationResult result = new ValidationResult();
        if (patient == null) result.addError("choose a patient.");
        if (doctor == null) result.addError("choose a doctor.");
        if (date == null) result.addError("choose a date.");
        if (start == null) result.addError("choose a time.");
        if (!result.isValid()) {
            throw new InvalidDataException(result);
        }
        synchronized (scheduleLock) {
            return transactionManager.execute(() -> {
                if (patient.getId() == null || !patientRepository.exists(patient.getId())) {
                    throw new PatientNotFoundException(patient.getId());
                }
                LocalTime end = checkSlot(doctor, date, start, null);
                Appointment appointment = new Appointment(idGenerator.nextId("A"), patient, doctor, date, start, end,
                        reason == null ? "" : reason.trim());
                appointmentRepository.save(appointment);
                return appointment;
            });
        }
        @Override
        public void reschedule(Appointment appointment, LocalDate newDate, LocalTime newStart) throws HospitalException {
            if (appointment == null || newDate == null || newStart == null) {
                throw new InvalidDataException("choose the appointment, the new date and the new time.");
            }
            // transactionManager is the manger tha tdo this opreation
            synchronized (scheduleLock) {
                transactionManager.execute(() -> {
                    if (!appointment.canReschedule()) {
                        throw appointment.getStatus().cannot("rescheduled");
                    }
                    LocalTime newEnd = checkSlot(appointment.getDoctor(), newDate, newStart, appointment.getId());
                    appointment.reschedule(newDate, newStart, newEnd);
                    appointmentRepository.save(appointment);
                    return null;
                });
                // pass a function as an argument using a lambda expression.
            }
        }
        @Override
        public List<TimeSlot> getAvailableSlots(Doctor doctor, LocalDate date) {
            //  time slots for  the doctor working shifts and check  availability.
            List<TimeSlot> slots = new ArrayList<>();
            int minutes = doctor.getAppointmentDurationMinutes();

            if (!doctor.isActive() || minutes <= 0) {
                return slots;
            }

            // Get appointments that occupy a time slot
            List<Appointment> taken = new ArrayList<>();

            for (Appointment appointment : appointmentRepository.findByDoctorAndDate(doctor, date)) {
                if (appointment.occupiesSlot()) {
                    taken.add(appointment);
                }
            }

            LocalDateTime now = LocalDateTime.now(clock);

            for (WorkingShift shift : doctor.getSchedule().getShifts(date.getDayOfWeek())) {
                LocalTime slotStart = shift.getStart();

                while (true) {
                    LocalTime slotEnd = slotStart.plusMinutes(minutes);

                    if (!slotEnd.isAfter(slotStart) || slotEnd.isAfter(shift.getEnd())) {
                        break;
                    }

                    TimeSlot probe = new TimeSlot(date, slotStart, slotEnd, true);

                    // Check if the time slot overlaps with an existing appointment
                    boolean free = true;

                    for (Appointment appointment : taken) {
                        if (appointment.getSlot().overlaps(probe)) {
                            free = false;
                            break;
                        }
                    }

                    // Check if the time slot is not in the past
                    if (LocalDateTime.of(date, slotStart).isBefore(now)) {
                        free = false;
                    }

                    slots.add(new TimeSlot(date, slotStart, slotEnd, free));
                    slotStart = slotEnd;
                }
            }

            return slots;
        }
    }
    @Override
    public List<Appointment> getDoctorSchedule(Doctor doctor, LocalDate date) {
        return sortByTime(appointmentRepository.findByDoctorAndDate(doctor, date));
    }

    @Override
    public List<Appointment> getWeeklySchedule(Doctor doctor, LocalDate weekStart) {
        List<Appointment> week = new ArrayList<>();

        for (int day = 0; day < 7; day++) {
            week.addAll(
                    appointmentRepository.findByDoctorAndDate(doctor, weekStart.plusDays(day))
            );
        }

        return sortByTime(week);
    }

    @Override
    public List<Appointment> getAppointmentsBetween(LocalDate from, LocalDate to) {
        return sortByTime(appointmentRepository.findBetween(from, to));
    }

    @Override
    public List<Appointment> getAppointmentsFor(Patient patient) {
        List<Appointment> appointments =
                sortByTime(appointmentRepository.findByPatient(patient));

        Collections.reverse(appointments);

        return appointments;
    }


    public void checkIn(Appointment appointment) throws HospitalException {
        transactionManager.execute(() -> {
            appointment.checkIn();
            appointmentRepository.save(appointment);
            return null;
        });
    }

    public void startConsultation(Appointment appointment) throws HospitalException {
        transactionManager.execute(() -> {
            appointment.startConsultation();
            appointmentRepository.save(appointment);
            return null;
        });
    }

    public void complete(Appointment appointment) throws HospitalException {
        transactionManager.execute(() -> {
            appointment.complete();
            appointmentRepository.save(appointment);
            return null;
        });
    }

    public void markNoShow(Appointment appointment) throws HospitalException {
        transactionManager.execute(() -> {
            appointment.markNoShow();
            appointmentRepository.save(appointment);
            return null;
        });
    }


    private LocalTime checkSlot(Doctor doctor, LocalDate date, LocalTime start,
                                String ignoreAppointmentId) throws HospitalException {

        if (!doctor.isActive()) {
            throw new InactiveDoctorException();
        }

        if (LocalDateTime.of(date, start).isBefore(LocalDateTime.now(clock))) {
            throw new InvalidDataException("The appointment time cannot be in the past.");
        }

        int minutes = doctor.getAppointmentDurationMinutes();

        if (minutes <= 0) {
            throw new InvalidDataException("The doctor has no appointment duration.");
        }

        LocalTime end = start.plusMinutes(minutes);

        if (!end.isAfter(start) || !doctor.isWorkingAt(date.getDayOfWeek(), start, end)) {
            throw new OutsideWorkingHoursException();
        }

        TimeSlot wanted = new TimeSlot(date, start, end, true);

        for (Appointment existing : appointmentRepository.findByDoctorAndDate(doctor, date)) {

            boolean sameAppointment =
                    existing.getId() != null &&
                            existing.getId().equals(ignoreAppointmentId);

            if (!sameAppointment && existing.occupiesSlot()
                    && existing.getSlot().overlaps(wanted)) {

                throw new SlotNotAvailableException();
            }
        }

        return end;
    }

    private List<Appointment> sortByTime(List<Appointment> appointments) {

        List<Appointment> sorted = new ArrayList<>(appointments);

        Collections.sort(sorted, new Comparator<Appointment>() {
            @Override
            public int compare(Appointment a, Appointment b) {

                int dateComparison = a.getDate().compareTo(b.getDate());

                if (dateComparison != 0) {
                    return dateComparison;
                }

                return a.getStartTime().compareTo(b.getStartTime());
            }
        });

        return sorted;
    }


}
