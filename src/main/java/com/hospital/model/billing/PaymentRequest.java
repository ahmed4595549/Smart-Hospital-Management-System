package com.hospital.model.billing;

import java.math.BigDecimal;

public record PaymentRequest(String invoiceId, BigDecimal amount, PaymentMethod method){}
