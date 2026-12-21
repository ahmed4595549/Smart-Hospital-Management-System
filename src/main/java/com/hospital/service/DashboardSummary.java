package com.hospital.service;

import java.math.*;

public record DashboardSummary(int registeredPatients, int appointmentsToday, int waitingPatients,
                               int completedConsultations, int cancellations, BigDecimal revenueToday,
                               double averageWaitMinutes) {
}