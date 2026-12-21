package com.hospital.exception;

public class SaveFailedException extends PersistenceException {
    private static final long serialVersionUID = 1L;

    public SaveFailedException(String message) {
        super(message);
    }

    public SaveFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
