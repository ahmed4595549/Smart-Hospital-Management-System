package com.hospital.model.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PercentageDiscount implements DiscountPolicy {
    private final BigDecimal percent;
    public PercentageDiscount(BigDecimal p){
        if(p.signum()<0||p.compareTo(BigDecimal.valueOf(100))>0)
            throw new IllegalArgumentException("Percent must be 0..100");
        percent=p;}
    public BigDecimal calculate(BigDecimal s){
        return s.multiply(percent).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);}
    public String describe(){
        return percent+"% discount";
    }
}