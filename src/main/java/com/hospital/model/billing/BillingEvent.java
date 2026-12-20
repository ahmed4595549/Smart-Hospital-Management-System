package com.hospital.model.billing;
import java.time.*;
public record BillingEvent(BillingEventType type,Invoice invoice,LocalDateTime timestamp){
    public BillingEvent(BillingEventType type,Invoice invoice){
        this(type,invoice,LocalDateTime.now());
    }
    public String getDescription(){return type+": invoice "+invoice.getId();}}
