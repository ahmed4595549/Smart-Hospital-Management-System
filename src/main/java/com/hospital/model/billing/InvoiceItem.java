package com.hospital.model.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record InvoiceItem(ItemType type, String description, int quantity, BigDecimal unitPrice) {
    public InvoiceItem{
        if(quantity<=0||unitPrice==null||unitPrice.signum()<0)
            throw new IllegalArgumentException("Invalid invoice item");
    }
    public BigDecimal getAmount(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2,RoundingMode.HALF_UP);
    }
}
