package com.hospital.model.billing;

import java.math.BigDecimal;

public final class FixedAmountDiscount implements DiscountPolicy {
    private final BigDecimal amount;
    public FixedAmountDiscount(BigDecimal amount){
        if(amount==null||amount.signum()<0)
            throw new IllegalArgumentException("Invalid discount");
        this.amount=amount;
    }
    public BigDecimal calculate(BigDecimal subtotal){return amount.min(subtotal);
    }
    public String describe(){return "Fixed discount "+amount;
    }
}
