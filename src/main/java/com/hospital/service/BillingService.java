package com.hospital.service;

import com.hospital.model.billing.*;
import com.hospital.model.clinical.*;
import com.hospital.model.person.*;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

import com.hospital.validation.PaymentValidator;

public class BillingService implements BillingOperations {
    private final Map<String, Invoice> invoices = new LinkedHashMap<>();
    private final Map<String, String> patientByInvoice = new HashMap<>();
    private final Map<String, String> consultationToInvoice = new HashMap<>();
    private final AtomicLong ids = new AtomicLong();
    private final PaymentValidator validator = new PaymentValidator();
    private final List<Consumer<BillingEvent>> observers = new CopyOnWriteArrayList<>();

    public synchronized Invoice generateInvoice(Consultation c) {
        Objects.requireNonNull(c);
        if (!c.isCompleted()) throw new IllegalStateException("Complete consultation before billing");
        if (consultationToInvoice.containsKey(c.getId()))
            throw new IllegalStateException("Invoice already exists for consultation");
        String id = "INV-" + LocalDate.now().getYear() + "-" + String.format("%04d", ids.incrementAndGet());
        InvoiceBuilder b = new InvoiceBuilder().withId(id).addConsultationFee(c.getDoctor().consultationFee());
        for (TestRequest t : c.getTests()) b.addService("Test: " + t.getName(), t.getPrice());
        Invoice inv = b.build();
        invoices.put(id, inv);
        patientByInvoice.put(id, c.getPatient().id());
        consultationToInvoice.put(c.getId(), id);
        publish(new BillingEvent(BillingEventType.INVOICE_CREATED, inv));
        return inv;
    }

    public synchronized void addServiceToInvoice(Invoice invoice, String description, BigDecimal price) {
        requireStored(invoice);
        invoice.addItem(new InvoiceItem(ItemType.SERVICE, description, 1, price));
    }

    public synchronized void applyDiscount(Invoice invoice, DiscountPolicy policy) {
        requireStored(invoice);
        invoice.applyDiscount(policy);
    }

    public synchronized Payment recordPayment(PaymentRequest request, Accountant accountant) {
        List<String> errors = validator.validate(request);
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));
        Objects.requireNonNull(accountant, "Accountant is required");
        Invoice invoice = invoices.get(request.invoiceId());
        if (invoice == null) throw new IllegalArgumentException("Invoice not found: " + request.invoiceId());
        Payment payment = new Payment("PAY-" + ids.incrementAndGet(), request.amount(), request.method(), LocalDateTime.now());
        invoice.recordPayment(payment);
        publish(new BillingEvent(BillingEventType.PAYMENT_RECEIVED, invoice));
        return payment;
    }

    public synchronized List<Invoice> getInvoicesFor(Patient patient) {
        Objects.requireNonNull(patient);
        return invoices.values().stream().filter(i -> patient.id().equals(patientByInvoice.get(i.getId()))).toList();
    }

    public synchronized List<Invoice> getUnpaidInvoices() {
        return invoices.values().stream().filter(i -> i.getStatus() != InvoiceStatus.PAID).toList();
    }

    public synchronized BigDecimal getRevenue(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to))
            throw new IllegalArgumentException("Valid date range required");
        return invoices.values().stream().flatMap(i -> i.getPaymentHistory().stream()).filter(p -> !p.paidAt().toLocalDate().isBefore(from) && !p.paidAt().toLocalDate().isAfter(to)).map(Payment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addObserver(Consumer<BillingEvent> observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    private void publish(BillingEvent event) {
        observers.forEach(o -> o.accept(event));
    }

    private void requireStored(Invoice invoice) {
        if (invoice == null || invoices.get(invoice.getId()) != invoice)
            throw new IllegalArgumentException("Invoice is not managed by this billing service");
    }
}
