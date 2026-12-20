package com.hospital.model.clinical;

import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Consultation {
    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDateTime startedAt = LocalDateTime.now();
    private LocalDateTime completedAt;
    private String symptoms = "", diagnosis = "", notes = "";
    private VitalSigns vitalSigns;
    private final List<TestRequest> tests = new ArrayList<>();

    public Consultation(String id, Patient patient, Doctor doctor) {
        this.id = Objects.requireNonNull(id);
        this.patient = Objects.requireNonNull(patient);
        this.doctor = Objects.requireNonNull(doctor);
    }

    private void editable() {
        if (completedAt != null)
            throw new IllegalStateException("Consultation is complete");
    }

    public synchronized void updateFindings(String s, String d, String n) {
        editable();
        symptoms = Objects.requireNonNull(s);
        diagnosis = Objects.requireNonNull(d);
        notes = Objects.requireNonNull(n);
    }

    public synchronized void recordVitals(VitalSigns v) {
        editable();
        vitalSigns = Objects.requireNonNull(v);
    }

    public synchronized void addTest(TestRequest t) {
        editable();
        tests.add(t);
    }

    public synchronized void complete() {
        editable();
        if (diagnosis.isBlank())
            throw new IllegalStateException("Diagnosis is required");
        completedAt = LocalDateTime.now();
    }

    public boolean isCompleted() {
        return completedAt != null;
    }

    public String getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public List<TestRequest> getTests() {
        return List.copyOf(tests);
    }
}
