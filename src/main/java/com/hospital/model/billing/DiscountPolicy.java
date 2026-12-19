package com.hospital.model.billing;

import java.math.BigDecimal;

public interface DiscountPolicy {
    BigDecimal calculate(BigDecimal subtotal);
    String describe(); }
