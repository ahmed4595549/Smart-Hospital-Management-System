package com.hospital.model.billing;

import java.math.BigDecimal;

public final class NoDiscount implements DiscountPolicy {
    public BigDecimal calculate(BigDecimal s){return BigDecimal.ZERO;}
    public String describe(){return "No discount";} }
