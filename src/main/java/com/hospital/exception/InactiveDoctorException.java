package com.hospital.exception;

public class InactiveDoctorException extends BusinessRuleException {
    private static final long serialVersionUID = 1L;

    public InactiveDoctorException(String message) {
        super(message);
    }

    public InactiveDoctorException(String message, Throwable cause) {
        super(message, cause);
    }
}
