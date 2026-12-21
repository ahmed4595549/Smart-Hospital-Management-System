package com.hospital.model.clinical;

import com.hospital.model.person.Patient;

import java.util.List;

public record MedicalRecord(Patient patient, List<Consultation> consultations, List<Prescription> prescriptions) {
    public MedicalRecord {
        consultations = List.copyOf(consultations);
        prescriptions = List.copyOf(prescriptions);
    }

    public List<String> getDiagnosisHistory() {
        return consultations.stream().map(c -> c.getId()).toList();
    }
}
