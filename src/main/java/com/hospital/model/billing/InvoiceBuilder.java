package com.hospital.model.billing;

import java.math.BigDecimal;

public class InvoiceBuilder {
    private String id;
    private Invoice invoice;
    public InvoiceBuilder withId(String id){this.id=id;return this;} public InvoiceBuilder forPatient(Object ignored){return this;} public InvoiceBuilder addService(String description,BigDecimal price){ensure().addItem(new InvoiceItem(ItemType.SERVICE,description,1,price));return this;} public InvoiceBuilder addConsultationFee(BigDecimal fee){ensure().addItem(new InvoiceItem(ItemType.CONSULTATION,"Consultation",1,fee));return this;} public InvoiceBuilder withDiscount(DiscountPolicy p){ensure().applyDiscount(p);return this;} public Invoice build(){if(id==null||id.isBlank())throw new IllegalStateException("Invoice id required");return ensure();} private Invoice ensure(){if(invoice==null)invoice=new Invoice(id==null?"":id);return invoice;} }
