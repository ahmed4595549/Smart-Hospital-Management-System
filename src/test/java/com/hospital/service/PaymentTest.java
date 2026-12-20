package com.hospital.service;

import com.hospital.exception.InvalidPaymentException;
import com.hospital.model.billing.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {
    @Test void recordsPartialAndFullPayments() {
        Invoice invoice = new Invoice("INV1");
        invoice.addItem(new InvoiceItem(ItemType.SERVICE, "Visit", 1, new BigDecimal("100.00")));
        invoice.recordPayment(new Payment("PAY1", new BigDecimal("40.00"), PaymentMethod.CASH, LocalDateTime.now()));
        assertEquals(InvoiceStatus.PARTIALLY_PAID, invoice.getStatus());
        assertEquals(new BigDecimal("60.00"), invoice.getRemainingBalance());
        invoice.recordPayment(new Payment("PAY2", new BigDecimal("60.00"), PaymentMethod.CARD, LocalDateTime.now()));
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
    }

    @Test void rejectsPaymentAboveRemainingBalance() {
        Invoice invoice = new Invoice("INV1");
        invoice.addItem(new InvoiceItem(ItemType.SERVICE, "Visit", 1, new BigDecimal("25.00")));
        assertThrows(InvalidPaymentException.class, () -> invoice.recordPayment(new Payment("PAY1", new BigDecimal("25.01"), PaymentMethod.CASH, LocalDateTime.now())));
    }
}
