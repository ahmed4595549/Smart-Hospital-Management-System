package com.hospital.exception;

public class DuplicatePatientException extends BusinessRuleException {
    private static final long serialVersionUID = 1L;

    public DuplicatePatientException(String message) {
        super(message);
    }

    public DuplicatePatientException(String message, Throwable cause) {
        super(message, cause);
    }
}
