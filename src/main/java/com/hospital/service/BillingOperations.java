package com.hospital.service;

import com.hospital.exception.HospitalException;

import com.hospital.model.billing.*;
import com.hospital.model.clinical.Consultation;
import com.hospital.model.person.*;

import java.math.*;
import java.time.*;
import java.util.*;

public interface BillingOperations {
    Invoice generateInvoice(Consultation consultation) throws HospitalException;

    void addServiceToInvoice(Invoice invoice, String description, BigDecimal price) throws HospitalException;

    void applyDiscount(Invoice invoice, DiscountPolicy policy) throws HospitalException;

    Payment recordPayment(PaymentRequest request, Accountant accountant) throws HospitalException;

    List<Invoice> getInvoicesFor(Patient patient) throws HospitalException;

    List<Invoice> getUnpaidInvoices() throws HospitalException;

    BigDecimal getRevenue(LocalDate from, LocalDate to) throws HospitalException;
}
