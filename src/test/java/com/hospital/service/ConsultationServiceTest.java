package com.hospital.service;

import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class ConsultationServiceTest {
    @Test void startsVisitSavesDiagnosisAndCompletes() {
        ConsultationService service = new ConsultationService();
        Patient patient = new Patient("P1", "Test Patient");
        Doctor doctor = new Doctor("D1", "Test Doctor", BigDecimal.TEN);
        var visit = service.startConsultation(patient, doctor);
        service.saveFindings(visit, "Cough", "Cold", "Rest");
        service.completeConsultation(visit);
        assertTrue(visit.isCompleted());
        assertEquals(1, service.getPatientHistory(patient).consultations().size());
    }

    @Test void refusesCompletionWithoutDiagnosis() {
        ConsultationService service = new ConsultationService();
        var visit = service.startConsultation(new Patient("P1", "Patient"), new Doctor("D1", "Doctor", BigDecimal.ZERO));
        assertThrows(IllegalStateException.class, () -> service.completeConsultation(visit));
    }
}
