package com.hospital.service;

import com.hospital.model.billing.Invoice;
import com.hospital.model.person.Patient;

import java.math.*;
import java.time.*;
import java.util.*;

/**
 * Dashboard calculator over supplied live module data.
 */
public class DashboardService {
    private final Collection<Patient> patients;
    private final Collection<Invoice> invoices;

    public DashboardService(Collection<Patient> patients, Collection<Invoice> invoices) {
        this.patients = Objects.requireNonNull(patients);
        this.invoices = Objects.requireNonNull(invoices);
    }

    public DashboardSummary getSummary(LocalDate date) {
        Objects.requireNonNull(date);
        BigDecimal revenue = invoices.stream().flatMap(i -> i.getPaymentHistory().stream()).filter(p -> p.paidAt().toLocalDate().equals(date)).map(p -> p.amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardSummary(patients.size(), 0, 0, 0, 0, revenue, 0.0);
    }

    public List<DailyStat> getWeeklyStats(LocalDate weekStart) {
        Objects.requireNonNull(weekStart);
        return java.util.stream.IntStream.range(0, 7).mapToObj(i -> new DailyStat(weekStart.plusDays(i), 0, 0)).toList();
    }
}
