package com.hospital.service.report;

import com.hospital.model.billing.Invoice;

import java.time.*;
import java.util.*;
import java.math.*;

public class RevenueReport implements Report {
    private final Collection<Invoice> invoices;

    public RevenueReport(Collection<Invoice> invoices) {
        this.invoices = Objects.requireNonNull(invoices);
    }

    public String getName() {
        return "Revenue";
    }

    public ReportResult generate(ReportCriteria c) {
        LocalDate from = c.from() == null ? LocalDate.MIN : c.from(), to = c.to() == null ? LocalDate.MAX : c.to();
        BigDecimal total = invoices.stream().flatMap(i -> i.getPaymentHistory().stream()).filter(p -> {
            LocalDate d = p.paidAt().toLocalDate();
            return !d.isBefore(from) && !d.isAfter(to);
        }).map(p -> p.amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReportResult("Revenue", List.of("From", "To", "Revenue"), List.of(List.of(from.toString(), to.toString(), total.toPlainString())));
    }
}
