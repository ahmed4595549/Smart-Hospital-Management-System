package com.hospital.model.billing;

import java.math.BigDecimal;
import java.util.Objects;

/** Builds an invoice incrementally from consultation and additional service charges. */
public class InvoiceBuilder {
    private String id;
    private Invoice invoice;

    public InvoiceBuilder withId(String id) { this.id = Objects.requireNonNull(id); return this; }
    public InvoiceBuilder forPatient(Object patient) { Objects.requireNonNull(patient, "Patient is required"); return this; }
    public InvoiceBuilder addService(String description, BigDecimal price) { ensure().addItem(new InvoiceItem(ItemType.SERVICE, description, 1, price)); return this; }
    public InvoiceBuilder addConsultationFee(BigDecimal fee) { ensure().addItem(new InvoiceItem(ItemType.CONSULTATION, "Consultation", 1, fee)); return this; }
    public InvoiceBuilder withDiscount(DiscountPolicy policy) { ensure().applyDiscount(policy); return this; }
    public Invoice build() {
        if (id == null || id.isBlank()) throw new IllegalStateException("Invoice id is required");
        if (invoice == null) invoice = new Invoice(id);
        if (!invoice.getId().equals(id)) throw new IllegalStateException("Invoice id changed after items were added");
        return invoice;
    }
    private Invoice ensure() { if (invoice == null) { if (id == null || id.isBlank()) throw new IllegalStateException("Call withId before adding invoice items"); invoice = new Invoice(id); } return invoice; }
}
