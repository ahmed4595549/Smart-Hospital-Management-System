package com.hospital.service;

import java.time.*;

public record DailyStat(LocalDate date, int totalVisits, int completedVisits) {
}
