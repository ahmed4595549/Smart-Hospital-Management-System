package com.hospital.exception;
public class InvalidPaymentException extends BusinessRuleException {
    public InvalidPaymentException(String message){
        super(message);
    }
}
