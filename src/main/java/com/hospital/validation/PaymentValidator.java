package com.hospital.validation;

import com.hospital.model.billing.PaymentRequest;

import java.util.*;

public class PaymentValidator {
    public List<String> validate(PaymentRequest r) {
        List<String> e = new ArrayList<>();
        if (r == null) {
            e.add("Payment request is required");
            return e;
        }
        if (r.invoiceId() == null || r.invoiceId().isBlank())
            e.add("Invoice id is required");
        if (r.amount() == null || r.amount().signum() <= 0)
            e.add("Payment amount must be positive");
        if (r.method() == null)
            e.add("Payment method is required");
        return List.copyOf(e);
    }
}
