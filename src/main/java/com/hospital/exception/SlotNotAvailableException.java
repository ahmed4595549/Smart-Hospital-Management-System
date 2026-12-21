package com.hospital.exception;

public class SlotNotAvailableException extends BusinessRuleException {
    private static final long serialVersionUID = 1L;

    public SlotNotAvailableException() {
        this("The requested time slot is not available.");
    }

    public SlotNotAvailableException(String message) {
        super(message);
    }

    public SlotNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
