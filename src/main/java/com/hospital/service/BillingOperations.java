package com.hospital.service;

import com.hospital.model.billing.*;
import com.hospital.model.clinical.Consultation;
import com.hospital.model.person.*;

import java.math.*;
import java.time.*;
import java.util.*;

public interface BillingOperations {
    Invoice generateInvoice(Consultation consultation);

    void addServiceToInvoice(Invoice invoice, String description, BigDecimal price);

    void applyDiscount(Invoice invoice, DiscountPolicy policy);

    Payment recordPayment(PaymentRequest request, Accountant accountant);

    List<Invoice> getInvoicesFor(Patient patient);

    List<Invoice> getUnpaidInvoices();

    BigDecimal getRevenue(LocalDate from, LocalDate to);
}
