package com.hospital.exception;

public class OutsideWorkingHoursException extends BusinessRuleException {
    private static final long serialVersionUID = 1L;

    public OutsideWorkingHoursException() {
        this("The appointment is outside working hours.");
    }

    public OutsideWorkingHoursException(String message) {
        super(message);
    }

    public OutsideWorkingHoursException(String message, Throwable cause) {
        super(message, cause);
    }
}
