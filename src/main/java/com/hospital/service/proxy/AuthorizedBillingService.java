package com.hospital.service.proxy;

import com.hospital.exception.HospitalException;
import com.hospital.model.billing.*;
import com.hospital.model.clinical.Consultation;
import com.hospital.model.person.*;
import java.math.*;
import java.time.*;
import java.util.*;
import com.hospital.service.BillingOperations;
import com.hospital.service.Session;
import com.hospital.model.person.Permission;
import com.hospital.exception.UnauthorizedException;
import java.util.Objects;

public class AuthorizedBillingService implements BillingOperations {
    private final BillingOperations delegate;
    private final Session session;

    public AuthorizedBillingService(BillingOperations delegate, Session session) {
        this.delegate = Objects.requireNonNull(delegate);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public Invoice generateInvoice(Consultation consultation) throws HospitalException {
        session.require(Permission.GENERATE_INVOICE);
        return delegate.generateInvoice(consultation);
    }

    @Override
    public void addServiceToInvoice(Invoice invoice, String description, BigDecimal price) throws HospitalException {
        session.require(Permission.GENERATE_INVOICE);
        delegate.addServiceToInvoice(invoice, description, price);
    }

    @Override
    public void applyDiscount(Invoice invoice, DiscountPolicy policy) throws HospitalException {
        session.require(Permission.GENERATE_INVOICE);
        delegate.applyDiscount(invoice, policy);
    }

    @Override
    public Payment recordPayment(PaymentRequest request, Accountant accountant) throws HospitalException {
        session.require(Permission.RECORD_PAYMENT);
        if (session.getUser() != accountant) {
            throw new UnauthorizedException("Payment must use the logged-in accountant.");
        }
        return delegate.recordPayment(request, accountant);
    }

    @Override
    public List<Invoice> getInvoicesFor(Patient patient) throws HospitalException {
        session.require(Permission.GENERATE_INVOICE);
        return delegate.getInvoicesFor(patient);
    }

    @Override
    public List<Invoice> getUnpaidInvoices() throws HospitalException {
        session.require(Permission.GENERATE_INVOICE);
        return delegate.getUnpaidInvoices();
    }

    @Override
    public BigDecimal getRevenue(LocalDate from, LocalDate to) throws HospitalException {
        session.require(Permission.VIEW_REPORTS);
        return delegate.getRevenue(from, to);
    }
}
