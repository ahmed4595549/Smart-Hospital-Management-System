package com.hospital.service;

import com.hospital.model.clinical.*;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import com.hospital.validation.PrescriptionValidator;
import com.hospital.validation.VitalSignsValidator;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Coordinates consultation records and prescriptions for the current in-memory project stage.
 */
public class ConsultationService {
    private final Map<String, Consultation> consultations = new LinkedHashMap<>();
    private final Map<String, List<Prescription>> prescriptionsByConsultation = new HashMap<>();
    private final AtomicLong ids = new AtomicLong();
    private final VitalSignsValidator vitalSignsValidator = new VitalSignsValidator();
    private final PrescriptionValidator prescriptionValidator = new PrescriptionValidator();

    public synchronized Consultation startConsultation(Patient patient, Doctor doctor) {
        Objects.requireNonNull(patient, "Patient is required");
        Objects.requireNonNull(doctor, "Doctor is required");
        Consultation consultation = new Consultation("CON-" + ids.incrementAndGet(), patient, doctor);
        consultations.put(consultation.getId(), consultation);
        return consultation;
    }

    public synchronized void saveFindings(Consultation consultation, String symptoms, String diagnosis, String notes) {
        requireKnown(consultation);
        if (diagnosis == null || diagnosis.isBlank()) throw new IllegalArgumentException("Diagnosis is required");
        consultation.updateFindings(symptoms == null ? "" : symptoms.trim(), diagnosis.trim(), notes == null ? "" : notes.trim());
    }

    public synchronized void saveVitals(Consultation consultation, VitalSigns vitals) {
        requireKnown(consultation);
        List<String> errors = vitalSignsValidator.validate(vitals);
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));
        consultation.recordVitals(vitals);
    }

    public synchronized TestRequest requestTest(Consultation consultation, String name, BigDecimal price) {
        requireKnown(consultation);
        TestRequest request = new TestRequest("TST-" + ids.incrementAndGet(), name, price);
        consultation.addTest(request);
        return request;
    }

    public synchronized void recordTestResult(Consultation consultation, TestRequest request, String result) {
        requireKnown(consultation);
        if (!consultation.getTests().contains(request))
            throw new IllegalArgumentException("Test is not part of this consultation");
        request.recordResult(result);
    }

    public synchronized Prescription prescribe(Consultation consultation, List<PrescriptionItem> items) {
        requireKnown(consultation);
        List<String> errors = prescriptionValidator.validate(items);
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));
        if (consultation.isCompleted())
            throw new IllegalStateException("Cannot prescribe after consultation completion");
        if (!prescriptionsByConsultation.getOrDefault(consultation.getId(), List.of()).isEmpty())
            throw new IllegalStateException("Only one prescription is allowed per consultation");
        Prescription prescription = new Prescription("RX-" + ids.incrementAndGet());
        items.forEach(prescription::addItem);
        prescriptionsByConsultation.put(consultation.getId(), List.of(prescription));
        return prescription;
    }

    public synchronized void completeConsultation(Consultation consultation) {
        requireKnown(consultation);
        consultation.complete();
    }

    public synchronized MedicalRecord getPatientHistory(Patient patient) {
        Objects.requireNonNull(patient, "Patient is required");
        List<Consultation> visits = consultations.values().stream().filter(c -> c.getPatient().id().equals(patient.id())).toList();
        List<Prescription> prescriptions = visits.stream().flatMap(c -> prescriptionsByConsultation.getOrDefault(c.getId(), List.of()).stream()).toList();
        return new MedicalRecord(patient, visits, prescriptions);
    }

    public synchronized List<Consultation> getConsultations() {
        return List.copyOf(consultations.values());
    }

    private void requireKnown(Consultation consultation) {
        Objects.requireNonNull(consultation, "Consultation is required");
        if (consultations.get(consultation.getId()) != consultation)
            throw new IllegalArgumentException("Consultation was not started by this service");
    }
}
