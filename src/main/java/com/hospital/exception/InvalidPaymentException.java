package com.hospital.exception;

public class InvalidPaymentException extends BusinessRuleException {
    private static final long serialVersionUID = 1L;

    public InvalidPaymentException(String message) {
        super(message);
    }

    public InvalidPaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}
