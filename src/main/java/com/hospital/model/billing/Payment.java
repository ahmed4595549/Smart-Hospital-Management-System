package com.hospital.model.billing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(String id, BigDecimal amount, PaymentMethod method, LocalDateTime paidAt) {
    public Payment{
        if(amount==null||amount.signum()<=0||method==null)
            throw new IllegalArgumentException("Invalid payment");
    }
}
