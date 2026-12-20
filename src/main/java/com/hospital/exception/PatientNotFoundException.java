package com.hospital.exception;

public class PatientNotFoundException extends EntityNotFoundException {
    private static final long serialVersionUID = 1L;

    public PatientNotFoundException(String message) {
        super(message);
    }

    public PatientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
